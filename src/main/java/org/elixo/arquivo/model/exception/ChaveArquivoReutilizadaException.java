package org.elixo.arquivo.model.exception;

public class ChaveArquivoReutilizadaException extends ArquivoException {
    public ChaveArquivoReutilizadaException(String mensagem) {
        super("CHAVE_REUTILIZADA", mensagem);
    }
}
