package org.elixo.usuario.security.exception;

import org.elixo.usuario.model.exception.UsuarioException;

/**
 * Lançada quando {@code getStatusConta() == StatusConta.SUSPENSA}
 */
public class ContaSuspensaException extends UsuarioException {
    public ContaSuspensaException(String mensagem) {
        super(mensagem);
    }

    public ContaSuspensaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
