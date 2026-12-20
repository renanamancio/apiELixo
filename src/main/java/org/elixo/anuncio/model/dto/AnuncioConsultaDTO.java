package org.elixo.anuncio.model.dto;

import org.elixo.anuncio.model.entity.AnuncioEntity;

public record AnuncioConsultaDTO(AnuncioEntity anuncio, Double distanciaKm) {
}
