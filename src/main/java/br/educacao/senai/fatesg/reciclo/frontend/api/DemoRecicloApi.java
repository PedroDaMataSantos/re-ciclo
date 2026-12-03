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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Servidor de mentira, só em memória, para ver e testar a interface enquanto o backend não tem
 * banco nem classe principal. Ative com {@code --demo} ou {@code RECICLO_DEMO=true}.
 */
public final class DemoRecicloApi implements RecicloApi {
    private final AtomicLong seq = new AtomicLong(0);
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Categoria> categorias = new ArrayList<>();
    private final List<PontoColeta> pontos = new ArrayList<>();
    private final List<Residuo> residuos = new ArrayList<>();
    private final Map<Long, Long> donoDoResiduo = new HashMap<>();
    private final List<Solicitacao> solicitacoes = new ArrayList<>();
    private final List<ItemSolicitacao> itens = new ArrayList<>();
    private final List<HistoricoStatus> historico = new ArrayList<>();

    public DemoRecicloApi() {
        String agora = LocalDateTime.now().toString();
        Usuario ana = new Usuario(next(), "Ana Souza", "ana@reciclo.example", "62999990001", "CIDADAO", agora);
        usuarios.add(ana);
        usuarios.add(new Usuario(next(), "Carlos Lima", "operador@reciclo.example", null, "OPERADOR", agora));
        usuarios.add(new Usuario(next(), "Admin Re-Ciclo", "admin@reciclo.example", null, "ADMIN", agora));

        categorias.add(new Categoria(next(), "Informática", "Computadores, notebooks, teclados, mouses e impressoras."));
        categorias.add(new Categoria(next(), "Celulares", "Aparelhos, carregadores e acessórios."));
        categorias.add(new Categoria(next(), "Áudio e vídeo", "Televisores, caixas de som, fones e câmeras."));
        categorias.add(new Categoria(next(), "Eletrodomésticos", "Micro-ondas, ventiladores, liquidificadores e similares."));
        categorias.add(new Categoria(next(), "Pilhas e baterias", "Pilhas comuns, recarregáveis e baterias de aparelhos."));
        categorias.add(new Categoria(next(), "Lâmpadas", "Fluorescentes, de LED e de vapor."));

        pontos.add(new PontoColeta(next(), "Ecoponto Central", "Setor Central", "Goiânia", null, "Seg a sex, 8h às 17h", true));
        pontos.add(new PontoColeta(next(), "Ecoponto Campinas", "Campinas", "Goiânia", null, "Seg a sáb, 9h às 16h", true));
        pontos.add(new PontoColeta(next(), "Ponto Norte", "Setor Norte", "Goiânia", null, "Em reforma", false));

        Residuo notebook = new Residuo(next(), categorias.get(0).id(), "Notebook antigo", "Não liga mais.", 1L,
                new BigDecimal("2.40"), "EM_SOLICITACAO", agora);
        Residuo pilhas = new Residuo(next(), categorias.get(4).id(), "Pilhas AA usadas", null, 12L,
                new BigDecimal("0.30"), "DISPONIVEL", agora);
        Residuo celular = new Residuo(next(), categorias.get(1).id(), "Celular com tela quebrada", null, 1L,
                new BigDecimal("0.18"), "DISPONIVEL", agora);
        for (Residuo r : List.of(notebook, pilhas, celular)) {
            residuos.add(r);
            donoDoResiduo.put(r.id(), ana.id());
        }

        Solicitacao pedido = new Solicitacao(next(), ana.id(), pontos.get(0).id(), "ENTREGA", "PENDENTE", agora,
                LocalDate.now().plusDays(3).toString(), null, "Levo na quinta-feira.");
        solicitacoes.add(pedido);
        itens.add(new ItemSolicitacao(next(), pedido.id(), notebook.id()));
        historico.add(new HistoricoStatus(next(), pedido.id(), null, "PENDENTE", agora));
    }

    private long next() {
        return seq.incrementAndGet();
    }

