package org.elixo.coletaAnuncio.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

import org.elixo.enums.EstadoAnuncio;
import org.elixo.enums.ModalidadeAnuncio;
import org.elixo.enums.TipoMedida;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "anuncio")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor 
public class AnuncioEntity {

  @Id
  @Column(name = "id", nullable = false, updatable = false)
  private UUID id;

  @Setter
  @Column(name = "descricao", nullable = false)
  private String descricao;

  @Setter
  @Column(name = "conservacao", nullable = false)
  private String conservacao;

  @Setter
  @Column(name = "cidade", nullable = false)
  private String cidade;

  @Setter
  @Column(name = "bairro", nullable = false)
  private String bairro;

  @Enumerated(EnumType.STRING)
  @Column(name = "modalidade", nullable = false, updatable = false)
  private ModalidadeAnuncio modalidade;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_medida", nullable = false)
  private TipoMedida tipoMedida;

  @Setter
  @Column(name = "saldo_disponivel", nullable = false, precision = 9, scale = 3)
  private BigDecimal saldoDisponivel;

  @Version
  @Column(name = "versao", nullable = false)
  private Integer versao;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false)
  private EstadoAnuncio estado;

  @Generated 
  @Column(name = "criado_em", nullable = false, updatable = false)
  private OffsetDateTime criadoEm;
  
  @Column(name = "retirado_em", nullable = true)
  private OffsetDateTime retiradoEm;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "gerador_id", nullable = false)
  private UUID geradorId; //depois corrigir com a entity implementada

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "categoria_id", nullable = false)
  private UUID categoriaId; //depois corrigir com a entity implementada

  public AnuncioEntity(
      String descricao,
      String conservacao,
      String cidade,
      String bairro,
      ModalidadeAnuncio modalidade,
      TipoMedida tipoMedida,
      BigDecimal saldoDisponivel,
      EstadoAnuncio estado,
      GeradorEntity gerador,
      CategoriaResiduoEntity categoria) {
    this.descricao = descricao;
    this.conservacao = conservacao;
    this.cidade = cidade;
    this.bairro = bairro;
    this.modalidade = modalidade;
    this.tipoMedida = tipoMedida;
    this.saldoDisponivel = saldoDisponivel;
    this.estado = estado;
    this.geradorId = gerador;
    this.categoriaId = categoria;
  }

  @PrePersist
  protected void onCreate() {
    if (this.id == null) {
      this.id = UuidCreator.getTimeOrderedEpoch();
    }
  }
}
