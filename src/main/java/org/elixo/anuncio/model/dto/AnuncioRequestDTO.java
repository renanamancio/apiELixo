package org.elixo.anuncio.model.dto;

import org.elixo.enums.ModalidadeAnuncio;
import org.elixo.enums.TipoMedida;

import java.util.List;
import java.util.UUID;

public record AnuncioRequestDTO(
        UUID categoriaId,
        String descricao,
        String conservacao,
        String cidade,
        String bairro,
        ModalidadeAnuncio modalidade,
        TipoMedida tipoMedida,
        String quantidade,
        List<UUID> fotos,
        Double latitude,
        Double longitude,
        Integer versao
) {
}
