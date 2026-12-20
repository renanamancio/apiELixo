package org.elixo.arquivo.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;
import org.elixo.arquivo.model.bo.ArquivoBO;
import org.elixo.arquivo.model.dto.ArquivoLinkResponseDTO;
import org.elixo.arquivo.model.dto.ArquivoResponseDTO;
import org.elixo.arquivo.model.entity.ArquivoEntity;
import org.elixo.arquivo.security.UsuarioAutenticado;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.net.URI;
import java.util.UUID;

@Path("/api/v1/arquivos")
@Produces(MediaType.APPLICATION_JSON)
public class ArquivoController {

    @Inject
    ArquivoBO arquivoBO;

    @Inject
    UsuarioAutenticado usuarioAutenticado;

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response enviar(@HeaderParam("Idempotency-Key") UUID chave, @RestForm String finalidade,
                           @RestForm FileUpload arquivo) {
        ArquivoEntity criado = arquivoBO.enviarArquivo(usuarioAutenticado.getUid(), chave, finalidade,
                arquivo == null ? null : arquivo.uploadedFile());
        return Response.created(URI.create("/api/v1/arquivos/" + criado.getId()))
                .entity(ArquivoResponseDTO.converter(criado)).build();
    }

    @GET
    @Path("/{id}")
    public ArquivoResponseDTO buscar(@PathParam("id") UUID id) {
        return ArquivoResponseDTO.converter(arquivoBO.buscarArquivoDoProprietario(usuarioAutenticado.getUid(), id));
    }

    @GET
    @Path("/{id}/acesso")
    public Response acesso(@PathParam("id") UUID id, @Context UriInfo uriInfo) {
        var foto = arquivoBO.gerarAcesso(usuarioAutenticado.getUid(), id);
        URI url = uriInfo.getAbsolutePathBuilder().path(foto.getChaveAcesso().toString()).build();
        return Response.ok(new ArquivoLinkResponseDTO(url, foto.getExpiraEm())).header("Cache-Control", "no-store").build();
    }

    @GET
    @Path("/{id}/acesso/{chave}")
    @Produces({"image/png", "image/jpeg", "image/webp"})
    public Response temporario(@PathParam("id") UUID id, @PathParam("chave") UUID chave) {
        return imagem(arquivoBO.buscarPorAcessoTemporario(id, chave));
    }

    @GET
    @Path("/{id}/conteudo")
    @Produces({"image/png", "image/jpeg", "image/webp"})
    public Response conteudo(@PathParam("id") UUID id) {
        return imagem(arquivoBO.buscarArquivoDoProprietario(usuarioAutenticado.getUid(), id));
    }

    private Response imagem(ArquivoEntity foto) {
        return Response.ok(foto.getConteudo(), foto.getMimeType())
                .header("X-Content-Type-Options", "nosniff").header("Cache-Control", "no-store").build();
    }
}
