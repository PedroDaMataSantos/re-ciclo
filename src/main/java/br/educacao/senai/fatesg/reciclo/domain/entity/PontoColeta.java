package br.educacao.senai.fatesg.reciclo.domain.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "ponto_coleta")

public class PontoColeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @Column(name = "id_ponto")
    private Long id;

    @NotBlank
    @Column(name = "nome",length = 100 , nullable = false)
    private String nome;

    @NotBlank
    @Column(name="endereco",length = 200, nullable = false)
    private String endereco;

    @NotBlank
    @Column(name = "cidade",length = 80 , nullable = false)
    private String cidade;

    @Column(name = "telefone",length = 15)
    public String telefone;

    @Column(name = "horario_funcionamento" ,length = 100)
    private String horario;

    @Column(name = "ativo")
    private boolean ativo;

    public PontoColeta(String nome, String endereco, String cidade, String telefone, String horario, boolean ativo) {
        this.nome = nome;
        this.endereco = endereco;
        this.cidade = cidade;
        this.telefone = telefone;
        this.horario = horario;
        this.ativo = ativo;
    }
}
