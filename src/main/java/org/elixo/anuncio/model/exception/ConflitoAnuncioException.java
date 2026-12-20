package org.elixo.anuncio.model.exception;

public class ConflitoAnuncioException extends AnuncioException {
    public ConflitoAnuncioException(String codigo, String mensagem) {
        super(codigo, mensagem);
    }
}
