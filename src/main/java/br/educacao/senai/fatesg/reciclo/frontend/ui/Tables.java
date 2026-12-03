package br.educacao.senai.fatesg.reciclo.frontend.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;
import java.util.function.Function;

/** Tabelas no padrão do app: linhas de 48px, etiquetas de status e botões por linha. */
public final class Tables {
    private Tables() {
    }

    public static <T> TableView<T> create(String emptyMessage) {
        TableView<T> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label(emptyMessage));
        table.setFixedCellSize(48);
        return table;
    }

    public static <T> TableColumn<T, String> text(String title, double width, Function<T, String> value) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setSortable(false);
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        return column;
    }

    /** Coluna de status: mostra uma etiqueta colorida a partir do código do servidor. */
    public static <T> TableColumn<T, String> chip(String title, double width, Function<T, String> code) {
        TableColumn<T, String> column = text(title, width, code);
        column.setCellFactory(col -> new TableCell<T, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label chip = new Label(Fmt.label(item));
                chip.getStyleClass().addAll("chip", Fmt.chip(item));
                setGraphic(chip);
                setText(null);
            }
        });
        return column;
    }

    /** Coluna de ações por linha. Passe {@code null} para esconder um dos botões. */
    public static <T> TableColumn<T, Void> actions(double width, Consumer<T> edit, Consumer<T> delete) {
        TableColumn<T, Void> column = new TableColumn<>("");
        column.setPrefWidth(width);
        column.setSortable(false);
        column.setCellFactory(col -> new TableCell<T, Void>() {
            private final HBox box = new HBox(8);

            {
                if (edit != null) {
                    Button editButton = Ui.button("Editar", "btn-small");
                    editButton.setOnAction(e -> edit.accept(current()));
                    box.getChildren().add(editButton);
                }
                if (delete != null) {
                    Button deleteButton = Ui.button("Excluir", "btn-small-danger");
                    deleteButton.setOnAction(e -> delete.accept(current()));
                    box.getChildren().add(deleteButton);
                }
            }

            private T current() {
                return getTableView().getItems().get(getIndex());
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        return column;
    }
}
