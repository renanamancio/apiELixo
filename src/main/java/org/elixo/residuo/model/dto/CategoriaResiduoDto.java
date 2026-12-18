package org.elixo.residuo.model.dto;

import org.elixo.residuo.model.entity.CategoriaResiduoEntity;

import java.util.UUID;

/**
 * JSON devolvido ao cliente. Nunca devolvemos a entity direto.
 */
public record CategoriaResiduoDto(UUID id, String nome, boolean ativa, Integer versao) {

    public static CategoriaResiduoDto de(CategoriaResiduoEntity entity) {
        return new CategoriaResiduoDto(entity.getId(), entity.getNome(), entity.isAtiva(), entity.getVersao());
    }
}
