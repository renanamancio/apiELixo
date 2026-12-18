package org.elixo.residuo.model.exception;

/**
 * Lançada quando a categoria pedida não existe
 */
public class CategoriaNaoEncontradaException extends ResiduoException {

    public CategoriaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }

    public CategoriaNaoEncontradaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
