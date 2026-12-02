package br.educacao.senai.fatesg.reciclo.application.dto;

public record ItemSolicitacaoResponse(
        Long id,
        Integer solicitacaoId,
        Long residuoId
) {
}
