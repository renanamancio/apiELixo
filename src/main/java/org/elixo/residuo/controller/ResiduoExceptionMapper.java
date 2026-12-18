package org.elixo.residuo.controller;

import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.core.Response;
import org.elixo.residuo.model.dto.Erro;
import org.elixo.residuo.model.exception.CategoriaJaExisteException;
import org.elixo.residuo.model.exception.CategoriaNaoEncontradaException;
import org.elixo.residuo.model.exception.CursorInvalidoException;
import org.elixo.residuo.model.exception.VersaoDesatualizadaException;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/**
 * Converte as exceções do módulo em respostas HTTP com JSON de erro.
 */
public class ResiduoExceptionMapper {

    @ServerExceptionMapper
    public RestResponse<Erro> naoEncontrada(CategoriaNaoEncontradaException e) {
        return RestResponse.status(Response.Status.NOT_FOUND, new Erro("CATEGORIA_NAO_ENCONTRADA", e.getMessage()));
    }

    @ServerExceptionMapper
    public RestResponse<Erro> jaExiste(CategoriaJaExisteException e) {
        return RestResponse.status(Response.Status.CONFLICT, new Erro("CATEGORIA_JA_EXISTE", e.getMessage()));
    }

    @ServerExceptionMapper
    public RestResponse<Erro> versaoDesatualizada(VersaoDesatualizadaException e) {
        return RestResponse.status(Response.Status.CONFLICT, new Erro("VERSAO_DESATUALIZADA", e.getMessage()));
    }

    @ServerExceptionMapper
    public RestResponse<Erro> lockOtimista(OptimisticLockException e) {
        return RestResponse.status(Response.Status.CONFLICT,
                new Erro("VERSAO_DESATUALIZADA", "A categoria foi alterada ao mesmo tempo por outra pessoa"));
    }

    @ServerExceptionMapper
    public RestResponse<Erro> cursorInvalido(CursorInvalidoException e) {
        return RestResponse.status(Response.Status.BAD_REQUEST, new Erro("CURSOR_INVALIDO", e.getMessage()));
    }
}
