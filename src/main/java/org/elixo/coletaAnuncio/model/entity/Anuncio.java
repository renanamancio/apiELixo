package org.elixo.coletaAnuncio.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.AccessLevel;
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
public class Anuncio {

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

  public Anuncio(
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
    this.descricao = Objects.requireNonNull(descricao, "descricao");
    this.conservacao = Objects.requireNonNull(conservacao, "conservacao");
    this.cidade = Objects.requireNonNull(cidade, "cidade");
    this.bairro = Objects.requireNonNull(bairro, "bairro");
    this.modalidade = Objects.requireNonNull(modalidade, "modalidade");
    this.tipoMedida = Objects.requireNonNull(tipoMedida, "tipoMedida");
    this.saldoDisponivel = Objects.requireNonNull(saldoDisponivel, "saldoDisponivel");
    this.estado = Objects.requireNonNull(estado, "estado");
    this.geradorId = Objects.requireNonNull(gerador, "gerador");
    this.categoriaId = Objects.requireNonNull(categoria, "categoria");
  }

  @PrePersist
  protected void onCreate() {
    if (this.id == null) {
      this.id = UuidCreator.getTimeOrderedEpoch();
    }
  }
}
