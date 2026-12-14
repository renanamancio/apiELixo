package org.elixo.usuario.security.exception;

import org.elixo.usuario.model.exception.UsuarioException;

/**
 * Lançada quando {@code GESTOR} tenta realizar ação de um {@code SUPERUSUARIO}
 */
public class PermissaoNegadaException extends UsuarioException {
    public PermissaoNegadaException(String mensagem) {
        super(mensagem);
    }

    public PermissaoNegadaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
