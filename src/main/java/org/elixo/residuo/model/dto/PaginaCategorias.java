package org.elixo.residuo.model.dto;

import java.util.List;

/**
 * Uma página da listagem. Se {@code proximoCursor} vier null, não há mais páginas.
 */
public record PaginaCategorias(List<CategoriaResiduoDto> itens, String proximoCursor) {
}
