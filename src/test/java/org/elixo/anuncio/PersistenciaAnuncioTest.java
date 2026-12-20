package org.elixo.anuncio;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.elixo.anuncio.model.entity.AnuncioEntity;
import org.elixo.anuncio.model.entity.FotoAnuncioEntity;
import org.elixo.anuncio.model.entity.OperacaoAnuncioEntity;
import org.elixo.anuncio.model.enums.TipoOperacaoAnuncio;
import org.elixo.arquivo.model.entity.ArquivoEntity;
import org.elixo.enums.EstadoAnuncio;
import org.elixo.enums.ModalidadeAnuncio;
import org.elixo.enums.TipoMedida;
import org.elixo.residuo.model.entity.CategoriaResiduoEntity;
import org.elixo.usuario.model.entity.UsuarioEntity;
import org.elixo.usuario.model.enums.TipoPessoa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestProfile(PerfilAnuncio.class)
class PersistenciaAnuncioTest {
    @Inject
    EntityManager entityManager;

    @Test
    @TestTransaction
    void geraIdsV7SomenteAoPersistir() {
        var usuario = new UsuarioEntity(UUID.randomUUID(), "teste-uuid", "Gerador", TipoPessoa.PF, "teste@example.org");
        var categoria = new CategoriaResiduoEntity("Celulares");
        entityManager.persist(usuario);
        entityManager.persist(categoria);

        var arquivo = new ArquivoEntity(usuario, UUID.randomUUID(), "image/png", new byte[]{1}, new byte[]{1});
        var anuncio = new AnuncioEntity(usuario, EstadoAnuncio.PUBLICADO);
        anuncio.setCategoria(categoria);
        anuncio.setDescricao("Celular");
        anuncio.setConservacao("Bom");
        anuncio.setCidade("Luziânia");
        anuncio.setBairro("Centro");
        anuncio.setModalidade(ModalidadeAnuncio.PRESENCIAL);
        anuncio.setTipoMedida(TipoMedida.UNIDADES);
        anuncio.setSaldoDisponivel(BigDecimal.ONE);

        var foto = new FotoAnuncioEntity(anuncio, arquivo, (short) 1);
        anuncio.getFotos().add(foto);
        assertAll(() -> assertNull(arquivo.getId()), () -> assertNull(anuncio.getId()), () -> assertNull(foto.getId()));
        entityManager.persist(arquivo);
        entityManager.persist(anuncio);
        entityManager.flush();
        assertEquals(7, arquivo.getId().version());
        assertEquals(7, anuncio.getId().version());
        assertEquals(7, foto.getId().version());

        var operacao = new OperacaoAnuncioEntity(usuario.getId(), anuncio.getId(), TipoOperacaoAnuncio.PUBLICACAO,
                UUID.randomUUID(), "resumo", "{}", null);
        assertNull(operacao.getId());
        entityManager.persist(operacao);
        entityManager.flush();
        assertEquals(7, operacao.getId().version());
        assertNotNull(operacao.getCriadoEm());
        assertNotNull(arquivo.getCriadoEm());
        assertNotNull(anuncio.getCriadoEm());
    }
}
