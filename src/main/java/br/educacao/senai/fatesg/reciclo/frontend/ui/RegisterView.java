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

import java.util.regex.Pattern;

public final class RegisterView extends AuthLayout {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public RegisterView() {
        super(form());
    }

    private static Node form() {
        TextField name = Ui.input("Seu nome completo");
        TextField email = Ui.input("voce@exemplo.com");
        TextField phone = Ui.input("Opcional");
        PasswordField password = new PasswordField();
        password.setPromptText("Pelo menos 8 caracteres");
        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Repita a senha");
        Label error = Ui.banner();

        Button submit = Ui.button("Criar conta", "btn-primary");
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setDefaultButton(true);

        Runnable register = () -> {
            String problem = validate(name.getText(), email.getText(), phone.getText(), password.getText(), confirm.getText());
            if (problem != null) {
                Ui.error(error, problem);
                return;
            }
            Ui.error(error, null);
            submit.setDisable(true);
            submit.setText("Criando conta…");
            Tasks.run(() -> AppContext.auth().register(name.getText(), email.getText(), password.getText(), phone.getText()),
                    user -> {
                        AppContext.setUser(user);
                        Navigator.showShell();
                        Toast.show("Conta criada. Bem-vindo(a), " + firstName(user.nome()) + ".", false);
                    },
                    message -> {
                        submit.setDisable(false);
                        submit.setText("Criar conta");
                        Ui.error(error, message);
                    });
        };
        submit.setOnAction(e -> register.run());

        Hyperlink login = new Hyperlink("Entrar");
        login.setOnAction(e -> Navigator.showLogin());
        HBox loginRow = new HBox(4, Ui.text("Já tem conta?", "muted"), login);
        loginRow.setAlignment(Pos.CENTER);

        return new VBox(16,
                Ui.text("Criar sua conta", "h1"),
                Ui.wrapped("Leva um minuto. Depois é só cadastrar o que você quer descartar.", "muted"),
                error,
                Ui.field("Nome", name),
                Ui.field("E-mail", email),
                Ui.field("Telefone", phone),
                Ui.field("Senha", password),
                Ui.field("Confirmar senha", confirm),
                submit,
                loginRow);
    }

    private static String validate(String name, String email, String phone, String password, String confirm) {
        if (name.isBlank()) {
            return "Informe seu nome.";
        }
        if (!EMAIL.matcher(email.trim()).matches()) {
            return "Informe um e-mail válido.";
        }
        if (phone.trim().length() > 15) {
            return "O telefone pode ter no máximo 15 caracteres.";
        }
        if (password.length() < 8) {
            return "A senha deve ter pelo menos 8 caracteres.";
        }
        if (!password.equals(confirm)) {
            return "As senhas não coincidem.";
        }
        return null;
    }

    private static String firstName(String fullName) {
        String trimmed = fullName == null ? "" : fullName.trim();
        int space = trimmed.indexOf(' ');
        return space > 0 ? trimmed.substring(0, space) : trimmed;
    }
}
