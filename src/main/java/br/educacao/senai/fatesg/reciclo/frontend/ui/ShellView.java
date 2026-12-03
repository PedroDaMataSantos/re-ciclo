package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

/** Janela principal depois do login: menu lateral e a área da tela escolhida. */
public final class ShellView extends HBox {

    @FunctionalInterface
    public interface Nav {
        /** Abre a tela {@code key}; com {@code create} já abre o formulário de cadastro dela. */
        void go(String key, boolean create);
    }

    private final StackPane content = new StackPane();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    public ShellView() {
        content.getStyleClass().add("content");
        HBox.setHgrow(content, Priority.ALWAYS);
        getChildren().addAll(sidebar(), content);
        open("inicio", false);
    }

    private VBox sidebar() {
        VBox side = new VBox(4);
        side.getStyleClass().add("sidebar");
        side.setPrefWidth(248);
        side.setMinWidth(248);
        side.setMaxWidth(248);

        Label brand = Ui.text("Re-Ciclo", "brand-word");
        VBox.setMargin(brand, new Insets(0, 0, 24, 0));
        side.getChildren().add(brand);

        addNav(side, "inicio", "Início");
        addNav(side, "residuos", "Meus resíduos");
        addNav(side, "solicitacoes", "Solicitações");
        addNav(side, "pontos", "Pontos de coleta");
        if (AppContext.isStaff()) {
            addNav(side, "categorias", "Categorias");
        }
        addNav(side, "perfil", "Meu perfil");

        side.getChildren().add(Ui.grow());
        side.getChildren().add(userBlock());
        return side;
    }

    private void addNav(VBox side, String key, String title) {
        Button button = new Button(title);
        button.getStyleClass().add("nav-item");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> open(key, false));
        navButtons.put(key, button);
        side.getChildren().add(button);
    }

    private VBox userBlock() {
        Label name = new Label();
        name.getStyleClass().add("user-name");
        name.textProperty().bind(Bindings.createStringBinding(() -> {
            Usuario user = AppContext.user();
            return user == null ? "" : user.nome();
        }, AppContext.userProperty()));

        Label mail = new Label();
        mail.getStyleClass().add("user-mail");
        mail.textProperty().bind(Bindings.createStringBinding(() -> {
            Usuario user = AppContext.user();
            return user == null ? "" : user.email();
        }, AppContext.userProperty()));

        Usuario current = AppContext.user();
        Label role = Ui.text(Fmt.label(current == null ? null : current.tipoUsuario()), "chip", "chip-brand");

        Button exit = Ui.button("Sair", "btn-ghost");
        exit.setOnAction(event -> {
            exit.setDisable(true);
            Tasks.runVoid(AppContext.api()::logout, () -> {
                AppContext.setUser(null);
                Navigator.showLogin();
            }, message -> {
                exit.setDisable(false);
                Toast.show(message, true);
            });
        });
        exit.setMaxWidth(Double.MAX_VALUE);

        VBox block = new VBox(6, name, mail, role, exit);
        VBox.setMargin(exit, new Insets(10, 0, 0, 0));
        block.setPadding(new Insets(0, 4, 0, 12));
        return block;
    }

    private void open(String key, boolean create) {
        navButtons.forEach((k, button) -> {
            button.getStyleClass().remove("active");
            if (k.equals(key)) {
                button.getStyleClass().add("active");
            }
        });
        Nav nav = this::open;
        Node view = switch (key) {
            case "residuos" -> new ResiduosView(create);
            case "solicitacoes" -> new SolicitacoesView(create);
            case "pontos" -> new PontosView();
            case "categorias" -> new CategoriasView();
            case "perfil" -> new PerfilView();
            default -> new DashboardView(nav);
        };
        content.getChildren().setAll(view);
        Motion.fade(view);
    }
}
