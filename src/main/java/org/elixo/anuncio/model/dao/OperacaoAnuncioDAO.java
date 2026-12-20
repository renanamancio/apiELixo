package org.elixo.anuncio.model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.elixo.anuncio.model.entity.OperacaoAnuncioEntity;
import org.elixo.anuncio.model.enums.TipoOperacaoAnuncio;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class OperacaoAnuncioDAO {
    @Inject
    EntityManager entityManager;

    public Optional<OperacaoAnuncioEntity> buscarPorChave(UUID gerador, TipoOperacaoAnuncio tipo, UUID chave) {
        return entityManager.createQuery("""
                from OperacaoAnuncioEntity o
                where o.geradorId = :gerador and o.tipo = :tipo and o.chave = :chave
                """, OperacaoAnuncioEntity.class)
                .setParameter("gerador", gerador).setParameter("tipo", tipo).setParameter("chave", chave)
                .getResultList().stream().findFirst();
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public void cadastrarOperacao(OperacaoAnuncioEntity operacao) {
        entityManager.persist(operacao);
    }
}
