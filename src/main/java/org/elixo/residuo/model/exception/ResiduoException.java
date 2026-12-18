package org.elixo.residuo.model.exception;

/**
 * Exceção base para violações de negócio no módulo de resíduos
 */
public abstract class ResiduoException extends RuntimeException {

    protected ResiduoException(String mensagem) {
        super(mensagem);
    }

    protected ResiduoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
