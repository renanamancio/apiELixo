package org.elixo.anuncio.controller;

import io.smallrye.mutiny.Multi;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.elixo.anuncio.model.bo.AnuncioBO;
import org.elixo.anuncio.model.bo.ConsultaAnuncioBO;
import org.elixo.anuncio.model.bo.EventosAnuncioBO;
import org.elixo.anuncio.model.dto.*;
import org.elixo.anuncio.model.enums.OrdemAnuncio;
import org.elixo.arquivo.security.UsuarioAutenticado;
import org.elixo.enums.ModalidadeAnuncio;
import org.jboss.resteasy.reactive.RestStreamElementType;

import java.net.URI;
import java.util.UUID;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
public class AnuncioController {

    @Inject
    AnuncioBO anuncioBO;

    @Inject
    ConsultaAnuncioBO consultaAnuncioBO;

    @Inject
    EventosAnuncioBO eventosAnuncioBO;

    @Inject
    UsuarioAutenticado usuarioAutenticado;

    @GET
    @Path("/anuncios")
    public PaginaAnuncioResponseDTO listarAnuncios(
            @QueryParam("categoriaId") UUID categoriaId,
            @QueryParam("conservacao") String conservacao,
            @QueryParam("cidade") String cidade,
            @QueryParam("bairro") String bairro,
            @QueryParam("modalidade") ModalidadeAnuncio modalidade,
            @QueryParam("latitude") Double latitude,
            @QueryParam("longitude") Double longitude,
            @QueryParam("raioKm") Double raioKm,
            @QueryParam("ordenarPor") @DefaultValue("DATA") OrdemAnuncio ordenarPor,
            @QueryParam("cursor") String cursor,
            @QueryParam("limit") @DefaultValue("20") int limite) {
        var filtro = new FiltroAnuncioRequestDTO(categoriaId, conservacao, cidade, bairro, modalidade,
                latitude, longitude, raioKm, ordenarPor);
        return consultaAnuncioBO.listarAnuncios(filtro, cursor, limite);
    }

    @GET
    @Path("/me/anuncios")
    public PaginaAnuncioResponseDTO listarMeusAnuncios(
            @QueryParam("cursor") String cursor,
            @QueryParam("limit") @DefaultValue("20") int limite) {
        return consultaAnuncioBO.listarMeusAnuncios(usuarioAutenticado.getUid(), cursor, limite);
    }

    @GET
    @Path("/anuncios/{id}")
    public AnuncioResponseDTO buscarAnuncio(@PathParam("id") UUID id) {
        return AnuncioResponseDTO.converter(consultaAnuncioBO.buscarAnuncio(id), null);
    }

    @GET
    @Path("/anuncios/{id}/fotos/{arquivoId}")
    @Produces({"image/png", "image/jpeg"})
    public Response foto(@PathParam("id") UUID id, @PathParam("arquivoId") UUID arquivoId) {
        var foto = consultaAnuncioBO.buscarFotoPublica(id, arquivoId);
        String tipo = "image/png".equals(foto.getMimeType()) ? "image/png" : "image/jpeg";
        return Response.ok(foto.getPrevia(), tipo).header("Cache-Control", "no-store")
                .header("X-Content-Type-Options", "nosniff").build();
    }

    @GET
    @Path("/anuncios/eventos")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    public Multi<EventoAnuncioResponseDTO> acompanhar() {
        return eventosAnuncioBO.acompanhar();
    }

    @POST
    @Path("/anuncios")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response publicarAnuncio(@HeaderParam("Idempotency-Key") UUID chave, AnuncioRequestDTO dados) {
        var anuncio = anuncioBO.publicarAnuncio(usuarioAutenticado.getUid(), chave, dados);
        return Response.created(URI.create("/api/v1/anuncios/" + anuncio.id())).entity(anuncio).build();
    }

    @PATCH
    @Path("/anuncios/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public AnuncioResponseDTO editarAnuncio(
            @PathParam("id") UUID id, @HeaderParam("Idempotency-Key") UUID chave,
            AnuncioRequestDTO dados) {
        return anuncioBO.editarAnuncio(usuarioAutenticado.getUid(), id, chave, dados);
    }

    @PATCH
    @Path("/anuncios/{id}/saldo")
    @Consumes(MediaType.APPLICATION_JSON)
    public AnuncioResponseDTO aumentarSaldo(
            @PathParam("id") UUID id, @HeaderParam("Idempotency-Key") UUID chave,
            AumentarSaldoRequestDTO dados) {
        return anuncioBO.aumentarSaldo(usuarioAutenticado.getUid(), id, chave, dados);
    }

    @POST
    @Path("/anuncios/{id}/retirada")
    @Consumes(MediaType.APPLICATION_JSON)
    public RetiradaResponseDTO retirarAnuncio(
            @PathParam("id") UUID id, @HeaderParam("Idempotency-Key") UUID chave,
            RetirarAnuncioRequestDTO dados) {
        var anuncio = anuncioBO.retirarAnuncio(usuarioAutenticado.getUid(), id, chave, dados);
        return RetiradaResponseDTO.converter(anuncio);
    }
}
