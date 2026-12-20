package org.elixo.arquivo.model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.elixo.usuario.model.entity.UsuarioEntity;

@ApplicationScoped
public class AcessoUsuarioDAO {

    @Inject
    EntityManager entityManager;

    // Serializa os comandos do mesmo usuário antes de consultar a chave de idempotência.
    @Transactional(Transactional.TxType.MANDATORY)
    public void bloquearUsuario(UsuarioEntity usuario) {
        entityManager.refresh(usuario, LockModeType.PESSIMISTIC_WRITE);
    }
}
