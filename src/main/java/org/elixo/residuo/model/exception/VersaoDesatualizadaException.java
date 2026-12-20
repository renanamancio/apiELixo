package org.elixo.residuo.model.exception;

/**
 * Lançada quando a categoria foi alterada por outra pessoa desde a última leitura
 */
public class VersaoDesatualizadaException extends ResiduoException {

    public VersaoDesatualizadaException(String mensagem) {
        super(mensagem);
    }

    public VersaoDesatualizadaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
