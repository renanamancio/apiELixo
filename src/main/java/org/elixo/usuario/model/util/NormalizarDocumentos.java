package org.elixo.usuario.model.util;

import java.util.Locale;

/**
 * Classe responsável por normalizar CPF e CPNJ de maneira única para todo o código
 */
public final class NormalizarDocumentos {

    // impede que a classe seja instaciada
    private NormalizarDocumentos(){}

    public static String normalizar(String documento){
        if (documento == null){
            return null;
        }
        String documentoNormalizado = documento.replaceAll("[.\\-/\\s]", "")
                .toUpperCase(Locale.ROOT);
        return documentoNormalizado;
    }
}
