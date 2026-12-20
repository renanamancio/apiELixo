package org.elixo.anuncio.model.exception;

public class AnuncioInvalidoException extends AnuncioException {
    public AnuncioInvalidoException(String mensagem) {
        super("DADOS_INVALIDOS", mensagem);
    }
}
