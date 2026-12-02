package br.edu.senai.fatesg.reciclo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "item_solicitacao")
public class ItemSolicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_solicitacao")
    private Long id;

    // Cada item liga uma solicitação a um único resíduo.
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_solicitacao", nullable = false)
    private Solicitacao solicitacao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_residuo", nullable = false)
    private Residuo residuo;

    public ItemSolicitacao(Solicitacao solicitacao, Residuo residuo) {
        this.solicitacao = solicitacao;
        this.residuo = residuo;
    }
}
