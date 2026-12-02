package br.educacao.senai.fatesg.reciclo.dto;

import java.time.LocalDateTime;

public record HistoricoStatusResponse(
        Integer id,
        Integer solicitacaoId,
        String statusAnterior,
        String statusNovo,
        LocalDateTime dataAlteracao
) {
}
