package br.educacao.senai.fatesg.reciclo.frontend;

import br.educacao.senai.fatesg.reciclo.frontend.ui.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        AppContext.init(getParameters().getRaw());
        Navigator.init(stage);
        Navigator.showLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
