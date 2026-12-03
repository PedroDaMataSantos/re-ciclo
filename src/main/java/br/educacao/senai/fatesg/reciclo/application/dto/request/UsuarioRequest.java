package br.educacao.senai.fatesg.reciclo.application.dto.request;

public record UsuarioRequest(
        String nome,
        String email,
        String senha,
        String telefone,
        Long pontoColetaId
) {
}
