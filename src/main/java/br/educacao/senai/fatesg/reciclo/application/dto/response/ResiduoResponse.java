package br.educacao.senai.fatesg.reciclo.application.dto.response;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusResiduo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResiduoResponse(
        Long id,
        Long categoriaId,
        String nome,
        String descricao,
        Long quantidade,
        BigDecimal pesoKg,
        StatusResiduo status,
        LocalDateTime dataCadastro
) {
}
