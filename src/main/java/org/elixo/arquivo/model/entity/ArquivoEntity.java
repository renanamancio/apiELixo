package org.elixo.arquivo.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.elixo.usuario.model.entity.UsuarioEntity;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.LazyGroup;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "arquivo", uniqueConstraints = @UniqueConstraint(columnNames = {"dono_id", "chave"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ArquivoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dono_id", nullable = false, updatable = false)
    private UsuarioEntity dono;

    @Column(name = "chave", nullable = false, updatable = false)
    private UUID chave;

    @Column(name = "mime_type", nullable = false)
    private String mimeType;

    @Column(name = "tamanho_bytes", nullable = false)
    private int tamanhoBytes;

    @Generated
    @ColumnDefault("now()")
    @Column(name = "criado_em", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Setter
    @Column(name = "chave_acesso")
    private UUID chaveAcesso;

    @Setter
    @Column(name = "expira_em")
    private OffsetDateTime expiraEm;

    @Basic(fetch = FetchType.LAZY)
    @LazyGroup("original")
    @Column(name = "conteudo", nullable = false, columnDefinition = "bytea")
    private byte[] conteudo;

    @Basic(fetch = FetchType.LAZY)
    @LazyGroup("previa")
    @Column(name = "previa", nullable = false, columnDefinition = "bytea")
    private byte[] previa;

    public ArquivoEntity(UsuarioEntity dono, UUID chave, String mimeType, byte[] conteudo, byte[] previa) {
        this.dono = dono;
        this.chave = chave;
        this.mimeType = mimeType;
        this.tamanhoBytes = conteudo.length;
        this.conteudo = conteudo;
        this.previa = previa;
    }

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UuidCreator.getTimeOrderedEpoch();
        }
    }
}
