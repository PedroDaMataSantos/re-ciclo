package br.educacao.senai.fatesg.reciclo.dto;

import br.educacao.senai.fatesg.reciclo.enums.TipoSolicitacao;

import java.time.LocalDate;
import java.util.List;

public record SolicitacaoRequest(
        Long pontoColetaId,
        TipoSolicitacao tipoSolicitacao,
        LocalDate dataAgendada,
        String enderecoColeta,
        String observacao,
        List<Long> residuoIds
) {
}
