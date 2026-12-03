package br.educacao.senai.fatesg.reciclo.frontend.api;

import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Categoria;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.HistoricoStatus;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.ItemSolicitacao;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.PontoColeta;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Residuo;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Solicitacao;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Cliente das rotas {@code /reciclo/**} do backend, exatamente como os controllers as expõem. */
public final class HttpRecicloApi implements RecicloApi {
    private static final String ROOT = "/reciclo";

    private static final TypeReference<Usuario> T_USUARIO = new TypeReference<Usuario>() {
    };
    private static final TypeReference<Categoria> T_CATEGORIA = new TypeReference<Categoria>() {
    };
    private static final TypeReference<PontoColeta> T_PONTO = new TypeReference<PontoColeta>() {
    };
    private static final TypeReference<Residuo> T_RESIDUO = new TypeReference<Residuo>() {
    };
    private static final TypeReference<Solicitacao> T_SOLICITACAO = new TypeReference<Solicitacao>() {
    };
    private static final TypeReference<List<Categoria>> T_CATEGORIAS = new TypeReference<List<Categoria>>() {
    };
    private static final TypeReference<List<PontoColeta>> T_PONTOS = new TypeReference<List<PontoColeta>>() {
    };
    private static final TypeReference<List<Residuo>> T_RESIDUOS = new TypeReference<List<Residuo>>() {
    };
    private static final TypeReference<List<Solicitacao>> T_SOLICITACOES = new TypeReference<List<Solicitacao>>() {
    };
    private static final TypeReference<List<ItemSolicitacao>> T_ITENS = new TypeReference<List<ItemSolicitacao>>() {
    };
    private static final TypeReference<List<HistoricoStatus>> T_HISTORICO = new TypeReference<List<HistoricoStatus>>() {
    };

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();
    private final String baseUrl;
    private volatile String autorizacao;

    public HttpRecicloApi(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    // ---- usuários ----------------------------------------------------------------------------

    @Override
    public Usuario criarUsuario(String nome, String email, String senha, String telefone) {
        return call("POST", "/usuario", body("nome", nome, "email", email, "senha", senha, "telefone", telefone), T_USUARIO);
    }

    @Override
    public Usuario login(String email, String senha) {
        limparCredenciais();
        Usuario usuario = call("POST", "/usuario/login", body("email", email, "senha", senha), T_USUARIO);
        autorizacao = codificarCredenciais(usuario.email(), senha);
        return usuario;
    }

    @Override
    public void limparCredenciais() {
        autorizacao = null;
    }

    @Override
    public Usuario atualizarUsuario(Long id, String nome, String email, String telefone) {
        String credencialAnterior = autorizacao;
        Usuario usuario = call("PUT", "/usuario/" + id, body("nome", nome, "email", email, "telefone", telefone), T_USUARIO);
        if (credencialAnterior != null && credencialAnterior.equals(autorizacao)) {
            String dados = new String(Base64.getDecoder().decode(credencialAnterior.substring(6)), StandardCharsets.UTF_8);
            autorizacao = codificarCredenciais(usuario.email(), dados.substring(dados.indexOf(':') + 1));
        }
        return usuario;
    }

    // ---- categorias --------------------------------------------------------------------------

    @Override
    public List<Categoria> listarCategorias() {
        return call("GET", "/categoria", null, T_CATEGORIAS);
    }

    @Override
    public Categoria salvarCategoria(Long id, String nome, String descricao) {
        Map<String, Object> b = body("nome", nome, "descricao", descricao);
        return id == null
                ? call("POST", "/categoria", b, T_CATEGORIA)
                : call("PUT", "/categoria/" + id, b, T_CATEGORIA);
    }

    @Override
    public void excluirCategoria(Long id) {
        call("DELETE", "/categoria/" + id, null, null);
    }

    // ---- pontos de coleta --------------------------------------------------------------------

    @Override
    public List<PontoColeta> listarPontos() {
        return call("GET", "/ponto-coleta", null, T_PONTOS);
    }

    @Override
    public PontoColeta salvarPonto(Long id, String nome, String endereco, String cidade, String telefone,
                                   String horario, boolean ativo) {
        Map<String, Object> b = body("nome", nome, "endereco", endereco, "cidade", cidade,
                "telefone", telefone, "horario", horario, "ativo", ativo);
        return id == null
                ? call("POST", "/ponto-coleta", b, T_PONTO)
                : call("PUT", "/ponto-coleta/" + id, b, T_PONTO);
    }

    @Override
    public void excluirPonto(Long id) {
        call("DELETE", "/ponto-coleta/" + id, null, null);
    }

    // ---- resíduos ----------------------------------------------------------------------------

    @Override
    public List<Residuo> listarResiduosDoUsuario(Long usuarioId) {
        return call("GET", "/residuo/usuario", null, T_RESIDUOS);
    }

    @Override
    public Residuo salvarResiduo(Long usuarioId, Long id, Long categoriaId, String nome, String descricao,
                                 Long quantidade, BigDecimal pesoKg) {
        Map<String, Object> b = body("categoriaId", categoriaId, "nome", nome, "descricao", descricao,
                "quantidade", quantidade, "pesoKg", pesoKg);
        return id == null
                ? call("POST", "/residuo", b, T_RESIDUO)
                : call("PUT", "/residuo/" + id, b, T_RESIDUO);
    }

    @Override
    public void excluirResiduo(Long id) {
        call("DELETE", "/residuo/" + id, null, null);
    }

    // ---- solicitações ------------------------------------------------------------------------

    @Override
    public List<Solicitacao> listarSolicitacoes() {
        return call("GET", "/solicitacao", null, T_SOLICITACOES);
    }

    @Override
    public List<Solicitacao> listarSolicitacoesDoUsuario(Long usuarioId) {
        return call("GET", "/solicitacao/usuario", null, T_SOLICITACOES);
    }

    @Override
    public Solicitacao buscarSolicitacao(Long id, Usuario usuario) {
        return call("GET", "/solicitacao/" + id, null, T_SOLICITACAO);
    }

    @Override
    public Solicitacao criarSolicitacao(Long usuarioId, Long pontoColetaId, String tipoSolicitacao,
                                        LocalDate dataAgendada, String enderecoColeta, String observacao,
                                        List<Long> residuoIds) {
        Map<String, Object> b = body("pontoColetaId", pontoColetaId, "tipoSolicitacao", tipoSolicitacao,
                "dataAgendada", dataAgendada == null ? null : dataAgendada.toString(),
                "enderecoColeta", enderecoColeta, "observacao", observacao, "residuoIds", residuoIds);
        return call("POST", "/solicitacao", b, T_SOLICITACAO);
    }

    @Override
    public Solicitacao agendarSolicitacao(Long id, LocalDate dataAgendada) {
        return call("POST", "/solicitacao/" + id + "/agendar?dataAgendada=" + dataAgendada, null, T_SOLICITACAO);
    }

    @Override
    public Solicitacao concluirSolicitacao(Long id) {
        return call("POST", "/solicitacao/" + id + "/concluir", null, T_SOLICITACAO);
    }

    @Override
    public Solicitacao cancelarSolicitacao(Long id) {
        return call("POST", "/solicitacao/" + id + "/cancelar", null, T_SOLICITACAO);
    }

    @Override
    public List<ItemSolicitacao> listarItens(Long solicitacaoId) {
        return call("GET", "/item-solicitacao/solicitacao?solicitacaoId=" + solicitacaoId, null, T_ITENS);
    }

    @Override
    public List<HistoricoStatus> listarHistorico(Long solicitacaoId) {
        return call("GET", "/historico-status/solicitacao?solicitacaoId=" + solicitacaoId, null, T_HISTORICO);
    }

    // ---- infraestrutura ----------------------------------------------------------------------

    private String codificarCredenciais(String email, String senha) {
        return "Basic " + Base64.getEncoder().encodeToString((email + ":" + senha).getBytes(StandardCharsets.UTF_8));
    }

    private <T> T call(String method, String path, Object payload, TypeReference<T> type) {
        try {
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + ROOT + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json");
            String credencial = autorizacao;
            if (credencial != null) {
                request.header("Authorization", credencial);
            }
            if (payload != null) {
                request.header("Content-Type", "application/json");
                request.method(method, HttpRequest.BodyPublishers.ofString(json.writeValueAsString(payload)));
            } else {
                request.method(method, HttpRequest.BodyPublishers.noBody());
            }
            HttpResponse<String> response = http.send(request.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int status = response.statusCode();
            if (status >= 400) {
                throw new ApiException(status, messageFor(status, response.body()));
            }
            String text = response.body();
            if (type == null || text == null || text.isBlank()) {
                return null;
            }
            return json.readValue(text, type);
        } catch (IOException e) {
            throw new ApiException(0, "Não foi possível falar com o servidor em " + baseUrl + ".");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "A requisição foi interrompida.");
        }
    }

    private String messageFor(int status, String bodyText) {
        try {
            if (bodyText != null && !bodyText.isBlank()) {
                JsonNode node = json.readTree(bodyText);
                for (String key : new String[]{"message", "mensagem", "erro", "detail"}) {
                    JsonNode value = node.get(key);
                    if (value != null && value.isString() && !value.asString().isBlank()) {
                        return value.asString();
                    }
                }
            }
        } catch (JacksonException ignored) {
            // corpo que não é JSON: cai na mensagem padrão do status
        }
        return switch (status) {
            case 400 -> "Os dados enviados não foram aceitos.";
            case 401, 403 -> "Você não tem permissão para esta ação.";
            case 404 -> "Registro não encontrado.";
            case 409 -> "A operação conflita com dados já existentes.";
            default -> "O servidor respondeu com erro (" + status + ").";
        };
    }

    private static Map<String, Object> body(Object... keysAndValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put((String) keysAndValues[i], keysAndValues[i + 1]);
        }
        return map;
    }

}
