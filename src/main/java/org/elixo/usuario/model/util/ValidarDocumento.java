package org.elixo.usuario.model.util;

public final class ValidarDocumento {

    private static final int[] PESOS_CNPJ_DIGITO_1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_DIGITO_2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private ValidarDocumento() {
        // Impede que a classe utilitária seja instanciada
    }

    /**
     * Valida um CPF (com ou sem máscara), verificando tamanho,
     * rejeitando sequências repetidas e conferindo os dois dígitos verificadores.
     *
     * @param cpf CPF a ser validado
     * @return {@code true} se o CPF for válido; {@code false} caso contrário
     */
    public static boolean isValidoCpf(String cpf) {
        String cpfNormalizado = NormalizarDocumentos.normalizar(cpf);
        if (cpfNormalizado == null
                || !cpfNormalizado.matches("\\d{11}")
                || cpfNormalizado.matches("(\\d)\\1{10}")) {
            return false;
        }

        int[] digitos = new int[11];
        for (int i = 0; i < 11; i++) {
            digitos[i] = cpfNormalizado.charAt(i) - '0';
        }

        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += digitos[i] * (10 - i);
        }
        int resto = soma % 11;
        int primeiroDigito = (resto < 2) ? 0 : (11 - resto);

        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += digitos[i] * (11 - i);
        }
        resto = soma % 11;
        int segundoDigito = (resto < 2) ? 0 : (11 - resto);

        return primeiroDigito == digitos[9] && segundoDigito == digitos[10];
    }

    /**
     * Valida um CNPJ numérico ou alfanumérico (com ou sem máscara),
     * conforme a regra da Receita Federal (12 posições alfanuméricas + 2 dígitos verificadores).
     *
     * @param cnpj CNPJ a ser validado
     * @return {@code true} se o CNPJ for válido; {@code false} caso contrário
     */
    public static boolean isValidoCnpj(String cnpj) {
        String cnpjNormalizado = NormalizarDocumentos.normalizar(cnpj);
        if (cnpjNormalizado == null
                || !cnpjNormalizado.matches("[A-Z0-9]{12}\\d{2}")
                || cnpjNormalizado.matches("([A-Z0-9])\\1{13}")) {
            return false;
        }

        int[] valores = new int[14];
        for (int i = 0; i < 14; i++) {
            // Regra oficial da Receita Federal: valor = código ASCII - 48
            // '0'..'9' -> 0..9 | 'A'..'Z' -> 17..42
            valores[i] = cnpjNormalizado.charAt(i) - 48;
        }

        int primeiroDigito = calcularDigitoCnpj(valores, PESOS_CNPJ_DIGITO_1);
        int segundoDigito = calcularDigitoCnpj(valores, PESOS_CNPJ_DIGITO_2);

        return primeiroDigito == valores[12] && segundoDigito == valores[13];
    }

    private static int calcularDigitoCnpj(int[] valores, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += valores[i] * pesos[i];
        }
        int resto = soma % 11;
        return (resto < 2) ? 0 : (11 - resto);
    }
}