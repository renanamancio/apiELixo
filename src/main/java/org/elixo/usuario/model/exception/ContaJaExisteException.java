package org.elixo.usuario.model.exception;

/**
 * Lançada quando o usuário já possui uma conta registrada
 */
public class ContaJaExisteException extends UsuarioException {
    public ContaJaExisteException(String mensagem) {
        super(mensagem);
    }

    public ContaJaExisteException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

}
