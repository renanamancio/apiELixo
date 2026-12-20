package org.elixo.arquivo.model.exception;

public class ServicoIndisponivelException extends ArquivoException {
    public ServicoIndisponivelException(String codigo, String mensagem) {
        super(codigo, mensagem);
    }
}
