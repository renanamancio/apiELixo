package org.elixo.usuario.controller;

import jakarta.ws.rs.core.Response;
import org.elixo.usuario.model.dto.ErroResponseDTO;
import org.elixo.usuario.model.exception.*;
import org.elixo.usuario.security.exception.ContaEncerradaException;
import org.elixo.usuario.security.exception.ContaSuspensaException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/**
 * Converte as exceções de negócio do módulo de usuário em respostas HTTP
 */
public class UsuarioExceptionHandler {

    @ServerExceptionMapper(UsuarioNaoEncontradoException.class)
    public Response naoEncontrado(UsuarioException e) {
        return erro(Response.Status.NOT_FOUND, e);
    }

    @ServerExceptionMapper({ContaSuspensaException.class, ContaEncerradaException.class})
    public Response acessoNegado(UsuarioException e) {
        return erro(Response.Status.FORBIDDEN, e);
    }

    @ServerExceptionMapper({ContaJaExisteException.class, DocumentoJaCadastradoException.class})
    public Response conflito(UsuarioException e) {
        return erro(Response.Status.CONFLICT, e);
    }

    @ServerExceptionMapper({DocumentoInvalidoException.class, EmailObrigatorioException.class})
    public Response requisicaoInvalida(UsuarioException e) {
        return erro(Response.Status.BAD_REQUEST, e);
    }


    private Response erro(Response.Status status, UsuarioException e) {
        return Response.status(status)
                .entity(new ErroResponseDTO(e.getMessage()))
                .build();
    }
}
