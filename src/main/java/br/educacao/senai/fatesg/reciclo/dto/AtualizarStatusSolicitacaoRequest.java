package br.educacao.senai.fatesg.reciclo.dto;

import br.educacao.senai.fatesg.reciclo.enums.StatusSolicitacao;

public record AtualizarStatusSolicitacaoRequest(
        StatusSolicitacao status
) {
}
