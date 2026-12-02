package br.educacao.senai.fatesg.reciclo.application.dto.request;

import java.math.BigDecimal;

public record ResiduoRequest(
        Long categoriaId,
        String nome,
        String descricao,
        Long quantidade,
        BigDecimal pesoKg
) {
}
