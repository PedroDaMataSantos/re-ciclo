package br.educacao.senai.fatesg.reciclo.frontend.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Fábrica dos pedaços de tela que se repetem, para as telas falarem a mesma língua visual. */
public final class Ui {
    private Ui() {
    }

    /** Opção de lista: guarda o código do servidor e o texto mostrado. */
    public record Option(String code, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    public static Label text(String text, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    public static Label wrapped(String text, String... styleClasses) {
        Label label = text(text, styleClasses);
        label.setWrapText(true);
        return label;
    }

    public static Button button(String text, String style) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        Motion.press(button);
        return button;
    }

    public static Button button(String text, String style, Runnable action) {
        Button button = button(text, style);
        button.setOnAction(e -> action.run());
        return button;
    }

    public static TextField input(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        return field;
    }

    /** Rótulo visível acima do campo, ligado a ele. */
    public static VBox field(String label, Control input) {
        Label caption = text(label, "field-label");
        caption.setLabelFor(input);
        if (input instanceof javafx.scene.control.ComboBoxBase<?> || input instanceof javafx.scene.control.TextInputControl) {
            input.setMaxWidth(Double.MAX_VALUE);
        }
        return new VBox(6, caption, input);
    }

    public static VBox field(String label, Node input) {
        return new VBox(6, text(label, "field-label"), input);
    }

    /** Faixa de erro, escondida até receber uma mensagem. */
    public static Label banner() {
        Label banner = new Label();
        banner.setWrapText(true);
        banner.setMaxWidth(Double.MAX_VALUE);
        banner.getStyleClass().add("banner-error");
        error(banner, null);
        return banner;
    }

    public static void error(Label banner, String message) {
        boolean show = message != null && !message.isBlank();
        banner.setText(show ? message : "");
        banner.setVisible(show);
        banner.setManaged(show);
    }

    public static Region grow() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox.setVgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    public static HBox pageHeader(String title, String subtitle, Node action) {
        VBox titles = new VBox(4, text(title, "h1"), wrapped(subtitle, "muted"));
        HBox header = new HBox(16, titles, grow());
        header.setAlignment(Pos.CENTER_LEFT);
        if (action != null) {
            header.getChildren().add(action);
        }
        return header;
    }

    public static VBox page() {
        VBox page = new VBox(20);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(32, 40, 36, 40));
        return page;
    }

    public static VBox card(Node... children) {
        VBox card = new VBox(14, children);
        card.getStyleClass().add("card");
        return card;
    }
}
