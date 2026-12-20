package org.elixo.usuario.model.exception;

/**
 * Exceção base para violações de negócio no módulo de usuário
 */
public abstract class UsuarioException extends RuntimeException {

    protected UsuarioException(String mensagem) {
        super(mensagem);
    }

    protected UsuarioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

}
