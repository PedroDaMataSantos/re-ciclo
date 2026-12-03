package br.educacao.senai.fatesg.reciclo.frontend.ui;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.function.Supplier;

/** Janelas modais no mesmo visual do app: confirmação e formulário com erro dentro da janela. */
public final class Dialogs {
    private Dialogs() {
    }

    public static boolean confirm(String title, String message, String confirmLabel, boolean danger) {
        Dialog<ButtonType> dialog = base(title);
        ButtonType ok = new ButtonType(confirmLabel, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ok, cancel);

        VBox content = new VBox(10, Ui.text(title, "h2"), Ui.wrapped(message, "muted"));
        content.setPrefWidth(380);
        content.setPadding(new Insets(8, 8, 4, 8));
        pane.setContent(content);
        styleButtons(pane, ok, cancel, danger ? "btn-danger" : "btn-primary");

        Optional<ButtonType> result = dialog.showAndWait();
        return result.isPresent() && result.get() == ok;
    }

    /**
     * Abre um formulário. {@code validate} devolve a mensagem de erro (ou null); só quando
     * não há erro a janela fecha e {@code onConfirm} roda.
     */
    public static void form(String title, String confirmLabel, Node body, Supplier<String> validate, Runnable onConfirm) {
        Dialog<ButtonType> dialog = base(title);
        ButtonType ok = new ButtonType(confirmLabel, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ok, cancel);

        Label error = Ui.banner();
        VBox content = new VBox(16, Ui.text(title, "h2"), body, error);
        content.setPrefWidth(460);
        content.setPadding(new Insets(8, 8, 4, 8));
        pane.setContent(content);
        styleButtons(pane, ok, cancel, "btn-primary");

        Button okButton = (Button) pane.lookupButton(ok);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String message = validate.get();
            if (message != null) {
                Ui.error(error, message);
                event.consume();
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ok) {
            onConfirm.run();
        }
    }

    private static Dialog<ButtonType> base(String title) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(Navigator.stage());
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setGraphic(null);
        dialog.getDialogPane().getStylesheets().add(Navigator.css());
        dialog.getDialogPane().getStyleClass().add("rc-dialog");
        return dialog;
    }

    private static void styleButtons(DialogPane pane, ButtonType ok, ButtonType cancel, String okStyle) {
        pane.lookupButton(ok).getStyleClass().add(okStyle);
        pane.lookupButton(cancel).getStyleClass().add("btn-secondary");
    }
}
