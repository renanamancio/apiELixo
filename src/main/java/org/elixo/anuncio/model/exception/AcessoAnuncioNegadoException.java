package org.elixo.anuncio.model.exception;

public class AcessoAnuncioNegadoException extends AnuncioException {
    public AcessoAnuncioNegadoException(String mensagem) {
        super("ACESSO_NEGADO", mensagem);
    }
}
