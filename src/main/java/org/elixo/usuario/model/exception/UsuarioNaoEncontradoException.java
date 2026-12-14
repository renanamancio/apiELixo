package org.elixo.usuario.model.exception;

/**
 * Lançada quando o usuário não está registrado no sistema
 */
public class UsuarioNaoEncontradoException extends UsuarioException {
    public UsuarioNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public UsuarioNaoEncontradoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
