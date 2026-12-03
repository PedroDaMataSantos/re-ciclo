package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.PontoColeta;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class PontosView extends VBox {
    private final boolean administrador = "ADMIN".equals(AppContext.user().tipoUsuario());
    private final ObservableList<PontoColeta> rows = FXCollections.observableArrayList();
    private final FilteredList<PontoColeta> filtered = new FilteredList<>(rows, p -> true);
    private final TableView<PontoColeta> table = Tables.create("Nenhum ponto de coleta encontrado.");
    private final TextField search = Ui.input("Buscar por nome ou cidade");
    private final ComboBox<Ui.Option> statusFilter = new ComboBox<>();

    public PontosView() {
        getStyleClass().add("page");
        setSpacing(20);
        setPadding(new Insets(32, 40, 36, 40));

        Node action = null;
        if (administrador) {
            action = Ui.button("Cadastrar ponto", "btn-primary", () -> openForm(null));
        }

        search.setPrefWidth(300);
        statusFilter.getItems().addAll(
                new Ui.Option("", "Todos"),
                new Ui.Option("ATIVO", "Ativos"),
                new Ui.Option("INATIVO", "Inativos"));
        statusFilter.getSelectionModel().selectFirst();
        search.textProperty().addListener((obs, old, now) -> applyFilter());
        statusFilter.valueProperty().addListener((obs, old, now) -> applyFilter());
        HBox toolbar = new HBox(12, search);
        if (administrador) {
            toolbar.getChildren().add(statusFilter);
        }

        table.setItems(filtered);
        table.getColumns().add(Tables.text("Nome", 190, PontoColeta::nome));
        table.getColumns().add(Tables.text("Cidade", 110, PontoColeta::cidade));
        table.getColumns().add(Tables.text("Endereço", 190, PontoColeta::endereco));
        table.getColumns().add(Tables.text("Horário", 170, p -> Fmt.dash(p.horario())));
        table.getColumns().add(Tables.text("Telefone", 120, p -> Fmt.dash(p.telefone())));
        table.getColumns().add(Tables.chip("Status", 100, p -> p.ativo() ? "ATIVO" : "INATIVO"));
        if (administrador) {
            table.getColumns().add(Tables.actions(170, this::openForm, this::delete));
        }

        VBox card = Ui.card(toolbar, table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(
                Ui.pageHeader("Pontos de coleta", administrador
                        ? "Gerencie onde os resíduos são entregues."
                        : "Onde você pode entregar seus resíduos.", action),
                card);
        reload();
    }

    private void applyFilter() {
        String term = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        Ui.Option option = statusFilter.getValue();
        String status = option == null ? "" : option.code();
        filtered.setPredicate(p -> {
            boolean matchesText = term.isEmpty()
                    || p.nome().toLowerCase().contains(term)
                    || (p.cidade() != null && p.cidade().toLowerCase().contains(term));
            boolean matchesStatus = status.isEmpty()
                    || ("ATIVO".equals(status) && p.ativo())
                    || ("INATIVO".equals(status) && !p.ativo());
            return matchesText && matchesStatus;
        });
    }

    private void reload() {
        Tasks.run(() -> AppContext.api().listarPontos(),
                list -> rows.setAll(administrador ? list : list.stream().filter(PontoColeta::ativo).toList()),
                message -> Toast.show(message, true));
    }

    private void openForm(PontoColeta existing) {
        TextField name = Ui.input("Ex.: Ecoponto Central");
        TextField address = Ui.input("Rua ou bairro");
        TextField city = Ui.input("Cidade");
        TextField phone = Ui.input("Opcional");
        TextField hours = Ui.input("Ex.: Seg a sex, 8h às 17h");
        CheckBox active = new CheckBox("Ponto ativo, recebendo resíduos");
        active.setSelected(true);

        if (existing != null) {
            name.setText(existing.nome());
            address.setText(existing.endereco());
            city.setText(existing.cidade());
            phone.setText(existing.telefone() == null ? "" : existing.telefone());
            hours.setText(existing.horario() == null ? "" : existing.horario());
            active.setSelected(existing.ativo());
        }

        VBox body = new VBox(14,
                Ui.field("Nome", name),
                Ui.field("Endereço", address),
                Ui.field("Cidade", city),
                Ui.field("Telefone", phone),
                Ui.field("Horário de funcionamento", hours));
        if (existing != null) {
            body.getChildren().add(active);
        }

        Dialogs.form(existing == null ? "Cadastrar ponto de coleta" : "Editar ponto de coleta",
                existing == null ? "Cadastrar" : "Salvar",
                body,
                () -> {
                    if (name.getText().isBlank()) {
                        return "Informe o nome do ponto.";
                    }
                    if (address.getText().isBlank()) {
                        return "Informe o endereço.";
                    }
                    if (city.getText().isBlank()) {
                        return "Informe a cidade.";
                    }
                    if (phone.getText().trim().length() > 15) {
                        return "O telefone pode ter no máximo 15 caracteres.";
                    }
                    return null;
                },
                () -> {
                    Long id = existing == null ? null : existing.id();
                    String nome = name.getText().trim();
                    String endereco = address.getText().trim();
                    String cidade = city.getText().trim();
                    String telefone = phone.getText();
                    String horario = hours.getText();
                    boolean ativo = active.isSelected();
                    Tasks.run(() -> AppContext.api().salvarPonto(id, nome, endereco, cidade, telefone, horario, ativo),
                            saved -> {
                                Toast.show(id == null ? "Ponto cadastrado." : "Ponto atualizado.", false);
                                reload();
                            }, message -> Toast.show(message, true));
                });
    }

    private void delete(PontoColeta point) {
        if (!Dialogs.confirm("Excluir ponto de coleta?",
                "“" + point.nome() + "” deixará de aparecer na lista. Isso não pode ser desfeito.", "Excluir", true)) {
            return;
        }
        Tasks.runVoid(() -> AppContext.api().excluirPonto(point.id()), () -> {
            Toast.show("Ponto excluído.", false);
            reload();
        }, message -> Toast.show(message, true));
    }
}
