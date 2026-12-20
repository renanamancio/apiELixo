package org.elixo.arquivo.controller;

import jakarta.ws.rs.core.Response;
import org.elixo.arquivo.model.dto.ErroResponseDTO;
import org.elixo.arquivo.model.exception.*;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.List;
import java.util.UUID;

public class ArquivoExceptionHandler {

    @ServerExceptionMapper(ArquivoInvalidoException.class)
    public Response arquivoInvalido(ArquivoException e) {
        return erro(Response.Status.BAD_REQUEST, e);
    }

    @ServerExceptionMapper({ArquivoNaoEncontradoException.class, PerfilIncompletoException.class})
    public Response naoEncontrado(ArquivoException e) {
        return erro(Response.Status.NOT_FOUND, e);
    }

    @ServerExceptionMapper(ChaveArquivoReutilizadaException.class)
    public Response chaveArquivoReutilizada(ArquivoException e) {
        return erro(Response.Status.CONFLICT, e);
    }

    @ServerExceptionMapper(ContaInativaException.class)
    public Response contaInativa(ArquivoException e) {
        return erro(Response.Status.FORBIDDEN, e);
    }

    @ServerExceptionMapper(ServicoIndisponivelException.class)
    public Response servicoIndisponivel(ArquivoException e) {
        return erro(Response.Status.SERVICE_UNAVAILABLE, e);
    }

    private Response erro(Response.Status status, ArquivoException e) {
        return Response.status(status)
                .entity(new ErroResponseDTO(e.getCodigo(), e.getMessage(), List.of(), UUID.randomUUID()))
                .build();
    }
}
