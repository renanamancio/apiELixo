package org.elixo.anuncio.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.elixo.arquivo.model.entity.ArquivoEntity;

import java.util.UUID;

@Entity
@Table(name = "foto_anuncio", uniqueConstraints = {
        // A troca de posições só precisa ser única ao fim da transação.
        @UniqueConstraint(columnNames = {"anuncio_id", "ordem"}, options = "deferrable initially deferred"),
        @UniqueConstraint(columnNames = {"anuncio_id", "arquivo_id"}, options = "deferrable initially deferred")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FotoAnuncioEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "anuncio_id", nullable = false, updatable = false)
    private AnuncioEntity anuncio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arquivo_id", nullable = false, updatable = false)
    private ArquivoEntity arquivo;

    @Column(name = "ordem", nullable = false)
    private short ordem;

    public FotoAnuncioEntity(AnuncioEntity anuncio, ArquivoEntity arquivo, short ordem) {
        this.anuncio = anuncio;
        this.arquivo = arquivo;
        this.ordem = ordem;
    }

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UuidCreator.getTimeOrderedEpoch();
        }
    }
}
