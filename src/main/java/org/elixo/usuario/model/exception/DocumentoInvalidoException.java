package org.elixo.usuario.model.exception;

/**
 * Lançada quando o documento não está correto
 */
public class DocumentoInvalidoException extends UsuarioException {

    public DocumentoInvalidoException(String mensagem) {
        super(mensagem);
    }

    public DocumentoInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
