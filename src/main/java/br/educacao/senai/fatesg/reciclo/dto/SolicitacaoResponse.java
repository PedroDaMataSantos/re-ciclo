package br.educacao.senai.fatesg.reciclo.dto;

import br.educacao.senai.fatesg.reciclo.enums.StatusSolicitacao;
import br.educacao.senai.fatesg.reciclo.enums.TipoSolicitacao;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SolicitacaoResponse(
        Integer id,
        Integer usuarioId,
        Long pontoColetaId,
        TipoSolicitacao tipoSolicitacao,
        StatusSolicitacao status,
        LocalDateTime dataSolicitacao,
        LocalDate dataAgendada,
        String enderecoColeta,
        String observacao
) {
}
