package org.elixo.usuario.model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.elixo.usuario.model.entity.DocumentoUsuarioEntity;

import java.util.Optional;
import java.util.UUID;

/**
 * Acesso aos dados do documento do usuário.
 * Fica a cargo do {@code UsuarioBO} abrir as transações
 */
@ApplicationScoped
public class DocumentoUsuarioDAO {

    @Inject
    EntityManager entityManager;

    //Coloquei pois é necessário estar junto com inserção dos demais dados do usuário na transação
    @Transactional(Transactional.TxType.MANDATORY)
    public void cadastrarDocumento(DocumentoUsuarioEntity documentoUsuario) {
        entityManager.persist(documentoUsuario);
    }

    // Impede o mesmo documento em duas contas diferentes
    public boolean existePorValor(String valor) {
        //language=jpql
        String jpql = "SELECT du.valor FROM DocumentoUsuarioEntity du WHERE du.valor = :valor";
        return !entityManager
                .createQuery(jpql, String.class)
                .setParameter("valor", valor)
                .setMaxResults(1)
                .getResultList()
                .isEmpty();
    }

    public Optional<DocumentoUsuarioEntity> buscarPorUsuarioId(UUID usuarioId) {
        return Optional.ofNullable(entityManager.find(DocumentoUsuarioEntity.class, usuarioId));
    }

}
