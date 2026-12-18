package org.elixo.residuo.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.UUID;

/**
 * Categoria de resíduo eletrônico (ex.: "Celulares", "Baterias", "Monitores").
 * Tabela de referência: V6__create_table_categoria_residuos.sql
 *
 * Usada por outros módulos: Anuncio (coleta) e ecoponto_categoria (ecopontos).
 */
@Entity
@Table(name = "categoria_residuo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CategoriaResiduoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "ativa", nullable = false)
    private boolean ativa = true;

    @Version
    @Column(name = "versao", nullable = false)
    private Integer versao;

    public CategoriaResiduoEntity(String nome) {
        this.nome = Objects.requireNonNull(nome, "nome");
    }

    public void renomear(String novoNome) {
        this.nome = Objects.requireNonNull(novoNome, "novoNome");
    }

    public void ativar() {
        this.ativa = true;
    }

    public void desativar() {
        this.ativa = false;
    }

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UuidCreator.getTimeOrderedEpoch();
        }
    }
}
