package br.educacao.senai.fatesg.reciclo.frontend.model;

import java.math.BigDecimal;

/**
 * Espelho dos DTOs de resposta do backend. Datas chegam como texto ISO e enums como texto,
 * assim o desktop não depende de classes do backend.
 */
public final class Models {
    private Models() {
    }

    public record Usuario(Long id, String nome, String email, String telefone, String tipoUsuario, String dataCadastro) {
        public boolean staff() {
            return "OPERADOR".equals(tipoUsuario) || "ADMIN".equals(tipoUsuario);
        }
    }

    public record Categoria(Long id, String nome, String descricao) {
    }

    public record PontoColeta(Long id, String nome, String endereco, String cidade, String telefone,
                              String horario, boolean ativo) {
    }

    public record Residuo(Long id, Long categoriaId, String nome, String descricao, Long quantidade,
                          BigDecimal pesoKg, String status, String dataCadastro) {
    }

    public record Solicitacao(Long id, Long usuarioId, Long pontoColetaId, String tipoSolicitacao, String status,
                              String dataSolicitacao, String dataAgendada, String enderecoColeta, String observacao) {
    }

    public record ItemSolicitacao(Long id, Long solicitacaoId, Long residuoId) {
    }

    public record HistoricoStatus(Long id, Long solicitacaoId, String statusAnterior, String statusNovo,
                                  String dataAlteracao) {
    }
}
