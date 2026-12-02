package br.educacao.senai.fatesg.reciclo.dto;

public record ItemSolicitacaoResponse(
        Long id,
        Integer solicitacaoId,
        Long residuoId
) {
}
