package org.elixo.arquivo.model.exception;

public class ArquivoNaoEncontradoException extends ArquivoException {
    public ArquivoNaoEncontradoException(String codigo, String mensagem) {
        super(codigo, mensagem);
    }
}
