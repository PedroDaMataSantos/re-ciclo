package br.educacao.senai.fatesg.reciclo.dto;

import br.educacao.senai.fatesg.reciclo.enums.TipoUsuario;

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
