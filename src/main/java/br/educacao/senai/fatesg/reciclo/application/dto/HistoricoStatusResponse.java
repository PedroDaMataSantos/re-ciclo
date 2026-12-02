package br.educacao.senai.fatesg.reciclo.application.dto;

import java.time.LocalDateTime;

public record HistoricoStatusResponse(
        Long id,
        Long solicitacaoId,
        String statusAnterior,
        String statusNovo,
        LocalDateTime dataAlteracao
) {
}
