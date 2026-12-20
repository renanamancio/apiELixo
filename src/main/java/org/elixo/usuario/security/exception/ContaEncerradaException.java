package org.elixo.usuario.security.exception;

import org.elixo.usuario.model.exception.UsuarioException;

/**
 * Lançada quando {@code getStatusConta() == StatusConta.ENCERRADA}
 */
public class ContaEncerradaException extends UsuarioException {
    public ContaEncerradaException(String mensagem) {
        super(mensagem);
    }
    public ContaEncerradaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
