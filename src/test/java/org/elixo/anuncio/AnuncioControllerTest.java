package org.elixo.anuncio;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.elixo.anuncio.model.bo.EventosAnuncioBO;
import org.elixo.anuncio.model.dto.EventoAnuncioResponseDTO;
import org.elixo.residuo.model.dao.CategoriaResiduoDAO;
import org.elixo.residuo.model.entity.CategoriaResiduoEntity;
import org.elixo.usuario.model.dao.DocumentoUsuarioDAO;
import org.elixo.usuario.model.dao.UsuarioDAO;
import org.elixo.usuario.model.entity.DocumentoUsuarioEntity;
import org.elixo.usuario.model.entity.UsuarioEntity;
import org.elixo.usuario.model.enums.TipoDocumento;
import org.elixo.usuario.model.enums.TipoPessoa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
@TestProfile(PerfilAnuncio.class)
class AnuncioControllerTest {
    private static final String ANUNCIOS = "/api/v1/anuncios";
    private static final String ARQUIVOS = "/api/v1/arquivos";
    private static final String MEUS = "/api/v1/me/anuncios";

    @Inject UsuarioDAO usuarios;
    @Inject DocumentoUsuarioDAO documentos;
    @Inject CategoriaResiduoDAO categorias;
    @Inject EventosAnuncioBO eventos;

    private UsuarioEntity dono;
    private UsuarioEntity outro;
    private UUID categoriaId;
    private UUID inativaId;
    private String uidSuspenso;
    private UsuarioEntity semDocumento;

    @BeforeEach
    @Transactional
    void preparar() {
        dono = cadastrar();
        outro = cadastrar();
        var suspenso = cadastrar();
        suspenso.setSuspensoEm(OffsetDateTime.now());
        uidSuspenso = suspenso.getFirebaseUid();
        semDocumento = new UsuarioEntity(UUID.randomUUID(), "teste-" + UUID.randomUUID(),
                "Cadastro incompleto", TipoPessoa.PF, "incompleto@example.org");
        usuarios.cadastrarUsuario(semDocumento);
        var categoria = new CategoriaResiduoEntity("Celulares " + UUID.randomUUID());
        categorias.cadastrar(categoria);
        categoriaId = categoria.getId();
        var inativa = new CategoriaResiduoEntity("Antigos " + UUID.randomUUID());
        inativa.desativar();
        categorias.cadastrar(inativa);
        inativaId = inativa.getId();
    }

    private UsuarioEntity cadastrar() {
        UUID id = UUID.randomUUID();
        var usuario = new UsuarioEntity(id, "teste-" + id, "Gerador", TipoPessoa.PF, "teste@example.org");
        usuarios.cadastrarUsuario(usuario);
        documentos.cadastrarDocumento(new DocumentoUsuarioEntity(id, TipoDocumento.CPF,
                id.toString().substring(0, 12)));
        return usuario;
    }

    private RequestSpecification autenticado(UsuarioEntity usuario) {
        return given().auth().oauth2(usuario.getFirebaseUid());
    }

    private RequestSpecification comando(UsuarioEntity usuario) {
        return autenticado(usuario).header("Idempotency-Key", UUID.randomUUID()).contentType("application/json");
    }

