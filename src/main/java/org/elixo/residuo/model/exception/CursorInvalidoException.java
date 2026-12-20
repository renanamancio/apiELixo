package org.elixo.residuo.model.exception;

/**
 * Lançada quando o cursor da paginação não é um id válido
 */
public class CursorInvalidoException extends ResiduoException {

    public CursorInvalidoException(String mensagem) {
        super(mensagem);
    }

    public CursorInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
