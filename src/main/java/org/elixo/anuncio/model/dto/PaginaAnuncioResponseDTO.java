package org.elixo.anuncio.model.dto;

import java.util.List;

public record PaginaAnuncioResponseDTO(List<AnuncioResponseDTO> items, String nextCursor) {}
