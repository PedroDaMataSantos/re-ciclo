package br.educacao.senai.fatesg.reciclo.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "historico_status")

public class HistoricoStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @Column(name = "id_historico")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_solicitacao",nullable = false)
    private Solicitacao solicitacao;

    @Column(name = "status_anterior",length = 20)
    private String statusAnterior;

    @Column(name = "status_novo",length = 20,nullable = false)
    private String statusNovo;

    @Column(name = "data_alteracao",nullable = false)
    private LocalDateTime dataAlteracao;

    public HistoricoStatus(Solicitacao solicitacao, String statusAnterior, String statusNovo, LocalDateTime dataAlteracao) {
        this.solicitacao = solicitacao;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.dataAlteracao = dataAlteracao;
    }
}
