package br.edu.senai.fatesg.reciclo.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "item_solicitacao")

public class ItemSolicitacao {
    @EmbeddedId
    private ItemSolicitacaoId id;
}
