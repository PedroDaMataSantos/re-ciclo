package br.educacao.senai.fatesg.reciclo.domain.entity;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusResiduo;
import jakarta.persistence.*;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "residuo")

public class Residuo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @Column(name = "id_residuo")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @NotBlank
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "descricao")
    private String descricao;

    @PositiveOrZero
    @Column(name = "quantidade" , nullable = false)
    private Integer quantidade;

    // BigDecimal preserva o valor decimal do peso sem as aproximações de double.
    // NUMERIC(8,2) permite até 8 dígitos no total, com 2 casas decimais.
    @NotNull
    @Positive
    @Digits(integer = 6, fraction = 2)
    @Column(name = "peso_kg", nullable = false, precision = 8, scale = 2)
    private BigDecimal pesoKg;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20 , nullable = false)
    private StatusResiduo status;

    @Column(name = "data_cadastro",nullable = false)
    private LocalDateTime dataCadastro;

    public Residuo(Usuario usuario, Categoria categoria, String nome, String descricao, Integer quantidade, BigDecimal pesoKg, StatusResiduo status, LocalDateTime dataCadastro) {
        this.usuario = usuario;
        this.categoria = categoria;
        this.nome = nome;
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.pesoKg = pesoKg;
        this.status = status;
        this.dataCadastro = dataCadastro;
    }
}
