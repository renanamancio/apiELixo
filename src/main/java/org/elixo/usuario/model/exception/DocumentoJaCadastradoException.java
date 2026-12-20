package org.elixo.usuario.model.exception;

/**
 * Lançada quando o documento já está cadastrado a outro usuário no sistema
 */
public class DocumentoJaCadastradoException extends UsuarioException {

    public DocumentoJaCadastradoException(String mensagem) {
        super(mensagem);
    }

    public DocumentoJaCadastradoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