    private byte[] imagem(String formato) throws IOException {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(3, 4, BufferedImage.TYPE_INT_RGB), formato, bytes);
        return bytes.toByteArray();
    }

    private String enviar(UsuarioEntity usuario, String formato) throws IOException {
        return autenticado(usuario).header("Idempotency-Key", UUID.randomUUID())
                .multiPart("finalidade", "FOTO_ANUNCIO")
                .multiPart("arquivo", "foto." + formato, imagem(formato), "image/" + formato)
                .post(ARQUIVOS).then().statusCode(201).body("estado", equalTo("VALIDADO"))
                .body("mimeType", equalTo("image/" + formato)).extract().path("id");
    }

    private Map<String, Object> pedido() throws IOException {
        return new HashMap<>(Map.of("categoriaId", categoriaId, "descricao", "  Celular usado  ",
                "conservacao", "Bom", "cidade", "Luziânia", "bairro", "Centro",
                "modalidade", "PRESENCIAL", "tipoMedida", "UNIDADES", "quantidade", "2",
                "fotos", List.of(enviar(dono, "png"), enviar(dono, "jpeg"))));
    }

    private String publicar(Map<String, Object> dados) {
        return comando(dono).body(dados).post(ANUNCIOS).then().statusCode(201)
                .body("geradorId", equalTo(dono.getId().toString()))
                .body("categoriaId", equalTo(categoriaId.toString()))
                .body("fotos.id", equalTo(dados.get("fotos")))
                .body("versao", equalTo(0)).body("criadoEm", notNullValue())
                .extract().path("id");
    }

    @Test
    void publicaComFotosOrdenadasERetiraSemPerderHistorico() throws IOException {
        var dados = pedido();
        String id = publicar(dados);
        String url = given().get(ANUNCIOS + "/" + id).then().statusCode(200)
                .body("descricao", equalTo("Celular usado")).body("saldoDisponivel", equalTo("2"))
                .body("$", not(hasKey("email"))).body("$", not(hasKey("firebaseUid")))
                .extract().path("fotos[0].url");
        given().get(url).then().statusCode(200).contentType("image/png");
        comando(outro).body(Map.of("versao", 0)).post(ANUNCIOS + "/" + id + "/retirada")
                .then().statusCode(403);
        comando(dono).body(Map.of("versao", 0)).post(ANUNCIOS + "/" + id + "/retirada")
                .then().statusCode(200).body("versao", equalTo(1));
        given().get(ANUNCIOS + "/" + id).then().statusCode(404);
        given().get(url).then().statusCode(404);
        given().queryParam("categoriaId", categoriaId).get(ANUNCIOS).then().body("items", empty());
        String privada = autenticado(dono).get(MEUS).then().statusCode(200).body("items[0].estado", equalTo("RETIRADO"))
                .body("items[0].retiradoEm", notNullValue()).extract().path("items[0].fotos[0].url");
        autenticado(dono).get(privada).then().statusCode(200).contentType("image/png");
        autenticado(outro).get(privada).then().statusCode(404);
        autenticado(outro).get(MEUS).then().body("items", empty());
    }

    @Test
    void exigeAutenticacaoContaAtivaECategoriaAtiva() throws IOException {
        given().get(MEUS).then().statusCode(401);
        given().auth().oauth2("invalido").get(MEUS).then().statusCode(401);
        given().auth().oauth2(uidSuspenso).get(MEUS).then().statusCode(403);
        given().auth().oauth2("teste-desconhecido").get(MEUS).then().statusCode(404);
        var dados = pedido();
        comando(semDocumento).body(dados).post(ANUNCIOS).then().statusCode(404)
                .body("code", equalTo("PERFIL_INCOMPLETO"));
        autenticado(dono).contentType("application/json").body(dados).post(ANUNCIOS).then().statusCode(400);
        dados.put("categoriaId", inativaId);
        comando(dono).body(dados).post(ANUNCIOS).then().statusCode(409);
        dados.put("categoriaId", UUID.randomUUID());
        comando(dono).body(dados).post(ANUNCIOS).then().statusCode(404);
    }

    @Test
    void rejeitaQuantidadeInvalidaTextoVazioEFotosIndevidas() throws IOException {
        var dados = pedido();
        for (String quantidade : List.of("0", "-1", "1.2", "1000000", "1e3", "1.0001")) {
            dados.put("quantidade", quantidade);
            comando(dono).body(dados).post(ANUNCIOS).then().statusCode(400);
        }
        dados.put("quantidade", "1");
        for (String texto : List.of("  ", "celular\u0000", "x".repeat(2001))) {
            dados.put("descricao", texto);
            comando(dono).body(dados).post(ANUNCIOS).then().statusCode(400);
        }
        dados.put("descricao", "Celular");
        Object foto = ((List<?>) dados.get("fotos")).getFirst();
        for (var fotos : List.of(List.of(), List.of(foto), List.of(foto, foto),
                java.util.stream.Stream.generate(UUID::randomUUID).limit(7).toList())) {
            dados.put("fotos", fotos);
            comando(dono).body(dados).post(ANUNCIOS).then().statusCode(400);
        }
        dados.put("fotos", List.of(foto, enviar(outro, "png")));
        comando(dono).body(dados).post(ANUNCIOS).then().statusCode(400);
        autenticado(dono).get(MEUS).then().body("items", empty());
    }

    @Test
    void rejeitaUploadFalsoEProtegeArquivoPrivado() throws IOException {
        autenticado(dono).header("Idempotency-Key", UUID.randomUUID()).multiPart("finalidade", "FOTO_ANUNCIO")
                .multiPart("arquivo", "foto.png", "%PDF-falso".getBytes(), "image/png")
                .post(ARQUIVOS).then().statusCode(400);
        String id = enviar(dono, "png");
        autenticado(outro).get(ARQUIVOS + "/" + id).then().statusCode(404);
        autenticado(dono).get(ARQUIVOS + "/" + id).then().statusCode(200)
                .body("tamanhoBytes", equalTo(imagem("png").length)).body("$", not(hasKey("conteudo")));
    }

    @Test
    void fotoPublicaNaoRepassaMetadadosDoOriginal() throws IOException {
        byte[] jpeg = imagem("jpeg");
        byte[] comentario = "GPSLatitude=-16.012345".getBytes(StandardCharsets.US_ASCII);
        var original = new ByteArrayOutputStream();
        original.write(jpeg, 0, 2);
        original.write(new byte[]{(byte) 0xff, (byte) 0xfe, 0, (byte) (comentario.length + 2)});
        original.write(comentario);
        original.write(jpeg, 2, jpeg.length - 2);
        String foto = autenticado(dono).header("Idempotency-Key", UUID.randomUUID())
                .multiPart("finalidade", "FOTO_ANUNCIO")
                .multiPart("arquivo", "celular.jpg", original.toByteArray(), "image/jpeg")
                .post(ARQUIVOS).then().statusCode(201).extract().path("id");
        var dados = pedido();
        dados.put("fotos", List.of(foto, ((List<?>) dados.get("fotos")).getFirst()));
        String url = ANUNCIOS + "/" + publicar(dados) + "/fotos/" + foto;
        byte[] publica = given().get(url).then().statusCode(200).contentType("image/jpeg").extract().asByteArray();
        org.junit.jupiter.api.Assertions.assertFalse(new String(publica, StandardCharsets.ISO_8859_1).contains("GPSLatitude"));
        org.junit.jupiter.api.Assertions.assertArrayEquals(original.toByteArray(),
                autenticado(dono).get(ARQUIVOS + "/" + foto + "/conteudo").then().statusCode(200).extract().asByteArray());
    }

    @Test
    void disponibilizaLinkTemporarioSomenteParaODono() throws IOException {
        String id = enviar(dono, "png");
        String rota = ARQUIVOS + "/" + id + "/acesso";
        autenticado(outro).get(rota).then().statusCode(404);
        given().get(rota).then().statusCode(401);
        String url = autenticado(dono).get(rota).then().statusCode(200)
                .body("expiraEm", notNullValue()).extract().path("url");
        given().get(url).then().statusCode(200).contentType("image/png");
        given().get(rota + "/" + UUID.randomUUID()).then().statusCode(404);
    }

    @Test
    void idempotenciaDoUploadComparaConteudoReal() throws IOException {
        var chave = UUID.randomUUID();
        var foto = imagem("png");
        String id = autenticado(dono).header("Idempotency-Key", chave).multiPart("finalidade", "FOTO_ANUNCIO")
                .multiPart("arquivo", "teste.png", foto, "image/png").post(ARQUIVOS)
                .then().statusCode(201).extract().path("id");
        autenticado(dono).header("Idempotency-Key", chave).multiPart("finalidade", "FOTO_ANUNCIO")
                .multiPart("arquivo", "teste.png", foto, "image/png").post(ARQUIVOS)
                .then().statusCode(201).body("id", equalTo(id));
        autenticado(dono).header("Idempotency-Key", chave).multiPart("finalidade", "FOTO_ANUNCIO")
                .multiPart("arquivo", "outra.jpg", imagem("jpeg"), "image/jpeg").post(ARQUIVOS)
                .then().statusCode(409);
    }

    @Test
    void duasAlteracoesDaMesmaVersaoAceitamSomenteUma() throws Exception {
        var rota = ANUNCIOS + "/" + publicar(pedido()) + "/saldo";
        var primeira = CompletableFuture.supplyAsync(() -> comando(dono)
                .body(Map.of("versao", 0, "novoSaldoDisponivel", "3")).patch(rota).statusCode());
        var segunda = CompletableFuture.supplyAsync(() -> comando(dono)
                .body(Map.of("versao", 0, "novoSaldoDisponivel", "4")).patch(rota).statusCode());
        var respostas = List.of(primeira.get(15, TimeUnit.SECONDS), segunda.get(15, TimeUnit.SECONDS));
        assertEquals(List.of(200, 409), respostas.stream().sorted().toList());
    }

    @Test
    void apenasReordenarFotosTambemAtualizaVersao() throws IOException {
        var dados = pedido();
        String rota = ANUNCIOS + "/" + publicar(dados);
        dados.put("versao", 0);
        var invertidas = ((List<?>) dados.get("fotos")).reversed();
        dados.put("fotos", invertidas);

        comando(dono).body(dados).patch(rota).then().statusCode(200).body("versao", equalTo(1));
        given().get(rota).then().statusCode(200).body("fotos.id", equalTo(invertidas));
        comando(dono).body(dados).patch(rota).then().statusCode(409).body("code", equalTo("VERSAO_DESATUALIZADA"));
    }

    @Test
    void editaReordenaFotosEProtegeSaldoEVersao() throws IOException {
        var dados = pedido();
        String rota = ANUNCIOS + "/" + publicar(dados);
        dados.put("versao", 0);
        dados.put("descricao", "Corrigido");
        var invertidas = ((List<?>) dados.get("fotos")).reversed();
        dados.put("fotos", invertidas);
        comando(outro).body(dados).patch(rota).then().statusCode(403);
        comando(dono).body(dados).patch(rota).then().statusCode(200)
                .body("descricao", equalTo("Corrigido")).body("versao", equalTo(1));
        given().get(rota).then().body("fotos.id", equalTo(invertidas));
        comando(dono).body(dados).patch(rota).then().statusCode(409);
        for (String novo : List.of("1", "2", "2.5")) {
            comando(dono).body(Map.of("versao", 1, "novoSaldoDisponivel", novo))
                    .patch(rota + "/saldo").then().statusCode(400);
        }
        comando(dono).body(Map.of("versao", 1, "novoSaldoDisponivel", "3"))
                .patch(rota + "/saldo").then().statusCode(200)
                .body("saldoDisponivel", equalTo("3")).body("versao", equalTo(2));
    }

    @Test
    void aceitaSeisFotosEMaximoDeUnidadesEPaginaPorData() throws IOException {
        var dados = pedido();
        List<Object> todas = new ArrayList<>((List<?>) dados.get("fotos"));
        for (int i = 0; i < 4; i++) todas.add(enviar(dono, "png"));
        dados.put("fotos", todas);
        dados.put("quantidade", "999999");
        String primeiro = publicar(dados);
        String segundo = publicar(dados);
        String cursor = autenticado(dono).queryParam("limit", 1).get(MEUS).then().statusCode(200)
                .body("items.id", contains(segundo)).body("items[0].fotos.id", equalTo(todas))
                .extract().path("nextCursor");
        autenticado(dono).queryParam("limit", 1).queryParam("cursor", cursor).get(MEUS).then()
                .body("items.id", contains(primeiro)).body("nextCursor", nullValue());
    }

    @Test
    void normalizaFiltrosERecusaCaracterNulo() throws IOException {
        String id = publicar(pedido());
        given().queryParam("categoriaId", categoriaId).queryParam("conservacao", "  Bom ")
                .queryParam("cidade", "  ").queryParam("bairro", " Centro ")
                .get(ANUNCIOS).then().statusCode(200).body("items.id", contains(id));
        given().queryParam("cidade", "Luzi\u0000ânia").get(ANUNCIOS).then().statusCode(400);
    }

    @Test
    void filtraPaginaEOrdenaPorProximidadeSemExporCoordenadas() throws IOException {
        var dados = pedido();
        dados.put("tipoMedida", "KG");
        dados.put("quantidade", "0.001");
        dados.put("latitude", -16.0);
        dados.put("longitude", -48.0);
        String perto = publicar(dados);
        dados.put("latitude", -17.0);
        dados.put("bairro", "Sul");
        String longe = publicar(dados);
        given().queryParam("categoriaId", categoriaId).queryParam("conservacao", "bom")
                .queryParam("cidade", "LUZIÂNIA").queryParam("modalidade", "PRESENCIAL")
                .get(ANUNCIOS).then().statusCode(200).body("items.id", contains(longe, perto));
        given().queryParam("categoriaId", categoriaId).queryParam("bairro", "centro")
                .get(ANUNCIOS).then().body("items.id", contains(perto));
        var filtros = Map.of("categoriaId", categoriaId, "latitude", -16.0, "longitude", -48.0,
                "ordenarPor", "DISTANCIA", "limit", 1);
        String cursor = given().queryParams(filtros).get(ANUNCIOS).then().statusCode(200)
                .body("items.id", contains(perto)).body("items[0]", not(hasKey("latitude")))
                .body("items[0].saldoDisponivel", equalTo("0.001")).extract().path("nextCursor");
        given().queryParams(filtros).queryParam("cursor", cursor).get(ANUNCIOS).then().statusCode(200)
                .body("items.id", contains(longe)).body("nextCursor", nullValue());
        given().queryParams(filtros).queryParam("raioKm", 10).get(ANUNCIOS).then()
                .body("items.id", contains(perto)).body("nextCursor", nullValue());
        given().queryParam("ordenarPor", "DISTANCIA").get(ANUNCIOS).then().statusCode(400);
        given().queryParam("cursor", "invalido").get(ANUNCIOS).then().statusCode(400);
    }

    @Test
    void repeteComandoSemDuplicarERecusaReusoComOutroCorpo() throws IOException {
        var dados = pedido();
        var chave = UUID.randomUUID();
        var recebidos = new java.util.concurrent.CopyOnWriteArrayList<EventoAnuncioResponseDTO>();
        var assinatura = eventos.acompanhar().subscribe().with(recebidos::add);
        try {
            String id = autenticado(dono).header("Idempotency-Key", chave).contentType("application/json")
                    .body(dados).post(ANUNCIOS).then().statusCode(201).extract().path("id");
            autenticado(dono).header("Idempotency-Key", chave).contentType("application/json")
                    .body(dados).post(ANUNCIOS).then().statusCode(201).body("id", equalTo(id));
            dados.put("quantidade", "3");
            autenticado(dono).header("Idempotency-Key", chave).contentType("application/json")
                    .body(dados).post(ANUNCIOS).then().statusCode(409);
            assertEquals(1, recebidos.size());
            assertEquals(id, recebidos.getFirst().id().toString());
        } finally {
            assinatura.cancel();
        }
        autenticado(dono).get(MEUS).then().body("items", hasSize(1));
    }
}
