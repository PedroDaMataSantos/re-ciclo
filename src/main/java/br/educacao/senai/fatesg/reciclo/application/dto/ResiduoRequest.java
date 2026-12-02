package br.educacao.senai.fatesg.reciclo.application.dto;

import java.math.BigDecimal;

public record ResiduoRequest(
        Long categoriaId,
        String nome,
        String descricao,
        Integer quantidade,
        BigDecimal pesoKg
) {
}
