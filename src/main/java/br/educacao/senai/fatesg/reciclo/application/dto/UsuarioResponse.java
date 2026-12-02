package br.educacao.senai.fatesg.reciclo.application.dto;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Integer id,
        String nome,
        String email,
        String telefone,
        TipoUsuario tipoUsuario,
        LocalDateTime dataCadastro
) {
}
