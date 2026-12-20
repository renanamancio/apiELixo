package org.elixo.anuncio.model.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CursorAnuncioDTO(OffsetDateTime criadoEm, UUID id, Double distancia) {
}
