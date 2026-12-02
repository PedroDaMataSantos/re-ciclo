package br.educacao.senai.fatesg.reciclo.dto;

import br.educacao.senai.fatesg.reciclo.enums.StatusResiduo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResiduoResponse(
        Long id,
        Long categoriaId,
        String nome,
        String descricao,
        Integer quantidade,
        BigDecimal pesoKg,
        StatusResiduo status,
        LocalDateTime dataCadastro
) {
}
