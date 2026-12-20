package org.elixo.anuncio.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.elixo.anuncio.model.entity.AnuncioEntity;
import org.elixo.enums.EstadoAnuncio;
import org.elixo.enums.ModalidadeAnuncio;
import org.elixo.enums.TipoMedida;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AnuncioResponseDTO(
        UUID id,
        UUID geradorId,
        UUID categoriaId,
        String descricao,
        String conservacao,
        String cidade,
        String bairro,
        ModalidadeAnuncio modalidade,
        TipoMedida tipoMedida,
        String saldoDisponivel,
        List<FotoAnuncioResponseDTO> fotos,
        Integer versao,
        OffsetDateTime criadoEm,
        EstadoAnuncio estado,
        OffsetDateTime retiradoEm,
        Double distanciaKm
) {
    public static AnuncioResponseDTO converter(AnuncioEntity anuncio, Double distanciaKm) {
        return new AnuncioResponseDTO(
                anuncio.getId(),
                anuncio.getGerador().getId(),
                anuncio.getCategoria().getId(),
                anuncio.getDescricao(),
                anuncio.getConservacao(),
                anuncio.getCidade(),
                anuncio.getBairro(),
                anuncio.getModalidade(),
                anuncio.getTipoMedida(),
                anuncio.getSaldoDisponivel().stripTrailingZeros().toPlainString(),
                anuncio.getFotos().stream().map(FotoAnuncioResponseDTO::converter).toList(),
                anuncio.getVersao(),
                anuncio.getCriadoEm(),
                anuncio.getEstado(),
                anuncio.getRetiradoEm(),
                distanciaKm == null ? null : Math.round(distanciaKm * 10) / 10.0
        );
    }
}
