package br.educacao.senai.fatesg.reciclo.domain.estrutura;

import br.educacao.senai.fatesg.reciclo.domain.entity.Solicitacao;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class No {
    private final Solicitacao solicitacao;
    private int altura = 1;
    private No esquerda;
    private No direita;

    public Long getId() {
        return solicitacao.getId();
    }
}
