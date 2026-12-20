package org.elixo.anuncio.model.dto;

import java.util.List;
import java.util.UUID;

public record ErroResponseDTO(String code, String message, List<String> fieldErrors, UUID traceId) {
}
