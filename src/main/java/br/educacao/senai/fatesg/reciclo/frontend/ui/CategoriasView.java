package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Categoria;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Catálogo de categorias de resíduo, só para operadores e administradores. */
public final class CategoriasView extends VBox {
    private final ObservableList<Categoria> rows = FXCollections.observableArrayList();
    private final TableView<Categoria> table = Tables.create("Nenhuma categoria cadastrada.");

    public CategoriasView() {
        getStyleClass().add("page");
        setSpacing(20);
        setPadding(new Insets(32, 40, 36, 40));

        Button add = Ui.button("Cadastrar categoria", "btn-primary", () -> openForm(null));

        table.setItems(rows);
        table.getColumns().add(Tables.text("Nome", 200, Categoria::nome));
        table.getColumns().add(Tables.text("Descrição", 420, c -> Fmt.dash(c.descricao())));
        table.getColumns().add(Tables.actions(170, this::openForm, this::delete));

        VBox card = Ui.card(table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(
                Ui.pageHeader("Categorias", "Tipos de resíduo que a Re-Ciclo recebe.", add),
                card);
        reload();
    }

    private void reload() {
        Tasks.run(() -> AppContext.api().listarCategorias(), list -> rows.setAll(list), message -> Toast.show(message, true));
    }

    private void openForm(Categoria existing) {
        TextField name = Ui.input("Ex.: Informática");
        TextArea description = new TextArea();
        description.setPrefRowCount(3);
        description.setWrapText(true);
        description.setPromptText("O que entra nesta categoria (opcional)");
        if (existing != null) {
            name.setText(existing.nome());
            description.setText(existing.descricao() == null ? "" : existing.descricao());
        }

        VBox body = new VBox(14, Ui.field("Nome", name), Ui.field("Descrição", description));

        Dialogs.form(existing == null ? "Cadastrar categoria" : "Editar categoria",
                existing == null ? "Cadastrar" : "Salvar",
                body,
                () -> name.getText().isBlank() ? "Informe o nome da categoria." : null,
                () -> {
                    Long id = existing == null ? null : existing.id();
                    String nome = name.getText().trim();
                    String desc = description.getText();
                    Tasks.run(() -> AppContext.api().salvarCategoria(id, nome, desc),
                            saved -> {
                                Toast.show(id == null ? "Categoria cadastrada." : "Categoria atualizada.", false);
                                reload();
                            }, message -> Toast.show(message, true));
                });
    }

    private void delete(Categoria category) {
        if (!Dialogs.confirm("Excluir categoria?",
                "“" + category.nome() + "” será removida do catálogo. Isso não pode ser desfeito.", "Excluir", true)) {
            return;
        }
        Tasks.runVoid(() -> AppContext.api().excluirCategoria(category.id()), () -> {
            Toast.show("Categoria excluída.", false);
            reload();
        }, message -> Toast.show(message, true));
    }
}
