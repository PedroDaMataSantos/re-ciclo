package br.educacao.senai.fatesg.reciclo.frontend.ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.control.Label;
import javafx.util.Duration;

/** Aviso curto no canto da janela: some sozinho em poucos segundos. */
public final class Toast {
    private Toast() {
    }

    public static void show(String message, boolean error) {
        Label toast = new Label(message);
        toast.setWrapText(true);
        toast.setMaxWidth(380);
        toast.getStyleClass().addAll("toast", error ? "toast-error" : "toast-ok");
        Navigator.toasts().getChildren().add(toast);

        FadeTransition in = new FadeTransition(Duration.millis(160), toast);
        in.setFromValue(0);
        in.setToValue(1);
        PauseTransition stay = new PauseTransition(Duration.seconds(error ? 5 : 3));
        FadeTransition out = new FadeTransition(Duration.millis(260), toast);
        out.setToValue(0);
        SequentialTransition life = new SequentialTransition(in, stay, out);
        life.setOnFinished(e -> Navigator.toasts().getChildren().remove(toast));
        life.play();
    }
}
