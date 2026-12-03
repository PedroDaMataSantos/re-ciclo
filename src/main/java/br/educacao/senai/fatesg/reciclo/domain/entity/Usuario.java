package br.educacao.senai.fatesg.reciclo.domain.entity;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "usuario")

public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @Column(name = "id_usuario")
    private Long id;

    @NotBlank
    @Column(name = "nome", nullable = false,length = 100)
    private String nome;

    @NotBlank
    @Column(name = "email", nullable = false,length = 100,unique = true)
    private String email;

    @NotBlank
    @Column(name = "senha", nullable = false,length = 100)
    private String senhaHash;

    @Column(name = "telefone",length = 15)
    private String telefone;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoUsuario tipoUsuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ponto")
    private PontoColeta pontoColeta;

    @NotNull
    @Column(name = "data_cadastro", nullable = false)
    private LocalDateTime dataCadastro;

    public Usuario(String nome, String email, String senhaHash, String telefone, TipoUsuario tipoUsuario, LocalDateTime dataCadastro) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.telefone = telefone;
        this.tipoUsuario = tipoUsuario;
        this.dataCadastro = dataCadastro;
    }
}
