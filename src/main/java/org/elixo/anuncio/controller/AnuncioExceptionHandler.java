package org.elixo.anuncio.controller;

import jakarta.ws.rs.core.Response;
import org.elixo.anuncio.model.dto.ErroResponseDTO;
import org.elixo.anuncio.model.exception.*;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.List;
import java.util.UUID;

public class AnuncioExceptionHandler {

    @ServerExceptionMapper(AnuncioInvalidoException.class)
    public Response anuncioInvalido(AnuncioException e) {
        return erro(Response.Status.BAD_REQUEST, e);
    }

    @ServerExceptionMapper(AnuncioNaoEncontradoException.class)
    public Response anuncioNaoEncontrado(AnuncioException e) {
        return erro(Response.Status.NOT_FOUND, e);
    }

    @ServerExceptionMapper(ConflitoAnuncioException.class)
    public Response conflitoAnuncio(AnuncioException e) {
        return erro(Response.Status.CONFLICT, e);
    }

    @ServerExceptionMapper(AcessoAnuncioNegadoException.class)
    public Response acessoAnuncioNegado(AnuncioException e) {
        return erro(Response.Status.FORBIDDEN, e);
    }

    private Response erro(Response.Status status, AnuncioException e) {
        return Response.status(status)
                .entity(new ErroResponseDTO(e.getCodigo(), e.getMessage(), List.of(), UUID.randomUUID()))
                .build();
    }
}
