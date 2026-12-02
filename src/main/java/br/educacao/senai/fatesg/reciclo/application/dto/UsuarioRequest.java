package br.educacao.senai.fatesg.reciclo.application.dto;

public record UsuarioRequest(
        String nome,
        String email,
        String senha,
        String telefone
) {
}
