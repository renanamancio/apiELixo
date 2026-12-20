package org.elixo.anuncio.model.dto;

import org.elixo.enums.EstadoAnuncio;

import java.util.UUID;

public record EventoAnuncioResponseDTO(UUID id, int versao, EstadoAnuncio estado) {
}
