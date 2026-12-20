package org.elixo.arquivo.security;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.CreationException;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;
import org.elixo.arquivo.model.exception.ServicoIndisponivelException;

@ApplicationScoped
public class VerificadorFirebase {
    @Inject
    Instance<FirebaseAuth> firebase;

    public String verificar(String token) {
        try {
            return firebase.get().verifyIdToken(token, true).getUid();
        } catch (FirebaseAuthException e) {
            switch (e.getAuthErrorCode()) {
                case INVALID_ID_TOKEN, REVOKED_ID_TOKEN, EXPIRED_ID_TOKEN, USER_DISABLED,
                        USER_NOT_FOUND, TENANT_ID_MISMATCH -> throw new NotAuthorizedException("Bearer");
                case null, default -> throw indisponivel();
            }
        } catch (IllegalArgumentException e) {
            throw new NotAuthorizedException("Bearer");
        } catch (IllegalStateException | CreationException e) {
            throw indisponivel();
        }
    }

    private static ServicoIndisponivelException indisponivel() {
        return new ServicoIndisponivelException("AUTENTICACAO_INDISPONIVEL", "Não foi possível verificar a sessão.");
    }
}
