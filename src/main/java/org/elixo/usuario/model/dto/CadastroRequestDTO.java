package org.elixo.usuario.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.elixo.usuario.model.enums.TipoPessoa;

public record CadastroRequestDTO(
        @NotBlank(message = "Nome não pode ficar vazio")
        String nome,

        @NotNull(message = "Tipo de pessoa é obrigatório")
        TipoPessoa tipoPessoa,

        @NotBlank(message = "Número do documento não pode ficar vazio")
        String valorDocumento
) { }
