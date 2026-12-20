package org.elixo.anuncio.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.elixo.enums.EstadoAnuncio;
import org.elixo.enums.ModalidadeAnuncio;
import org.elixo.enums.TipoMedida;
import org.elixo.residuo.model.entity.CategoriaResiduoEntity;
import org.elixo.usuario.model.entity.UsuarioEntity;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.OptimisticLock;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "anuncio", indexes = {
        @Index(columnList = "estado, criado_em, id"),
        @Index(columnList = "gerador_id, criado_em, id"),
        @Index(columnList = "categoria_id, cidade, modalidade")})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnuncioEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gerador_id", nullable = false, updatable = false)
    private UsuarioEntity gerador;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaResiduoEntity categoria;

    @Setter
    @Column(name = "descricao", nullable = false, length = 2000)
    private String descricao;

    @Setter
    @Column(name = "conservacao", nullable = false, length = 150)
    private String conservacao;

    @Setter
    @Column(name = "cidade", nullable = false, length = 150)
    private String cidade;

    @Setter
    @Column(name = "bairro", nullable = false, length = 150)
    private String bairro;

    @Setter
    @Column(name = "latitude")
    private Double latitude;

    @Setter
    @Column(name = "longitude")
    private Double longitude;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "modalidade", nullable = false)
    private ModalidadeAnuncio modalidade;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_medida", nullable = false)
    private TipoMedida tipoMedida;

    @Setter
    @Column(name = "saldo_disponivel", nullable = false, precision = 9, scale = 3)
    private BigDecimal saldoDisponivel;

    @Version
    @Column(name = "versao", nullable = false)
    private Integer versao;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoAnuncio estado;

    @Generated
    @ColumnDefault("now()")
    @Column(name = "criado_em", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Setter
    @Column(name = "retirado_em")
    private OffsetDateTime retiradoEm;

    @OneToMany(mappedBy = "anuncio", cascade = CascadeType.ALL, orphanRemoval = true)
    @OptimisticLock(excluded = false)
    @OrderBy("ordem")
    @BatchSize(size = 100)
    private Set<FotoAnuncioEntity> fotos = new LinkedHashSet<>();

    public AnuncioEntity(UsuarioEntity gerador, EstadoAnuncio estado) {
        this.gerador = gerador;
        this.estado = estado;
    }

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UuidCreator.getTimeOrderedEpoch();
        }
    }
}
