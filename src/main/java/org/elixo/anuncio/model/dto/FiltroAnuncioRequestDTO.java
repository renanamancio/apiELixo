package org.elixo.anuncio.model.dto;

import org.elixo.anuncio.model.enums.OrdemAnuncio;
import org.elixo.enums.ModalidadeAnuncio;

import java.util.UUID;

public record FiltroAnuncioRequestDTO(
        UUID categoriaId,
        String conservacao,
        String cidade,
        String bairro,
        ModalidadeAnuncio modalidade,
        Double latitude,
        Double longitude,
        Double raioKm,
        OrdemAnuncio ordenarPor
) {
}
