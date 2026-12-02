package br.educacao.senai.fatesg.reciclo.application.dto.response;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoSolicitacao;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SolicitacaoResponse(
        Long id,
        Long usuarioId,
        Long pontoColetaId,
        TipoSolicitacao tipoSolicitacao,
        StatusSolicitacao status,
        LocalDateTime dataSolicitacao,
        LocalDate dataAgendada,
        String enderecoColeta,
        String observacao
) {
}
