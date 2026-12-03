package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.HistoricoStatus;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.ItemSolicitacao;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.PontoColeta;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Residuo;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Solicitacao;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class SolicitacoesView extends VBox {
    private record Detail(List<ItemSolicitacao> items, List<HistoricoStatus> history) {
    }

    private final Usuario user = AppContext.user();
    private final boolean staff = AppContext.isStaff();
    private final ObservableList<Solicitacao> rows = FXCollections.observableArrayList();
    private final FilteredList<Solicitacao> filtered = new FilteredList<>(rows, s -> true);
    private final TableView<Solicitacao> table = Tables.create("Nenhuma solicitação por aqui.");
    private final ComboBox<Ui.Option> statusFilter = new ComboBox<>();
    private final VBox detail = new VBox(14);
    private final Map<Long, String> pointNames = new HashMap<>();
    private final Map<Long, String> wasteNames = new HashMap<>();
    private List<PontoColeta> points = List.of();
    private List<Residuo> wastes = List.of();
    private Long selectedId;
    private boolean openFormOnLoad;

    public SolicitacoesView(boolean openForm) {
        this.openFormOnLoad = openForm && !staff;
        getStyleClass().add("page");
        setSpacing(20);
        setPadding(new Insets(32, 40, 36, 40));

        Button add = Ui.button("Nova solicitação", "btn-primary", () -> openForm());

        statusFilter.getItems().addAll(
                new Ui.Option("", "Todos os status"),
                new Ui.Option("PENDENTE", "Pendente"),
                new Ui.Option("AGENDADA", "Agendada"),
                new Ui.Option("CONCLUIDA", "Concluída"),
                new Ui.Option("CANCELADA", "Cancelada"));
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.valueProperty().addListener((obs, old, now) -> {
            String status = now == null ? "" : now.code();
            filtered.setPredicate(s -> status.isEmpty() || status.equals(s.status()));
        });

        table.setItems(filtered);
        table.getColumns().add(Tables.text("Nº", 60, s -> "#" + s.id()));
        table.getColumns().add(Tables.text("Tipo", 90, s -> Fmt.label(s.tipoSolicitacao())));
        table.getColumns().add(Tables.chip("Status", 120, Solicitacao::status));
        table.getColumns().add(Tables.text("Ponto de coleta", 170, s -> pointNames.getOrDefault(s.pontoColetaId(), "—")));
        table.getColumns().add(Tables.text("Agendada", 110, s -> Fmt.date(s.dataAgendada())));
        table.getColumns().add(Tables.text("Criada em", 140, s -> Fmt.dateTime(s.dataSolicitacao())));
        if (staff) {
            table.getColumns().add(Tables.text("Usuário", 80, s -> "#" + s.usuarioId()));
        }
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, now) -> showDetail(now));

        TextField numeroPedido = Ui.input("Número do pedido");
        Button buscar = Ui.button("Buscar", "btn-ghost", () -> buscarPorNumero(numeroPedido.getText()));
        numeroPedido.setOnAction(evento -> buscar.fire());
        VBox listCard = Ui.card(new HBox(12, statusFilter, numeroPedido, buscar), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox.setHgrow(listCard, Priority.ALWAYS);

        detail.getStyleClass().add("card");
        detail.setPrefWidth(320);
        detail.setMinWidth(320);
        detail.setMaxWidth(320);
        showDetail(null);

        HBox body = new HBox(16, listCard, detail);
        VBox.setVgrow(body, Priority.ALWAYS);

        getChildren().addAll(
                Ui.pageHeader("Solicitações", "OPERADOR".equals(user.tipoUsuario())
                        ? "Solicitações do seu ponto de coleta."
                        : staff
                        ? "Todas as solicitações de entrega e coleta."
                        : "Suas entregas e coletas, do pedido à conclusão.", staff ? null : add),
                body);
        reload();
    }

    private void buscarPorNumero(String texto) {
        Long numero;
        try {
            numero = Long.valueOf(texto.trim());
            if (numero <= 0) {
                fail("Informe um número de pedido válido.");
                return;
            }
        } catch (NumberFormatException erro) {
            fail("Informe um número de pedido válido.");
            return;
        }

        Tasks.run(() -> AppContext.api().buscarSolicitacao(numero, user), pedido -> {
            statusFilter.getSelectionModel().selectFirst();
            table.getSelectionModel().clearSelection();
            showDetail(pedido);
        }, this::fail);
    }

    private void reload() {
        Tasks.run(() -> AppContext.api().listarPontos(), list -> {
            points = list;
            pointNames.clear();
            list.forEach(p -> pointNames.put(p.id(), p.nome()));
            Tasks.run(() -> AppContext.api().listarResiduosDoUsuario(user.id()), owned -> {
                wastes = owned;
                wasteNames.clear();
                owned.forEach(r -> wasteNames.put(r.id(), r.nome()));
                Tasks.run(() -> staff
                                ? AppContext.api().listarSolicitacoes()
                                : AppContext.api().listarSolicitacoesDoUsuario(user.id()),
                        requests -> {
                            Long idEmExibicao = selectedId;
                            rows.setAll(requests);
                            table.refresh();
                            Solicitacao atual = requests.stream()
                                    .filter(pedido -> pedido.id().equals(idEmExibicao))
                                    .findFirst()
                                    .orElse(null);
                            showDetail(atual);
                            if (openFormOnLoad) {
                                openFormOnLoad = false;
                                openForm();
                            }
                        }, this::fail);
            }, this::fail);
        }, this::fail);
    }

    private void fail(String message) {
        Toast.show(message, true);
    }

    // ---- painel de detalhes ------------------------------------------------------------------

    private void showDetail(Solicitacao request) {
        if (request == null) {
            selectedId = null;
            detail.getChildren().setAll(
                    Ui.text("Detalhes", "h3"),
                    Ui.wrapped("Selecione uma solicitação para ver os resíduos e o histórico.", "muted"));
            return;
        }
        selectedId = request.id();
        Label chip = Ui.text(Fmt.label(request.status()), "chip", Fmt.chip(request.status()));
        VBox info = new VBox(4,
                Ui.text(Fmt.label(request.tipoSolicitacao()) + " em " + pointNames.getOrDefault(request.pontoColetaId(), "ponto não encontrado"), "muted"),
                Ui.text("Agendada para " + Fmt.date(request.dataAgendada()), "muted"));
        if (request.enderecoColeta() != null && !request.enderecoColeta().isBlank()) {
            info.getChildren().add(Ui.wrapped("Endereço: " + request.enderecoColeta(), "muted"));
        }
        if (request.observacao() != null && !request.observacao().isBlank()) {
            info.getChildren().add(Ui.wrapped("Observação: " + request.observacao(), "muted"));
        }
        detail.getChildren().setAll(
                Ui.text("Solicitação #" + request.id(), "h3"), chip, info,
                Ui.text("Carregando…", "muted"));
        HBox acoes = acoesDaSolicitacao(request);

        Long id = request.id();
        Tasks.run(() -> new Detail(AppContext.api().listarItens(id), AppContext.api().listarHistorico(id)),
                loaded -> {
                    if (!Objects.equals(selectedId, id)) {
                        return;
                    }
                    detail.getChildren().setAll(
                            Ui.text("Solicitação #" + id, "h3"), chip, info,
                            acoes,
                            Ui.text("Resíduos", "field-label"), itemsList(loaded.items()),
                            Ui.text("Histórico", "field-label"), historyList(loaded.history()));
                },
                message -> {
                    if (Objects.equals(selectedId, id)) {
                        detail.getChildren().setAll(Ui.text("Solicitação #" + id, "h3"), Ui.wrapped(message, "muted"));
                    }
                });
    }

    private VBox itemsList(List<ItemSolicitacao> items) {
        VBox box = new VBox(4);
        if (items.isEmpty()) {
            box.getChildren().add(Ui.text("Nenhum resíduo vinculado.", "muted"));
        }
        for (ItemSolicitacao item : items) {
            box.getChildren().add(Ui.wrapped("• " + wasteNames.getOrDefault(item.residuoId(), "Resíduo #" + item.residuoId()), "label"));
        }
        return box;
    }

    private VBox historyList(List<HistoricoStatus> history) {
        VBox box = new VBox(6);
        if (history.isEmpty()) {
            box.getChildren().add(Ui.text("Sem mudanças de status.", "muted"));
        }
        for (HistoricoStatus entry : history) {
            String from = entry.statusAnterior() == null ? "" : Fmt.label(entry.statusAnterior()) + " → ";
            box.getChildren().add(Ui.wrapped(from + Fmt.label(entry.statusNovo()) + " · " + Fmt.dateTime(entry.dataAlteracao()), "muted", "small"));
        }
        return box;
    }

    // ---- ações -------------------------------------------------------------------------------

    private HBox acoesDaSolicitacao(Solicitacao pedido) {
        HBox acoes = new HBox(8);
        boolean pendente = "PENDENTE".equals(pedido.status());
        boolean agendada = "AGENDADA".equals(pedido.status());
        if (staff && pendente) {
            acoes.getChildren().add(Ui.button("Agendar", "btn-primary", () -> agendar(pedido)));
        }
        if (staff && agendada) {
            acoes.getChildren().add(Ui.button("Concluir", "btn-primary", () -> concluir(pedido)));
        }
        if (pendente || agendada) {
            acoes.getChildren().add(Ui.button("Cancelar pedido", "btn-secondary", () -> cancelar(pedido)));
        }
        acoes.setVisible(!acoes.getChildren().isEmpty());
        acoes.setManaged(acoes.isVisible());
        return acoes;
    }

    private void agendar(Solicitacao pedido) {
        DatePicker data = new DatePicker(Fmt.parseDate(pedido.dataAgendada()).orElse(null));
        data.setEditable(false);
        Dialogs.form("Agendar solicitação #" + pedido.id(), "Agendar", Ui.field("Data agendada", data),
                () -> data.getValue() == null || data.getValue().isBefore(LocalDate.now())
                        ? "Escolha uma data a partir de hoje." : null,
                () -> Tasks.run(() -> AppContext.api().agendarSolicitacao(pedido.id(), data.getValue()),
                        atualizada -> mostrarMudanca("Solicitação agendada."), this::fail));
    }

    private void concluir(Solicitacao pedido) {
        if (Dialogs.confirm("Concluir solicitação?",
                "Os resíduos do pedido #" + pedido.id() + " serão marcados como descartados.", "Concluir", false)) {
            Tasks.run(() -> AppContext.api().concluirSolicitacao(pedido.id()),
                    atualizada -> mostrarMudanca("Solicitação concluída."), this::fail);
        }
    }

    private void cancelar(Solicitacao pedido) {
        if (Dialogs.confirm("Cancelar solicitação?",
                "Os resíduos do pedido #" + pedido.id() + " voltarão a ficar disponíveis.", "Cancelar pedido", true)) {
            Tasks.run(() -> AppContext.api().cancelarSolicitacao(pedido.id()),
                    atualizada -> mostrarMudanca("Solicitação cancelada."), this::fail);
        }
    }

    private void mostrarMudanca(String mensagem) {
        Toast.show(mensagem, false);
        reload();
    }

    private void openForm() {
        Ui.Option pickup = new Ui.Option("COLETA", "Coleta no meu endereço");
        Ui.Option dropoff = new Ui.Option("ENTREGA", "Entrega em um ponto de coleta");
        ComboBox<Ui.Option> type = new ComboBox<>(FXCollections.observableArrayList(pickup, dropoff));
        type.getSelectionModel().selectFirst();
        type.setMaxWidth(Double.MAX_VALUE);

        List<PontoColeta> activePoints = points.stream().filter(PontoColeta::ativo).toList();
        ComboBox<PontoColeta> point = new ComboBox<>(FXCollections.observableArrayList(activePoints));
        point.setPromptText("Escolha um ponto de coleta");
        point.setMaxWidth(Double.MAX_VALUE);
        point.setConverter(new StringConverter<PontoColeta>() {
            @Override
            public String toString(PontoColeta p) {
                return p == null ? "" : p.nome() + " · " + p.cidade();
            }

            @Override
            public PontoColeta fromString(String text) {
                return null;
            }
        });

        DatePicker date = new DatePicker();
        date.setPromptText("dd/mm/aaaa");
        date.setMaxWidth(Double.MAX_VALUE);
        date.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(LocalDate.now()));
            }
        });

        TextField address = Ui.input("Rua e bairro da coleta");
        VBox addressField = Ui.field("Endereço da coleta", address);
        BooleanBinding isPickup = Bindings.createBooleanBinding(
                () -> type.getValue() != null && "COLETA".equals(type.getValue().code()), type.valueProperty());
        addressField.visibleProperty().bind(isPickup);
        addressField.managedProperty().bind(isPickup);

        TextArea notes = new TextArea();
        notes.setPrefRowCount(2);
        notes.setWrapText(true);
        notes.setPromptText("Horário preferido, portaria, referência (opcional)");

        List<CheckBox> checks = new ArrayList<>();
        VBox wasteBox = new VBox(6);
        wastes.stream().filter(r -> "DISPONIVEL".equals(r.status())).forEach(r -> {
            CheckBox check = new CheckBox(r.nome() + " · " + r.quantidade() + " un · " + Fmt.weight(r.pesoKg()));
            check.setUserData(r.id());
            checks.add(check);
            wasteBox.getChildren().add(check);
        });
        if (checks.isEmpty()) {
            wasteBox.getChildren().add(Ui.wrapped("Você não tem resíduos disponíveis. Cadastre um resíduo antes de solicitar.", "muted"));
        }
        ScrollPane wasteScroll = new ScrollPane(wasteBox);
        wasteScroll.setFitToWidth(true);
        wasteScroll.setPrefHeight(130);
        wasteScroll.setMaxHeight(130);
        wasteScroll.setPadding(new Insets(10));

        VBox body = new VBox(14,
                Ui.field("Tipo", type),
                Ui.field("Ponto de coleta", point),
                Ui.field("Data", date),
                addressField,
                Ui.field("Resíduos", wasteScroll),
                Ui.field("Observação", notes));

        Dialogs.form("Nova solicitação", "Solicitar", body,
                () -> {
                    if (point.getValue() == null) {
                        return "Escolha um ponto de coleta.";
                    }
                    if (isPickup.get() && date.getValue() == null) {
                        return "Escolha a data da coleta.";
                    }
                    if (isPickup.get() && address.getText().isBlank()) {
                        return "Informe o endereço da coleta.";
                    }
                    if (checks.stream().noneMatch(CheckBox::isSelected)) {
                        return "Selecione ao menos um resíduo.";
                    }
                    return null;
                },
                () -> {
                    boolean pickupChosen = isPickup.get();
                    String typeCode = type.getValue().code();
                    Long pointId = point.getValue().id();
                    LocalDate when = date.getValue();
                    String where = pickupChosen ? address.getText().trim() : null;
                    String observation = notes.getText();
                    List<Long> ids = checks.stream().filter(CheckBox::isSelected)
                            .map(c -> (Long) c.getUserData()).toList();
                    Tasks.run(() -> AppContext.api().criarSolicitacao(user.id(), pointId, typeCode, when, where, observation, ids),
                            created -> {
                                Toast.show("Solicitação criada.", false);
                                reload();
                            }, this::fail);
                });
    }
}
