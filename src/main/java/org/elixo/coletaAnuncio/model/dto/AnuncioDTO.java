package org.elixo.coletaAnuncio.model.dto;

import java.math.BigDecimal;

import org.elixo.enums.*;

public record AnuncioDTO(
    String descricao,
    String conservacao,
    String cidade,
    String bairro,
    ModalidadeAnuncio modalidade,
    TipoMedida tipoMedida,
    BigDecimal saldoDisponivel,
    EstadoAnuncio estado) {
}
