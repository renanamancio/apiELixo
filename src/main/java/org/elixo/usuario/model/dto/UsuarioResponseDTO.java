package org.elixo.usuario.model.dto;

import org.elixo.usuario.model.entity.UsuarioEntity;
import org.elixo.usuario.model.enums.TipoPessoa;

import java.util.UUID;

public record UsuarioResponseDTO(
        UUID id,
        String nome,
        String email,
        TipoPessoa tipoPessoa
) {
    public static UsuarioResponseDTO converter(UsuarioEntity usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipoPessoa()
        );
    }
}
