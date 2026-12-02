package br.educacao.senai.fatesg.reciclo.dto;

public record UsuarioRequest(
        String nome,
        String email,
        String senha,
        String telefone
) {
}