    private static void pause() {
        try {
            Thread.sleep(140);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static ApiException notFound(String message) {
        return new ApiException(404, message);
    }

    // ---- usuários ----------------------------------------------------------------------------

    @Override
    public synchronized Usuario criarUsuario(String nome, String email, String senha, String telefone) {
        pause();
        if (senha == null || senha.length() < 8) {
            throw new ApiException(409, "A senha deve ter pelo menos 8 caracteres.");
        }
        if (usuarios.stream().anyMatch(u -> u.email().equalsIgnoreCase(email))) {
            throw new ApiException(409, "Já existe uma conta com este e-mail.");
        }
        Usuario usuario = new Usuario(next(), nome, email, blankToNull(telefone), "CIDADAO", LocalDateTime.now().toString());
        usuarios.add(usuario);
        return usuario;
    }

    @Override
    public synchronized Usuario login(String email, String senha) {
        pause();
        return usuarios.stream().filter(u -> u.email().equalsIgnoreCase(email)).findFirst()
                .orElseThrow(() -> new ApiException(401, "E-mail ou senha incorretos."));
    }

    @Override
    public synchronized Usuario atualizarUsuario(Long id, String nome, String email, String telefone) {
        pause();
        for (int i = 0; i < usuarios.size(); i++) {
            Usuario atual = usuarios.get(i);
            if (atual.id().equals(id)) {
                Usuario novo = new Usuario(id, nome, email, blankToNull(telefone), atual.tipoUsuario(), atual.dataCadastro());
                usuarios.set(i, novo);
                return novo;
            }
        }
        throw notFound("Usuario não encontrado");
    }

    // ---- categorias --------------------------------------------------------------------------

    @Override
    public synchronized List<Categoria> listarCategorias() {
        pause();
        return categorias.stream().sorted((a, b) -> a.nome().compareToIgnoreCase(b.nome())).toList();
    }

    @Override
    public synchronized Categoria salvarCategoria(Long id, String nome, String descricao) {
        pause();
        if (id == null) {
            if (categorias.stream().anyMatch(c -> c.nome().equalsIgnoreCase(nome))) {
                throw new ApiException(409, "Categoria já cadastrada");
            }
            Categoria nova = new Categoria(next(), nome, blankToNull(descricao));
            categorias.add(nova);
            return nova;
        }
        for (int i = 0; i < categorias.size(); i++) {
            if (categorias.get(i).id().equals(id)) {
                Categoria nova = new Categoria(id, nome, blankToNull(descricao));
                categorias.set(i, nova);
                return nova;
            }
        }
        throw notFound("Categoria não encontrada");
    }

    @Override
    public synchronized void excluirCategoria(Long id) {
        pause();
        if (!categorias.removeIf(c -> c.id().equals(id))) {
            throw notFound("Categoria não encontrada");
        }
    }

    // ---- pontos de coleta --------------------------------------------------------------------

    @Override
    public synchronized List<PontoColeta> listarPontos() {
        pause();
        return pontos.stream().sorted((a, b) -> a.nome().compareToIgnoreCase(b.nome())).toList();
    }

    @Override
    public synchronized PontoColeta salvarPonto(Long id, String nome, String endereco, String cidade,
                                                String telefone, String horario, boolean ativo) {
        pause();
        if (id == null) {
            PontoColeta novo = new PontoColeta(next(), nome, endereco, cidade, blankToNull(telefone), blankToNull(horario), true);
            pontos.add(novo);
            return novo;
        }
        for (int i = 0; i < pontos.size(); i++) {
            if (pontos.get(i).id().equals(id)) {
                PontoColeta novo = new PontoColeta(id, nome, endereco, cidade, blankToNull(telefone), blankToNull(horario), ativo);
                pontos.set(i, novo);
                return novo;
            }
        }
        throw notFound("Ponto de coleta não encontrado");
    }

    @Override
    public synchronized void excluirPonto(Long id) {
        pause();
        if (!pontos.removeIf(p -> p.id().equals(id))) {
            throw notFound("Ponto de coleta não encontrado");
        }
    }

    // ---- resíduos ----------------------------------------------------------------------------

    @Override
    public synchronized List<Residuo> listarResiduosDoUsuario(Long usuarioId) {
        pause();
        return residuos.stream()
                .filter(r -> usuarioId.equals(donoDoResiduo.get(r.id())))
                .sorted((a, b) -> b.dataCadastro().compareTo(a.dataCadastro()))
                .toList();
    }

    @Override
    public synchronized Residuo salvarResiduo(Long usuarioId, Long id, Long categoriaId, String nome,
                                              String descricao, Long quantidade, BigDecimal pesoKg) {
        pause();
        if (id == null) {
            Residuo novo = new Residuo(next(), categoriaId, nome, blankToNull(descricao), quantidade, pesoKg,
                    "DISPONIVEL", LocalDateTime.now().toString());
            residuos.add(novo);
            donoDoResiduo.put(novo.id(), usuarioId);
            return novo;
        }
        for (int i = 0; i < residuos.size(); i++) {
            Residuo atual = residuos.get(i);
            if (atual.id().equals(id)) {
                Residuo novo = new Residuo(id, categoriaId, nome, blankToNull(descricao), quantidade, pesoKg,
                        atual.status(), atual.dataCadastro());
                residuos.set(i, novo);
                return novo;
            }
        }
        throw notFound("Resíduo não encontrado");
    }

    @Override
    public synchronized void excluirResiduo(Long id) {
        pause();
        if (!residuos.removeIf(r -> r.id().equals(id))) {
            throw notFound("Resíduo não encontrado");
        }
        donoDoResiduo.remove(id);
    }

    // ---- solicitações ------------------------------------------------------------------------

    @Override
    public synchronized List<Solicitacao> listarSolicitacoes() {
        pause();
        return solicitacoes.stream().sorted((a, b) -> b.dataSolicitacao().compareTo(a.dataSolicitacao())).toList();
    }

    @Override
    public synchronized List<Solicitacao> listarSolicitacoesDoUsuario(Long usuarioId) {
        pause();
        return solicitacoes.stream()
                .filter(s -> s.usuarioId().equals(usuarioId))
                .sorted((a, b) -> b.dataSolicitacao().compareTo(a.dataSolicitacao()))
                .toList();
    }

    @Override
    public synchronized Solicitacao buscarSolicitacao(Long id, Usuario usuario) {
        pause();
        return solicitacoes.stream()
                .filter(s -> s.id().equals(id))
                .filter(s -> "ADMIN".equals(usuario.tipoUsuario()) || s.usuarioId().equals(usuario.id()))
                .findFirst()
                .orElseThrow(() -> notFound("Solicitação não encontrada"));
    }

    @Override
    public synchronized Solicitacao criarSolicitacao(Long usuarioId, Long pontoColetaId, String tipoSolicitacao,
                                                     LocalDate dataAgendada, String enderecoColeta,
                                                     String observacao, List<Long> residuoIds) {
        pause();
        String agora = LocalDateTime.now().toString();
        Solicitacao nova = new Solicitacao(next(), usuarioId, pontoColetaId, tipoSolicitacao, "PENDENTE", agora,
                dataAgendada == null ? null : dataAgendada.toString(), blankToNull(enderecoColeta), blankToNull(observacao));
        solicitacoes.add(nova);
        historico.add(new HistoricoStatus(next(), nova.id(), null, "PENDENTE", agora));
        if (residuoIds != null) {
            for (Long residuoId : residuoIds) {
                itens.add(new ItemSolicitacao(next(), nova.id(), residuoId));
                for (int i = 0; i < residuos.size(); i++) {
                    Residuo r = residuos.get(i);
                    if (r.id().equals(residuoId)) {
                        residuos.set(i, new Residuo(r.id(), r.categoriaId(), r.nome(), r.descricao(), r.quantidade(),
                                r.pesoKg(), "EM_SOLICITACAO", r.dataCadastro()));
                    }
                }
            }
        }
        return nova;
    }

    @Override
    public synchronized void excluirSolicitacao(Long id) {
        pause();
        if (!solicitacoes.removeIf(s -> s.id().equals(id))) {
            throw notFound("Solicitação não encontrada");
        }
        itens.removeIf(i -> i.solicitacaoId().equals(id));
        historico.removeIf(h -> h.solicitacaoId().equals(id));
    }

    @Override
    public synchronized List<ItemSolicitacao> listarItens(Long solicitacaoId) {
        pause();
        return itens.stream().filter(i -> i.solicitacaoId().equals(solicitacaoId)).toList();
    }

    @Override
    public synchronized List<HistoricoStatus> listarHistorico(Long solicitacaoId) {
        pause();
        return historico.stream().filter(h -> h.solicitacaoId().equals(solicitacaoId)).toList();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
