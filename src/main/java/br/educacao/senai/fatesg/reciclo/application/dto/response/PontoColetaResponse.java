package br.educacao.senai.fatesg.reciclo.application.dto.response;

public record PontoColetaResponse(
        Long id,
        String nome,
        String endereco,
        String cidade,
        String telefone,
        String horario,
        boolean ativo
) {
}
