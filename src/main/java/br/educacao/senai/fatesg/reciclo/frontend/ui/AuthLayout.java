package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Moldura das telas de entrada: painel escuro da marca à esquerda, formulário à direita. */
class AuthLayout extends HBox {

    AuthLayout(Node form) {
        VBox brand = brandPanel();
        brand.setPrefWidth(480);
        brand.setMinWidth(400);
        brand.setMaxWidth(520);

        if (form instanceof Region region) {
            region.setMaxWidth(400);
            region.setMaxHeight(Region.USE_PREF_SIZE);
        }
        // O formulário fica centralizado; se a janela for baixa demais, a área rola em vez de cortar.
        StackPane centered = new StackPane(form);
        centered.getStyleClass().add("auth-right");
        StackPane.setAlignment(form, Pos.CENTER);
        ScrollPane right = new ScrollPane(centered);
        right.setFitToWidth(true);
        right.setFitToHeight(true);
        HBox.setHgrow(right, Priority.ALWAYS);

        getChildren().addAll(brand, right);

        // Em janelas estreitas o painel da marca sai e o formulário fica com toda a largura.
        brand.visibleProperty().bind(widthProperty().greaterThan(900));
        brand.managedProperty().bind(brand.visibleProperty());

        Motion.enter(form);
    }

    private static VBox brandPanel() {
        FlowPane categories = new FlowPane(8, 8);
        for (String name : new String[]{"Informática", "Celulares", "Áudio e vídeo", "Eletrodomésticos",
                "Pilhas e baterias", "Lâmpadas"}) {
            categories.getChildren().add(Ui.text(name, "chip", "chip-brand"));
        }

        String server = AppContext.demo()
                ? "Modo demonstração: os dados ficam só na memória."
                : "Servidor: " + AppContext.baseUrl();
        Label foot = Ui.text(server, "brand-foot");

        VBox panel = new VBox(18,
                Ui.text("Re-Ciclo", "brand-word"),
                Ui.grow(),
                Ui.wrapped("Descarte eletrônico com coleta agendada", "brand-h1"),
                Ui.wrapped("Cadastre seus resíduos, escolha um ponto de coleta e acompanhe cada solicitação até o fim.", "brand-lead"),
                categories,
                Ui.grow(),
                foot);
        panel.getStyleClass().add("auth-brand");
        return panel;
    }
}
