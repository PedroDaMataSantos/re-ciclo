package br.educacao.senai.fatesg.reciclo.application.dto.request;

public record PontoColetaRequest(
        String nome,
        String endereco,
        String cidade,
        String telefone,
        String horario,
        boolean ativo
) {
}
