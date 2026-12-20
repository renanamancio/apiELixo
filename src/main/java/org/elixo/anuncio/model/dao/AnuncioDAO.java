package org.elixo.anuncio.model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.Tuple;
import jakarta.transaction.Transactional;
import org.elixo.anuncio.model.dto.AnuncioConsultaDTO;
import org.elixo.anuncio.model.dto.CursorAnuncioDTO;
import org.elixo.anuncio.model.dto.FiltroAnuncioRequestDTO;
import org.elixo.anuncio.model.entity.AnuncioEntity;
import org.elixo.anuncio.model.enums.OrdemAnuncio;
import org.elixo.arquivo.model.entity.ArquivoEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class AnuncioDAO {
    // Lei dos cossenos esférica, com o argumento de acos limitado para erros de arredondamento.
    private static final String DISTANCIA = """
            (6371.0088D * acos(least(1.0D, greatest(-1.0D,
                :senLat * sin(radians(a.latitude)) + :cosLat * cos(radians(a.latitude))
                * cos(radians(a.longitude - :lon))))))
            """;

    @Inject
    EntityManager entityManager;

    @Transactional(Transactional.TxType.MANDATORY)
    public void cadastrarAnuncio(AnuncioEntity anuncio) {
        entityManager.persist(anuncio);
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public void sincronizar() {
        entityManager.flush();
    }

    public Optional<AnuncioEntity> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(AnuncioEntity.class, id));
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public Optional<AnuncioEntity> buscarParaAtualizar(UUID id) {
        return Optional.ofNullable(entityManager.find(AnuncioEntity.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public Optional<ArquivoEntity> buscarFotoPublica(UUID anuncio, UUID arquivo) {
        return entityManager.createQuery("""
                select f.arquivo from AnuncioEntity a join a.fotos f
                where a.id = :anuncio and a.estado = PUBLICADO and f.arquivo.id = :arquivo
                """, ArquivoEntity.class)
                .setParameter("anuncio", anuncio).setParameter("arquivo", arquivo)
                .getResultList().stream().findFirst();
    }

    public List<AnuncioConsultaDTO> listar(UUID gerador, FiltroAnuncioRequestDTO filtro,
                                           CursorAnuncioDTO posicao, int quantidade) {
        boolean localizar = filtro != null && filtro.latitude() != null;
        boolean porDistancia = filtro != null && filtro.ordenarPor() == OrdemAnuncio.DISTANCIA;
        var parametros = new HashMap<String, Object>();
        StringBuilder jpql = new StringBuilder("select a");
        if (localizar) {
            jpql.append(", ").append(DISTANCIA).append(" as km");
        }
        jpql.append(" from AnuncioEntity a where ");
        if (gerador != null) {
            jpql.append("a.gerador.id = :gerador");
            parametros.put("gerador", gerador);
        } else {
            jpql.append("a.estado = PUBLICADO and a.saldoDisponivel > 0");
            filtrar(jpql, parametros, "categoria.id", "categoria", filtro.categoriaId());
            filtrar(jpql, parametros, "modalidade", "modalidade", filtro.modalidade());
            filtrar(jpql, parametros, "cidade", "cidade", filtro.cidade());
            filtrar(jpql, parametros, "bairro", "bairro", filtro.bairro());
            filtrar(jpql, parametros, "conservacao", "conservacao", filtro.conservacao());
        }
        if (localizar) {
            jpql.append(" and a.latitude is not null and a.longitude is not null");
            parametros.put("senLat", Math.sin(Math.toRadians(filtro.latitude())));
            parametros.put("cosLat", Math.cos(Math.toRadians(filtro.latitude())));
            parametros.put("lon", filtro.longitude());
            if (filtro.raioKm() != null) {
                jpql.append(" and ").append(DISTANCIA).append(" <= :raio");
                parametros.put("raio", filtro.raioKm());
            }
        }
        if (posicao != null) {
            String anteriores = "(a.criadoEm < :data or (a.criadoEm = :data and a.id < :id))";
            parametros.put("data", posicao.criadoEm());
            parametros.put("id", posicao.id());
            if (porDistancia) {
                jpql.append(" and (").append(DISTANCIA).append(" > :kmAnterior or (")
                        .append(DISTANCIA).append(" = :kmAnterior and ").append(anteriores).append("))");
                parametros.put("kmAnterior", posicao.distancia());
            } else {
                jpql.append(" and ").append(anteriores);
            }
        }
        jpql.append(" order by ").append(porDistancia ? "km, " : "").append("a.criadoEm desc, a.id desc");
        var consulta = entityManager.createQuery(jpql.toString(), Tuple.class);
        parametros.forEach(consulta::setParameter);
        return consulta.setMaxResults(quantidade).getResultList().stream()
                .map(linha -> new AnuncioConsultaDTO(linha.get(0, AnuncioEntity.class),
                        localizar ? linha.get(1, Double.class) : null))
                .toList();
    }

    private static void filtrar(StringBuilder jpql, Map<String, Object> parametros,
                                String campo, String nome, Object valor) {
        if (valor == null) {
            return;
        }
        if (valor instanceof String) {
            jpql.append(" and lower(a.").append(campo).append(") = lower(:").append(nome).append(")");
        } else {
            jpql.append(" and a.").append(campo).append(" = :").append(nome);
        }
        parametros.put(nome, valor);
    }
}
