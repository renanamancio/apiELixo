package org.elixo.arquivo.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.core.HttpHeaders;

/** Extrai o UID autenticado para os controllers de arquivo e anúncio. */
@RequestScoped
public class UsuarioAutenticado {

    @Inject
    HttpHeaders headers;

    @Inject
    VerificadorFirebase verificadorFirebase;

    public String getUid() {
        String cabecalho = headers.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (cabecalho == null || !cabecalho.regionMatches(true, 0, "Bearer ", 0, 7)
                || cabecalho.substring(7).isBlank()) {
            throw new NotAuthorizedException("Bearer");
        }
        return verificadorFirebase.verificar(cabecalho.substring(7).strip());
    }
}
