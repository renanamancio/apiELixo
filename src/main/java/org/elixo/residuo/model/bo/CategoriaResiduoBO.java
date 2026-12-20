package org.elixo.residuo.model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.elixo.residuo.model.dao.CategoriaResiduoDAO;
import org.elixo.residuo.model.dto.AtualizarCategoriaRequest;
import org.elixo.residuo.model.dto.CategoriaResiduoDto;
import org.elixo.residuo.model.dto.PaginaCategorias;
import org.elixo.residuo.model.entity.CategoriaResiduoEntity;
import org.elixo.residuo.model.exception.CategoriaJaExisteException;
import org.elixo.residuo.model.exception.CategoriaNaoEncontradaException;
import org.elixo.residuo.model.exception.CursorInvalidoException;
import org.elixo.residuo.model.exception.VersaoDesatualizadaException;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Regras de negócio das categorias de resíduo.
 * O controller chama este BO; o BO abre as transações e chama o DAO.
 */
@ApplicationScoped
public class CategoriaResiduoBO {

    @Inject
    CategoriaResiduoDAO categoriaDAO;

    public PaginaCategorias listar(boolean apenasAtivas, String cursor, int limite) {
        UUID cursorId = converterCursor(cursor);

        // Busca um item a mais só para saber se existe próxima página
        List<CategoriaResiduoEntity> encontradas = categoriaDAO.listar(apenasAtivas, cursorId, limite + 1);

        boolean temProxima = encontradas.size() > limite;
        List<CategoriaResiduoEntity> pagina = temProxima ? encontradas.subList(0, limite) : encontradas;
        String proximoCursor = temProxima ? pagina.get(pagina.size() - 1).getId().toString() : null;

        return new PaginaCategorias(pagina.stream().map(CategoriaResiduoDto::de).toList(), proximoCursor);
    }

    public CategoriaResiduoDto buscar(UUID id) {
        return CategoriaResiduoDto.de(buscarEntity(id));
    }

    @Transactional
    public CategoriaResiduoDto criar(String nome) {
        String nomeLimpo = nome.trim();
        if (categoriaDAO.existeComNome(nomeLimpo, null)) {
            throw new CategoriaJaExisteException("Já existe uma categoria chamada \"" + nomeLimpo + "\"");
        }
        CategoriaResiduoEntity nova = new CategoriaResiduoEntity(nomeLimpo);
        categoriaDAO.cadastrar(nova);
        categoriaDAO.sincronizar();
        return CategoriaResiduoDto.de(nova);
    }

    @Transactional
    public CategoriaResiduoDto atualizar(UUID id, AtualizarCategoriaRequest pedido) {
        CategoriaResiduoEntity categoria = buscarEntity(id);

        if (!Objects.equals(categoria.getVersao(), pedido.versao())) {
            throw new VersaoDesatualizadaException(
                    "A categoria foi alterada por outra pessoa. Recarregue e tente de novo.");
        }

        if (pedido.nome() != null) {
            String nomeLimpo = pedido.nome().trim();
            if (nomeLimpo.isEmpty()) {
                throw new IllegalArgumentException("O nome não pode ficar em branco");
            }
            if (categoriaDAO.existeComNome(nomeLimpo, id)) {
                throw new CategoriaJaExisteException("Já existe uma categoria chamada \"" + nomeLimpo + "\"");
            }
            categoria.renomear(nomeLimpo);
        }

        if (pedido.ativa() != null) {
            if (pedido.ativa()) {
                categoria.ativar();
            } else {
                categoria.desativar();
            }
        }

        categoriaDAO.sincronizar();
        return CategoriaResiduoDto.de(categoria);
    }

    /**
     * Para outros módulos (ex.: anúncio) buscarem a categoria pelo id.
     */
    public CategoriaResiduoEntity buscarEntity(UUID id) {
        return categoriaDAO.buscarPorId(id)
                .orElseThrow(() -> new CategoriaNaoEncontradaException("Categoria " + id + " não encontrada"));
    }

    private UUID converterCursor(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(cursor);
        } catch (IllegalArgumentException e) {
            throw new CursorInvalidoException("Cursor inválido: " + cursor, e);
        }
    }
}
