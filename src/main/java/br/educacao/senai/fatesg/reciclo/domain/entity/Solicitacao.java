package br.educacao.senai.fatesg.reciclo.domain.entity;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoSolicitacao;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "solicitacao")

public class Solicitacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @Column(name = "id_solicitacao")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_ponto", nullable = false)
    private PontoColeta pontoColeta;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo",nullable = false,length = 20)
    private TipoSolicitacao tipoSolicitacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",nullable = false,length = 20)
    private StatusSolicitacao status;

    @Column(name = "data_solicitacao", nullable = false)
    private LocalDateTime dataSolicitacao;

    @Column(name = "data_agendada", nullable = false)
    private Date dataAgendada;

    //A obrigatoriedade caso seja coleta sera implementada no Service
    @Column(name = "endereco_coleta", length = 200)
    private String enderecoColeta;

    @Column(name = "observacao")
    private String observacao;

    public Solicitacao(Usuario usuario, PontoColeta pontoColeta, TipoSolicitacao tipoSolicitacao, StatusSolicitacao status, LocalDateTime dataSolicitacao, Date dataAgendada, String enderecoColeta, String observacao) {
        this.usuario = usuario;
        this.pontoColeta = pontoColeta;
        this.tipoSolicitacao = tipoSolicitacao;
        this.status = status;
        this.dataSolicitacao = dataSolicitacao;
        this.dataAgendada = dataAgendada;
        this.enderecoColeta = enderecoColeta;
        this.observacao = observacao;
    }
}
