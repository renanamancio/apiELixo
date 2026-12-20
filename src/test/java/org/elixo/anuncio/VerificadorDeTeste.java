package org.elixo.anuncio;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.ws.rs.NotAuthorizedException;
import org.elixo.arquivo.security.VerificadorFirebase;

@Alternative
@Priority(1)
@ApplicationScoped
public class VerificadorDeTeste extends VerificadorFirebase {
    @Override
    public String verificar(String token) {
        if (!token.startsWith("teste-")) throw new NotAuthorizedException("Bearer");
        return token;
    }
}
