package br.educacao.senai.fatesg.reciclo.frontend.ui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.util.Duration;

/** Movimento discreto: o botão cede ao clique, o cartão sobe 2px, a tela entra uma vez. */
public final class Motion {
    private Motion() {
    }

    public static void press(Button button) {
        button.pressedProperty().addListener((obs, was, is) -> {
            button.setScaleX(is ? 0.97 : 1);
            button.setScaleY(is ? 0.97 : 1);
        });
    }

    public static void lift(Node node) {
        node.setOnMouseEntered(e -> slide(node, -2));
        node.setOnMouseExited(e -> slide(node, 0));
    }

    /** Entrada única de uma tela: surge de 10px abaixo. */
    public static void enter(Node node) {
        node.setOpacity(0);
        node.setTranslateY(10);
        FadeTransition fade = new FadeTransition(Duration.millis(260), node);
        fade.setToValue(1);
        TranslateTransition rise = new TranslateTransition(Duration.millis(260), node);
        rise.setToY(0);
        new ParallelTransition(fade, rise).play();
    }

    public static void fade(Node node) {
        node.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(180), node);
        fade.setToValue(1);
        fade.play();
    }

    private static void slide(Node node, double y) {
        TranslateTransition slide = new TranslateTransition(Duration.millis(120), node);
        slide.setToY(y);
        slide.play();
    }
}
