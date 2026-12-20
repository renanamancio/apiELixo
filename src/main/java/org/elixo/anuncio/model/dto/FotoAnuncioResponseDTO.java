package org.elixo.anuncio.model.dto;

import org.elixo.anuncio.model.entity.AnuncioEntity;
import org.elixo.anuncio.model.entity.FotoAnuncioEntity;
import org.elixo.enums.EstadoAnuncio;

import java.util.UUID;

public record FotoAnuncioResponseDTO(UUID id, String url) {
    public static FotoAnuncioResponseDTO converter(FotoAnuncioEntity foto) {
        UUID arquivoId = foto.getArquivo().getId();
        AnuncioEntity anuncio = foto.getAnuncio();
        String url = anuncio.getEstado() == EstadoAnuncio.PUBLICADO
                ? "/api/v1/anuncios/" + anuncio.getId() + "/fotos/" + arquivoId
                : "/api/v1/arquivos/" + arquivoId + "/conteudo";
        return new FotoAnuncioResponseDTO(arquivoId, url);
    }
}
