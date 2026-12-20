package org.elixo.anuncio.model.exception;

import lombok.Getter;

@Getter
public abstract class AnuncioException extends RuntimeException {
    private final String codigo;

    protected AnuncioException(String codigo, String mensagem) {
        super(mensagem);
        this.codigo = codigo;
    }
}
