package br.educacao.senai.fatesg.reciclo.application.dto.response;

public record ItemSolicitacaoResponse(
        Long id,
        Long solicitacaoId,
        Long residuoId
) {
}
