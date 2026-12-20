package org.elixo.anuncio.model.exception;

public class AnuncioNaoEncontradoException extends AnuncioException {
    public AnuncioNaoEncontradoException(String codigo, String mensagem) {
        super(codigo, mensagem);
    }
}
