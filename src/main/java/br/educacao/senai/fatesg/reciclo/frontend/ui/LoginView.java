package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class LoginView extends AuthLayout {

    public LoginView() {
        super(form());
    }

    private static Node form() {
        TextField email = Ui.input("voce@exemplo.com");
        PasswordField password = new PasswordField();
        password.setPromptText("Sua senha");
        Label error = Ui.banner();

        Label passwordCaption = Ui.text("Senha", "field-label");
        passwordCaption.setLabelFor(password);
        Hyperlink forgot = new Hyperlink("Esqueceu a senha?");
        forgot.setOnAction(e -> Navigator.showForgotPassword());
        HBox passwordRow = new HBox(passwordCaption, Ui.grow(), forgot);
        passwordRow.setAlignment(Pos.CENTER_LEFT);

        Button submit = Ui.button("Entrar", "btn-primary");
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setDefaultButton(true);

        Runnable login = () -> {
            String mail = email.getText().trim();
            String pass = password.getText();
            if (mail.isEmpty() || pass.isEmpty()) {
                Ui.error(error, "Informe o e-mail e a senha.");
                return;
            }
            Ui.error(error, null);
            submit.setDisable(true);
            submit.setText("Entrando…");
            Tasks.run(() -> AppContext.auth().login(mail, pass),
                    user -> {
                        AppContext.setUser(user);
                        Navigator.showShell();
                    },
                    message -> {
                        submit.setDisable(false);
                        submit.setText("Entrar");
                        Ui.error(error, message);
                    });
        };
        submit.setOnAction(e -> login.run());
        email.setOnAction(e -> password.requestFocus());

        Hyperlink register = new Hyperlink("Criar conta");
        register.setOnAction(e -> Navigator.showRegister());
        HBox registerRow = new HBox(4, Ui.text("Ainda não tem conta?", "muted"), register);
        registerRow.setAlignment(Pos.CENTER);

        VBox form = new VBox(18,
                Ui.text("Entrar na sua conta", "h1"),
                Ui.wrapped("Acompanhe seus resíduos e solicitações de coleta.", "muted"),
                error,
                Ui.field("E-mail", email),
                new VBox(6, passwordRow, password),
                submit,
                registerRow);

        if (AppContext.demo()) {
            form.getChildren().add(Ui.wrapped(
                    "Demonstração: entre com ana@reciclo.example (cidadã), operador@reciclo.example "
                            + "ou admin@reciclo.example, com qualquer senha.", "muted", "small"));
        }
        return form;
    }
}
