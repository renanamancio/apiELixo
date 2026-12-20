package org.elixo.arquivo.model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.persistence.LockModeType;
import org.elixo.arquivo.model.entity.ArquivoEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ArquivoDAO {
    @Inject
    EntityManager entityManager;

    @Transactional(Transactional.TxType.MANDATORY)
    public void cadastrarArquivo(ArquivoEntity arquivo) {
        entityManager.persist(arquivo);
    }

    public Optional<ArquivoEntity> buscarPorChave(UUID dono, UUID chave) {
        return entityManager.createQuery("from ArquivoEntity a where a.dono.id = :dono and a.chave = :chave", ArquivoEntity.class)
                .setParameter("dono", dono).setParameter("chave", chave).getResultList().stream().findFirst();
    }

    public List<ArquivoEntity> buscarFotosProprias(UUID dono, List<UUID> ids) {
        return entityManager.createQuery("from ArquivoEntity a where a.dono.id = :dono and a.id in :ids", ArquivoEntity.class)
                .setParameter("dono", dono).setParameter("ids", ids).getResultList();
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public Optional<ArquivoEntity> buscarParaGerarAcesso(UUID id, UUID dono) {
        return entityManager.createQuery("from ArquivoEntity a where a.id = :id and a.dono.id = :dono", ArquivoEntity.class)
                .setParameter("id", id).setParameter("dono", dono).setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList().stream().findFirst();
    }

    public Optional<ArquivoEntity> buscarPorAcessoTemporario(UUID id, UUID chave) {
        return entityManager.createQuery("""
                from ArquivoEntity a where a.id = :id and a.chaveAcesso = :chave and a.expiraEm > current_timestamp
                and a.dono.suspensoEm is null and a.dono.encerradoEm is null
                """, ArquivoEntity.class).setParameter("id", id).setParameter("chave", chave)
                .getResultList().stream().findFirst();
    }
}
