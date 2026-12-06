package br.educacao.senai.fatesg.reciclo.frontend.ui;

import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public final class SobreView extends ScrollPane {
    public SobreView() {
        ImageView logo = new ImageView(new Image("/images/re-ciclo-logo.png"));
        logo.setFitWidth(320);
        logo.setPreserveRatio(true);
        logo.setAccessibleText("Logotipo oficial do Re-Ciclo");

        VBox page = Ui.page();
        page.getChildren().addAll(
                Ui.text("Sobre o Re-Ciclo", "h1"),
                Ui.card(logo, Ui.wrapped("Seu eletrônico tem um novo destino", "h3")),
                strategicCard("Missão", "Facilitar o descarte responsável de resíduos eletrônicos, conectando pessoas "
                        + "a pontos de coleta e permitindo o acompanhamento do encaminhamento dos materiais."),
                strategicCard("Visão", "Tornar o Re-Ciclo uma referência local em descarte de eletrônicos com apoio "
                        + "digital e ampliar a cobertura conforme novos pontos participem."),
                strategicCard("Valores", "Responsabilidade ambiental, simplicidade de uso, transparência no "
                        + "acompanhamento, privacidade dos dados e colaboração com os pontos de coleta."));

        setContent(page);
        setFitToWidth(true);
    }

    private static VBox strategicCard(String title, String description) {
        return Ui.card(Ui.text(title, "h3"), Ui.wrapped(description));
    }
}
