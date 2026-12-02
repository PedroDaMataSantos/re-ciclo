package br.educacao.senai.fatesg.reciclo.application.dto.response;

import java.time.LocalDateTime;

public record HistoricoStatusResponse(
        Long id,
        Long solicitacaoId,
        String statusAnterior,
        String statusNovo,
        LocalDateTime dataAlteracao
) {
}
