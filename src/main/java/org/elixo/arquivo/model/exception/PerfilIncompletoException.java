package org.elixo.arquivo.model.exception;

public class PerfilIncompletoException extends ArquivoException {
    public PerfilIncompletoException() {
        super("PERFIL_INCOMPLETO", "Conclua seu cadastro para continuar.");
    }
}
