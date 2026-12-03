package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.regex.Pattern;

public final class PerfilView extends VBox {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public PerfilView() {
        getStyleClass().add("page");
        setSpacing(20);
        setPadding(new Insets(32, 40, 36, 40));

        Usuario user = AppContext.user();
        TextField name = Ui.input("Seu nome");
        name.setText(user.nome());
        TextField email = Ui.input("voce@exemplo.com");
        email.setText(user.email());
        TextField phone = Ui.input("Opcional");
        phone.setText(user.telefone() == null ? "" : user.telefone());
        Label error = Ui.banner();

        Button save = Ui.button("Salvar alterações", "btn-primary");
        save.setOnAction(e -> {
            String problem = validate(name.getText(), email.getText(), phone.getText());
            if (problem != null) {
                Ui.error(error, problem);
                return;
            }
            Ui.error(error, null);
            save.setDisable(true);
            Tasks.run(() -> AppContext.api().atualizarUsuario(user.id(), name.getText().trim(), email.getText().trim(), phone.getText()),
                    updated -> {
                        AppContext.setUser(updated);
                        save.setDisable(false);
                        Toast.show("Perfil atualizado.", false);
                    },
                    message -> {
                        save.setDisable(false);
                        Ui.error(error, message);
                    });
        });

        HBox badges = new HBox(8,
                Ui.text(Fmt.label(user.tipoUsuario()), "chip", "chip-ok"),
                Ui.text("Membro desde " + Fmt.date(user.dataCadastro()), "muted"));

        VBox form = Ui.card(
                Ui.text("Seus dados", "h3"),
                badges,
                error,
                Ui.field("Nome", name),
                Ui.field("E-mail", email),
                Ui.field("Telefone", phone),
                save);
        form.setMaxWidth(520);

        getChildren().addAll(
                Ui.pageHeader("Meu perfil", "Mantenha seus dados de contato em dia.", null),
                form);
    }

    private static String validate(String name, String email, String phone) {
        if (name.isBlank()) {
            return "Informe seu nome.";
        }
        if (!EMAIL.matcher(email.trim()).matches()) {
            return "Informe um e-mail válido.";
        }
        if (phone.trim().length() > 15) {
            return "O telefone pode ter no máximo 15 caracteres.";
        }
        return null;
    }
}
