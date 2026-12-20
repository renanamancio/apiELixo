package org.elixo.anuncio.model.dto;

import java.util.UUID;

public record RetiradaResponseDTO(UUID id, Integer versao) {
    public static RetiradaResponseDTO converter(AnuncioResponseDTO anuncio) {
        return new RetiradaResponseDTO(anuncio.id(), anuncio.versao());
    }
}
