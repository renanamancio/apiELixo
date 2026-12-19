package org.elixo.security;


import com.google.firebase.auth.FirebaseToken;
import io.quarkiverse.googlecloudservices.firebase.admin.runtime.authentication.http.FirebasePrincipal;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;
import org.elixo.usuario.model.bo.UsuarioBO;
import org.elixo.usuario.model.entity.UsuarioEntity;


/**
 * Extrai os dados de quem fez a requisição do token do firebase
 */
@RequestScoped
public class UsuarioAutenticado {

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    UsuarioBO usuarioBO;

    public String getUid() {
        return getToken().getUid();
    }

    // Pode ser null a depender da forma de cadastro
    public String getEmail() {
        return getToken().getEmail();
    }

    public boolean emailVerificado() {
        return getToken().isEmailVerified();
    }


    /**
     * Retorna Usuário cadastrado e com conta ativa.
     * OU Lança 404 se não tiver cadastro ou  403 se conta estiver suspensa ou encerrada
     */
    public UsuarioEntity getUsuario() {
        return usuarioBO.buscarUsuarioComAcesso(getUid());
    }

    private FirebaseToken getToken() {
        if (securityIdentity.getPrincipal() instanceof FirebasePrincipal principal) {
            return principal.getToken();
        }
        // Só acontece se o endpoint esquecer o @Authenticated
        throw new NotAuthorizedException("Bearer");
    }


}
