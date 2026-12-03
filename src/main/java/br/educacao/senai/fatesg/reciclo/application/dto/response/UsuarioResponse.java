package br.educacao.senai.fatesg.reciclo.application.dto.response;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String telefone,
        TipoUsuario tipoUsuario,
        LocalDateTime dataCadastro,
        Long pontoColetaId
) {
}
