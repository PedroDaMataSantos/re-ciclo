package br.educacao.senai.fatesg.reciclo.application.dto.request;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoSolicitacao;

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
