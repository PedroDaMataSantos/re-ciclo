package br.educacao.senai.fatesg.reciclo.frontend.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Troca as telas dentro de uma única janela e hospeda os avisos (toasts). */
public final class Navigator {
    private static final StackPane PAGE = new StackPane();
    private static final VBox TOASTS = new VBox(8);

    private static Stage stage;
    private static String css;

    private Navigator() {
    }

    public static void init(Stage primary) {
        stage = primary;
        css = Navigator.class.getResource("/css/reciclo.css").toExternalForm();

        TOASTS.setAlignment(Pos.BOTTOM_RIGHT);
        TOASTS.setMouseTransparent(true);
        TOASTS.setPickOnBounds(false);
        StackPane.setAlignment(TOASTS, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(TOASTS, new javafx.geometry.Insets(24));

        StackPane host = new StackPane(PAGE, TOASTS);
        Scene scene = new Scene(host, 1180, 760);
        scene.getStylesheets().add(css);

        stage.setScene(scene);
        stage.setTitle("Re-Ciclo");
        stage.setMinWidth(980);
        stage.setMinHeight(660);
    }

    public static void show(Node screen) {
        PAGE.getChildren().setAll(screen);
    }

    public static void showLogin() {
        show(new LoginView());
    }

    public static void showRegister() {
        show(new RegisterView());
    }

    public static void showForgotPassword() {
        show(new ForgotPasswordView());
    }

    public static void showShell() {
        show(new ShellView());
    }

    public static Stage stage() {
        return stage;
    }

    public static String css() {
        return css;
    }

    static VBox toasts() {
        return TOASTS;
    }
}
