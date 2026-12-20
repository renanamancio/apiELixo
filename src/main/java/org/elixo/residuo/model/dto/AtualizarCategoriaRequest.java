package org.elixo.residuo.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

/**
 * Corpo do PATCH /api/v1/categorias/{id}.
 * Campos null não são alterados. {@code versao} é obrigatória para evitar
 * que duas pessoas sobrescrevam a alteração uma da outra (lock otimista).
 */
public record AtualizarCategoriaRequest(
        @Size(min = 1, max = 100, message = "O nome deve ter entre 1 e 100 caracteres")
        @Pattern(regexp = ".*\\S.*", message = "O nome não pode ficar em branco")
        String nome,
        Boolean ativa,
        @NotNull(message = "A versão é obrigatória")
        Integer versao) {
}
