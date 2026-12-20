package org.elixo.arquivo.model.exception;

public class ContaInativaException extends ArquivoException {
    public ContaInativaException(String mensagem) {
        super("CONTA_INATIVA", mensagem);
    }
}
