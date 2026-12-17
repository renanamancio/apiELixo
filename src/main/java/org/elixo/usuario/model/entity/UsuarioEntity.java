package org.elixo.usuario.model.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.elixo.usuario.model.enums.Permissao;
import org.elixo.usuario.model.enums.StatusConta;
import org.elixo.usuario.model.enums.TipoDocumento;
import org.elixo.usuario.model.enums.TipoPessoa;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.GeneratedColumn;

import java.time.OffsetDateTime;
import java.util.*;

@Entity
@Table(name = "usuario")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UsuarioEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "firebase_uid", nullable = false, updatable = false, unique = true)
    private String firebaseUid;

    @Setter
    @NotBlank
    @Size(max = 150)
    @Column(name = "nome", nullable = false, length = 150)
    private String nome;


    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pessoa", nullable = false, updatable = false)
    private TipoPessoa tipoPessoa;


    @Setter
    @Email
    @NotBlank
    @Column(name = "email", nullable = false)
    private String email;

    @Setter
    @Column(name = "email_verificado_em")
    private OffsetDateTime emailVerificadoEm;

    @Setter
    @Column(name = "suspenso_em")
    private OffsetDateTime suspensoEm;

    @Setter
    @Column(name = "encerrado_em")
    private OffsetDateTime encerradoEm;

    @Enumerated(EnumType.STRING)
    @GeneratedColumn("""
            case when encerrado_em is null then
                case tipo_pessoa when 'PF' then 'CPF' else 'CNPJ' end
            end
            """)
    @Column(name = "tipo_documento_ativo", insertable = false, updatable = false)
    private TipoDocumento tipoDocumentoAtivo;

    @Generated
    @ColumnDefault("now()")
    @Column(name = "criado_em", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Version
    @Column(name = "versao", nullable = false)
    private Integer versao;

    @Setter
    @Column(name = "conta_ficticia", nullable = false)
    private boolean contaFicticia = false;

    @Setter
    @Column(name = "simulacao_email_elegivel", nullable = false)
    private boolean simulacaoEmailElegivel = false;


    @ElementCollection(fetch = FetchType.EAGER) // Carrega junto com o usuário (comum para roles/permissões)
    @CollectionTable(
            name = "usuario_permissao", // Nome da tabela auxiliar que o JPA vai usar
            joinColumns = @JoinColumn(name = "usuario_id")  // FK apontando para usuarios.id
    )
    @Getter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING) // Salva o texto ("GESTOR") em vez do número (0, 1, 2)
    @Column(name = "permissao", nullable = false) // Nome da coluna que guarda o valor do enum
    private Set<Permissao> permissoes = new HashSet<>();

    public Set<Permissao> getPermissoes() {
        return Collections.unmodifiableSet(this.permissoes);
    }

    public void adicionarPermissao(Permissao permissao) {
        this.permissoes.add(Objects.requireNonNull(permissao, "permissao"));
    }

    public void removerPermissao(Permissao permissao) {
        this.permissoes.remove(permissao);
    }


    public UsuarioEntity(String firebaseUid, String nome, TipoPessoa tipoPessoa, String email) {
        this.id = UuidCreator.getTimeOrderedEpoch();
        this.firebaseUid = Objects.requireNonNull(firebaseUid, "firebaseUid");
        this.nome = Objects.requireNonNull(nome, "nome");
        this.tipoPessoa = Objects.requireNonNull(tipoPessoa, "tipoPessoa");
        this.email = Objects.requireNonNull(email, "email");
    }

    public StatusConta getStatusConta() {
        if (this.encerradoEm != null) {
            return StatusConta.ENCERRADA;
        }
        if (this.suspensoEm != null) {
            return StatusConta.SUSPENSA;
        }
        return StatusConta.ATIVA;
    }

}
