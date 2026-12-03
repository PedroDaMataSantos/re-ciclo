package br.educacao.senai.fatesg.reciclo.frontend;

import javafx.application.Application;

/**
 * Ponto de entrada sem herdar de {@link Application}, para o IntelliJ/JVM
 * carregar o JavaFX pelo classpath sem precisar configurar --module-path.
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
