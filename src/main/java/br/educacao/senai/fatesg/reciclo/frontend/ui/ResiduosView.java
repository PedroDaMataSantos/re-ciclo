package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Categoria;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Residuo;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ResiduosView extends VBox {
    private final Usuario user = AppContext.user();
    private final ObservableList<Residuo> rows = FXCollections.observableArrayList();
    private final FilteredList<Residuo> filtered = new FilteredList<>(rows, r -> true);
    private final TableView<Residuo> table = Tables.create("Nenhum resíduo cadastrado ainda.");
    private final TextField search = Ui.input("Buscar por nome");
    private final ComboBox<Ui.Option> statusFilter = new ComboBox<>();
    private final Map<Long, String> categoryNames = new HashMap<>();
    private List<Categoria> categories = List.of();
    private boolean openFormOnLoad;

    public ResiduosView(boolean openForm) {
        this.openFormOnLoad = openForm;
        getStyleClass().add("page");
        setSpacing(20);
        setPadding(new javafx.geometry.Insets(32, 40, 36, 40));

        Button add = Ui.button("Cadastrar resíduo", "btn-primary", () -> openForm(null));

        search.setPrefWidth(280);
        statusFilter.getItems().addAll(
                new Ui.Option("", "Todos os status"),
                new Ui.Option("DISPONIVEL", "Disponível"),
                new Ui.Option("EM_SOLICITACAO", "Em solicitação"),
                new Ui.Option("DESCARTADO", "Descartado"));
        statusFilter.getSelectionModel().selectFirst();
        search.textProperty().addListener((obs, old, now) -> applyFilter());
        statusFilter.valueProperty().addListener((obs, old, now) -> applyFilter());
        HBox toolbar = new HBox(12, search, statusFilter);

        table.setItems(filtered);
        table.getColumns().add(Tables.text("Nome", 220, Residuo::nome));
        table.getColumns().add(Tables.text("Categoria", 160, r -> categoryNames.getOrDefault(r.categoriaId(), "—")));
        table.getColumns().add(Tables.text("Qtd.", 70, r -> String.valueOf(r.quantidade())));
        table.getColumns().add(Tables.text("Peso", 90, r -> Fmt.weight(r.pesoKg())));
        table.getColumns().add(Tables.chip("Status", 140, Residuo::status));
        table.getColumns().add(Tables.text("Cadastro", 140, r -> Fmt.dateTime(r.dataCadastro())));
        table.getColumns().add(Tables.actions(170, this::openForm, this::delete));

        VBox card = Ui.card(toolbar, table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(
                Ui.pageHeader("Meus resíduos", "Tudo o que você cadastrou para descartar.", add),
                card);
        reload();
    }

    private void applyFilter() {
        String term = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        Ui.Option option = statusFilter.getValue();
        String status = option == null ? "" : option.code();
        filtered.setPredicate(r -> (term.isEmpty() || r.nome().toLowerCase().contains(term))
                && (status.isEmpty() || status.equals(r.status())));
    }

    private void reload() {
        Tasks.run(() -> AppContext.api().listarCategorias(), list -> {
            categories = list;
            categoryNames.clear();
            list.forEach(c -> categoryNames.put(c.id(), c.nome()));
            Tasks.run(() -> AppContext.api().listarResiduosDoUsuario(user.id()), residuos -> {
                rows.setAll(residuos);
                table.refresh();
                if (openFormOnLoad) {
                    openFormOnLoad = false;
                    openForm(null);
                }
            }, this::fail);
        }, this::fail);
    }

    private void fail(String message) {
        Toast.show(message, true);
    }

    private void openForm(Residuo existing) {
        TextField name = Ui.input("Ex.: Notebook antigo");
        ComboBox<Categoria> category = new ComboBox<>(FXCollections.observableArrayList(categories));
        category.setPromptText("Escolha a categoria");
        category.setMaxWidth(Double.MAX_VALUE);
        category.setConverter(new StringConverter<Categoria>() {
            @Override
            public String toString(Categoria c) {
                return c == null ? "" : c.nome();
            }

            @Override
            public Categoria fromString(String text) {
                return null;
            }
        });
        TextField quantity = Ui.input("1");
        TextField weight = Ui.input("Ex.: 1,5");
        TextArea description = new TextArea();
        description.setPrefRowCount(3);
        description.setWrapText(true);
        description.setPromptText("Estado, marca ou detalhes (opcional)");

        if (existing != null) {
            name.setText(existing.nome());
            categories.stream().filter(c -> c.id().equals(existing.categoriaId())).findFirst()
                    .ifPresent(category::setValue);
            quantity.setText(String.valueOf(existing.quantidade()));
            weight.setText(existing.pesoKg() == null ? "" : existing.pesoKg().toPlainString().replace('.', ','));
            description.setText(existing.descricao() == null ? "" : existing.descricao());
        }

        HBox numbers = new HBox(12, Ui.field("Quantidade", quantity), Ui.field("Peso em kg", weight));
        HBox.setHgrow(numbers.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(numbers.getChildren().get(1), Priority.ALWAYS);

        VBox body = new VBox(14,
                Ui.field("Nome", name),
                Ui.field("Categoria", category),
                numbers,
                Ui.field("Descrição", description));

        Dialogs.form(existing == null ? "Cadastrar resíduo" : "Editar resíduo",
                existing == null ? "Cadastrar" : "Salvar",
                body,
                () -> {
                    if (name.getText().isBlank()) {
                        return "Informe o nome do resíduo.";
                    }
                    if (category.getValue() == null) {
                        return "Escolha a categoria.";
                    }
                    if (parseQuantity(quantity.getText()) == null) {
                        return "A quantidade deve ser um número maior que zero.";
                    }
                    if (parseWeight(weight.getText()) == null) {
                        return "Informe o peso em kg, maior que zero e com até 2 casas decimais.";
                    }
                    return null;
                },
                () -> {
                    Long id = existing == null ? null : existing.id();
                    Long categoryId = category.getValue().id();
                    String nome = name.getText().trim();
                    String desc = description.getText();
                    Long qty = parseQuantity(quantity.getText());
                    BigDecimal kg = parseWeight(weight.getText());
                    Tasks.run(() -> AppContext.api().salvarResiduo(user.id(), id, categoryId, nome, desc, qty, kg),
                            saved -> {
                                Toast.show(id == null ? "Resíduo cadastrado." : "Resíduo atualizado.", false);
                                reload();
                            }, this::fail);
                });
    }

    private void delete(Residuo residuo) {
        if (!Dialogs.confirm("Excluir resíduo?",
                "“" + residuo.nome() + "” será removido da sua lista. Isso não pode ser desfeito.", "Excluir", true)) {
            return;
        }
        Tasks.runVoid(() -> AppContext.api().excluirResiduo(residuo.id()), () -> {
            Toast.show("Resíduo excluído.", false);
            reload();
        }, this::fail);
    }

    private static Long parseQuantity(String text) {
        try {
            long value = Long.parseLong(text.trim());
            return value > 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal parseWeight(String text) {
        try {
            BigDecimal value = new BigDecimal(text.trim().replace(',', '.'));
            if (value.signum() <= 0 || value.stripTrailingZeros().scale() > 2) {
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
