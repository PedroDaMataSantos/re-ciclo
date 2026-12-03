package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.regex.Pattern;

public final class ForgotPasswordView extends AuthLayout {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public ForgotPasswordView() {
        super(form());
    }

    private static Node form() {
        VBox body = new VBox(18);
        showRequest(body);
        return body;
    }

    private static void showRequest(VBox body) {
        TextField email = Ui.input("voce@exemplo.com");
        Label error = Ui.banner();

        Button submit = Ui.button("Enviar instruções", "btn-primary");
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setDefaultButton(true);
        submit.setOnAction(e -> {
            String mail = email.getText().trim();
            if (!EMAIL.matcher(mail).matches()) {
                Ui.error(error, "Informe um e-mail válido.");
                return;
            }
            Ui.error(error, null);
            submit.setDisable(true);
            submit.setText("Enviando…");
            Tasks.runVoid(() -> AppContext.auth().requestPasswordReset(mail),
                    () -> showDone(body, mail),
                    message -> {
                        submit.setDisable(false);
                        submit.setText("Enviar instruções");
                        Ui.error(error, message);
                    });
        });

        Button back = Ui.button("Voltar para o login", "btn-secondary", Navigator::showLogin);
        back.setMaxWidth(Double.MAX_VALUE);

        body.getChildren().setAll(
                Ui.text("Esqueceu a senha?", "h1"),
                Ui.wrapped("Informe o e-mail da sua conta. Se ele estiver cadastrado, você recebe as instruções para criar uma nova senha.", "muted"),
                error,
                Ui.field("E-mail", email),
                submit,
                back);
    }

    private static void showDone(VBox body, String mail) {
        Button back = Ui.button("Voltar para o login", "btn-primary", Navigator::showLogin);
        back.setMaxWidth(Double.MAX_VALUE);
        Button other = Ui.button("Usar outro e-mail", "btn-secondary", () -> showRequest(body));
        other.setMaxWidth(Double.MAX_VALUE);

        body.getChildren().setAll(
                Ui.text("Verifique seu e-mail", "h1"),
                Ui.wrapped("Se " + mail + " tiver uma conta, as instruções para criar uma nova senha chegam em alguns minutos.", "muted"),
                back,
                other);
        Motion.fade(body);
    }
}
