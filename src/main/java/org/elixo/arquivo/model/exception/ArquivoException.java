package org.elixo.arquivo.model.exception;

import lombok.Getter;

@Getter
public abstract class ArquivoException extends RuntimeException {
    private final String codigo;

    protected ArquivoException(String codigo, String mensagem) {
        super(mensagem);
        this.codigo = codigo;
    }
}
