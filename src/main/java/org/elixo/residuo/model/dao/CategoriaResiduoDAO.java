package org.elixo.residuo.model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.elixo.residuo.model.entity.CategoriaResiduoEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Acesso aos dados das categorias de resíduo.
 * Fica a cargo do {@code CategoriaResiduoBO} abrir as transações.
 */
@ApplicationScoped
public class CategoriaResiduoDAO {

    @Inject
    EntityManager entityManager;

    @Transactional(Transactional.TxType.MANDATORY)
    public void cadastrar(CategoriaResiduoEntity categoria) {
        entityManager.persist(categoria);
    }

    public Optional<CategoriaResiduoEntity> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(CategoriaResiduoEntity.class, id));
    }

    /**
     * Verifica se já existe categoria com o mesmo nome, ignorando maiúsculas e espaços nas pontas.
     * Espelha o índice único categoria_nome_unico (lower(btrim(nome))).
     *
     * @param ignorarId id a desconsiderar (útil ao renomear a própria categoria); pode ser null
     */
    public boolean existeComNome(String nome, UUID ignorarId) {
        //language=jpql
        String jpql = "SELECT COUNT(c) FROM CategoriaResiduoEntity c WHERE LOWER(TRIM(c.nome)) = LOWER(TRIM(:nome))";
        if (ignorarId != null) {
            jpql += " AND c.id <> :ignorarId";
        }
        TypedQuery<Long> query = entityManager.createQuery(jpql, Long.class).setParameter("nome", nome);
        if (ignorarId != null) {
            query.setParameter("ignorarId", ignorarId);
        }
        return query.getSingleResult() > 0;
    }

    /**
     * Lista categorias em ordem de id (UUID v7 cresce com o tempo de criação).
     * Paginação por cursor: devolve os registros com id maior que o cursor.
     *
     * @param apenasAtivas se true, traz só as ativas
     * @param cursor       id do último item da página anterior; null na primeira página
     * @param quantidade   máximo de itens a devolver
     */
    public List<CategoriaResiduoEntity> listar(boolean apenasAtivas, UUID cursor, int quantidade) {
        StringBuilder jpql = new StringBuilder("SELECT c FROM CategoriaResiduoEntity c WHERE 1 = 1");
        if (apenasAtivas) {
            jpql.append(" AND c.ativa = true");
        }
        if (cursor != null) {
            jpql.append(" AND c.id > :cursor");
        }
        jpql.append(" ORDER BY c.id");

        TypedQuery<CategoriaResiduoEntity> query =
                entityManager.createQuery(jpql.toString(), CategoriaResiduoEntity.class);
        if (cursor != null) {
            query.setParameter("cursor", cursor);
        }
        return query.setMaxResults(quantidade).getResultList();
    }

    /**
     * Envia as alterações pendentes ao banco agora, para que a versão
     * devolvida ao cliente já seja a nova.
     */
    @Transactional(Transactional.TxType.MANDATORY)
    public void sincronizar() {
        entityManager.flush();
    }
}
