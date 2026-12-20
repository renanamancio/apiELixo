package org.elixo.arquivo.model.exception;

public class ArquivoInvalidoException extends ArquivoException {
    public ArquivoInvalidoException(String mensagem) {
        super("DADOS_INVALIDOS", mensagem);
    }
}
