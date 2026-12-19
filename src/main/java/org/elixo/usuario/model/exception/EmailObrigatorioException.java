package org.elixo.usuario.model.exception;

public class EmailObrigatorioException extends UsuarioException {
    public EmailObrigatorioException(String mensagem) {
        super(mensagem);
    }

    public EmailObrigatorioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

}
