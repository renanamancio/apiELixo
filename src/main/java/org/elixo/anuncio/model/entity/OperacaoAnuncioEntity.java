package org.elixo.anuncio.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.elixo.anuncio.model.enums.TipoOperacaoAnuncio;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Resultado da intenção original, inclusive se o anúncio já tiver mudado desde então. */
@Entity
@Table(name = "operacao_anuncio", uniqueConstraints =
        @UniqueConstraint(columnNames = {"gerador_id", "tipo", "chave"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OperacaoAnuncioEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "gerador_id", nullable = false)
    private UUID geradorId;

    @Column(name = "anuncio_id", nullable = false)
    private UUID anuncioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoOperacaoAnuncio tipo;

    @Column(name = "chave", nullable = false)
    private UUID chave;

    @Column(name = "resumo", nullable = false)
    private String resumo;

    @Column(name = "resposta", nullable = false, columnDefinition = "text")
    private String resposta;

    @Column(name = "acrescimo", precision = 9, scale = 3)
    private BigDecimal acrescimo;

    @Generated
    @ColumnDefault("now()")
    @Column(name = "criado_em", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public OperacaoAnuncioEntity(UUID geradorId, UUID anuncioId, TipoOperacaoAnuncio tipo,
                                 UUID chave, String resumo, String resposta, BigDecimal acrescimo) {
        this.geradorId = geradorId;
        this.anuncioId = anuncioId;
        this.tipo = tipo;
        this.chave = chave;
        this.resumo = resumo;
        this.resposta = resposta;
        this.acrescimo = acrescimo;
    }

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UuidCreator.getTimeOrderedEpoch();
        }
    }
}
