package br.educacao.senai.fatesg.reciclo.frontend.api;

import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Categoria;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.HistoricoStatus;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.ItemSolicitacao;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.PontoColeta;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Residuo;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Solicitacao;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Tudo o que o desktop precisa do servidor. Métodos bloqueiam: chame sempre via {@code Tasks}. */
public interface RecicloApi {

    Usuario criarUsuario(String nome, String email, String senha, String telefone);

    Usuario login(String email, String senha);

    void limparCredenciais();

    Usuario atualizarUsuario(Long id, String nome, String email, String telefone);

    List<Categoria> listarCategorias();

    /** {@code id == null} cria; caso contrário atualiza. */
    Categoria salvarCategoria(Long id, String nome, String descricao);

    void excluirCategoria(Long id);

    List<PontoColeta> listarPontos();

    /** {@code id == null} cria; caso contrário atualiza. */
    PontoColeta salvarPonto(Long id, String nome, String endereco, String cidade, String telefone,
                            String horario, boolean ativo);

    void excluirPonto(Long id);

    List<Residuo> listarResiduosDoUsuario(Long usuarioId);

    /** {@code id == null} cria; caso contrário atualiza. */
    Residuo salvarResiduo(Long usuarioId, Long id, Long categoriaId, String nome, String descricao,
                          Long quantidade, BigDecimal pesoKg);

    void excluirResiduo(Long id);

    List<Solicitacao> listarSolicitacoes();

    List<Solicitacao> listarSolicitacoesDoUsuario(Long usuarioId);

    Solicitacao buscarSolicitacao(Long id, Usuario usuario);

    Solicitacao criarSolicitacao(Long usuarioId, Long pontoColetaId, String tipoSolicitacao, LocalDate dataAgendada,
                                 String enderecoColeta, String observacao, List<Long> residuoIds);

    Solicitacao agendarSolicitacao(Long id, LocalDate dataAgendada);

    Solicitacao concluirSolicitacao(Long id);

    Solicitacao cancelarSolicitacao(Long id);

    List<ItemSolicitacao> listarItens(Long solicitacaoId);

    List<HistoricoStatus> listarHistorico(Long solicitacaoId);
}
