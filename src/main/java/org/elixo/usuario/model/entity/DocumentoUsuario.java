package org.elixo.usuario.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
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
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "tipo"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DocumentoUsuario {

    @Id
    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;


    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, updatable = false)
    private TipoDocumento tipoDocumento;

    @Setter
    @NotBlank
    @Size(max = 14)
    @Column(name = "valor", nullable = false, length = 14, unique = true)
    private String valor;

    public DocumentoUsuario(UUID usuarioId, TipoDocumento tipoDocumento, String valor) {
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.tipoDocumento = Objects.requireNonNull(tipoDocumento, "tipoDocumento");
        this.valor = Objects.requireNonNull(valor, "valor");
    }

}
