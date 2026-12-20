package org.elixo.arquivo.model.dto;

import org.elixo.arquivo.model.entity.ArquivoEntity;

import java.util.UUID;

public record ArquivoResponseDTO(UUID id, String estado, String mimeType, int tamanhoBytes) {
    public static ArquivoResponseDTO converter(ArquivoEntity arquivo) {
        return new ArquivoResponseDTO(arquivo.getId(), "VALIDADO", arquivo.getMimeType(), arquivo.getTamanhoBytes());
    }
}
