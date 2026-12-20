package org.elixo.usuario.model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.elixo.usuario.model.entity.UsuarioEntity;

import java.util.Optional;
import java.util.UUID;

/**
 * Acesso aos dados do usuários.
 * Fica a cargo do {@code UsuarioBO} abrir as transações
 */
@ApplicationScoped
public class UsuarioDAO {

    @Inject
    EntityManager entityManager;

    //Coloquei pois é necessário estar junto com inserção de documento na transação
    @Transactional(Transactional.TxType.MANDATORY)
    public void cadastrarUsuario(UsuarioEntity novoUsuario) {
        entityManager.persist(novoUsuario);
    }

    public Optional<UsuarioEntity> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(UsuarioEntity.class, id));
    }

    public Optional<UsuarioEntity> buscarPorFirebaseUid(String firebaseUid) {
        //language=jpql
        String jpql = "SELECT u FROM UsuarioEntity  u WHERE u.firebaseUid = :firebaseUid";
        return entityManager
                .createQuery(jpql, UsuarioEntity.class)
                .setParameter("firebaseUid", firebaseUid)
                .getResultStream()
                .findFirst();
    }


}