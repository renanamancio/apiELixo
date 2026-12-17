package org.elixo.usuario.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.elixo.usuario.model.enums.TipoDocumento;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "documento_usuario",
        uniqueConstraints = @UniqueConstraint(columnNames = {"tipo"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DocumentoUsuarioEntity {

    @Id
    @Column(name = "usuario_id")
    private UUID usuarioId;  // Armazena o ID gerado pelo usuário

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId // Copia o ID de "usuario" para o campo "usuarioId" acima
    @JoinColumn(name = "usuario_id", nullable = false, updatable = false)
    private UsuarioEntity usuario;


    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, updatable = false)
    private TipoDocumento tipoDocumento;

    //@Setter
    @NotBlank
    @Size(max = 14)
    @Column(name = "valor", nullable = false, length = 14, unique = true)
    private String valor;

    public DocumentoUsuarioEntity(UsuarioEntity usuario, TipoDocumento tipoDocumento, String valor) {
        this.usuario = Objects.requireNonNull(usuario, "usuario");
        this.tipoDocumento = Objects.requireNonNull(tipoDocumento, "tipoDocumento");
        this.valor = Objects.requireNonNull(valor, "valor");
    }

}
