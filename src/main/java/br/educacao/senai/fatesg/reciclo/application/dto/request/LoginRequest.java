package br.educacao.senai.fatesg.reciclo.application.dto.request;

public record LoginRequest(
        String email,
        String senha
) {
}
