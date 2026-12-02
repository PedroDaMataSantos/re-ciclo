package br.edu.senai.fatesg.reciclo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ItemSolicitacaoId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "id_solicitacao", nullable = false)
    private Integer solicitacaoId;

    @Column(name = "id_residuo", nullable = false)
    private Integer residuoId;
}
