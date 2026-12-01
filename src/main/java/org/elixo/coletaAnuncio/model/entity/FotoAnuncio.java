package org.elixo.coletaAnuncio.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
    name = "foto_anuncio",
    uniqueConstraints = @UniqueConstraint(columnNames = {"anuncio_id", "arquivo_id"}))
@IdClass(FotoAnuncio.Chave.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FotoAnuncio {

  @Id
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "anuncio_id", nullable = false, updatable = false)
  private Anuncio anuncio;

  @Id
  @Column(name = "ordem", nullable = false, updatable = false)
  private short ordem;

  @Column(name = "arquivo_id", nullable = false)
  private UUID arquivoId; //depois corrigir com a entity implementada

  public FotoAnuncio(Anuncio anuncio, UUID arquivoId, int ordem) {
    if (ordem < 1 || ordem > 6) {
      throw new IllegalArgumentException("A ordem da foto deve estar entre 1 e 6.");
    }
    this.anuncio = Objects.requireNonNull(anuncio, "anuncio");
    this.arquivoId = Objects.requireNonNull(arquivoId, "arquivoId");
    this.ordem = (short) ordem;
  }

  public record Chave(UUID anuncio, short ordem) {}
}
