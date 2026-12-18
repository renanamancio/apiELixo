package org.elixo.residuo.model.exception;

/**
 * Lançada quando já existe categoria com o mesmo nome
 */
public class CategoriaJaExisteException extends ResiduoException {

    public CategoriaJaExisteException(String mensagem) {
        super(mensagem);
    }

    public CategoriaJaExisteException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
