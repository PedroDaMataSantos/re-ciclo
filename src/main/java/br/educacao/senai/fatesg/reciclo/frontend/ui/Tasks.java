package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import br.educacao.senai.fatesg.reciclo.frontend.api.ApiException;
import javafx.application.Platform;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Roda chamadas de rede fora da thread da interface e devolve o resultado nela. */
public final class Tasks {
    private static final ExecutorService POOL = Executors.newCachedThreadPool(r -> {
        Thread thread = new Thread(r, "reciclo-api");
        thread.setDaemon(true);
        return thread;
    });

    private Tasks() {
    }

    public static <T> void run(Supplier<T> work, Consumer<T> onSuccess, Consumer<String> onFailure) {
        POOL.submit(() -> {
            try {
                T result = work.get();
                Platform.runLater(() -> onSuccess.accept(result));
            } catch (RuntimeException e) {
                String message = e.getMessage() == null ? "Erro inesperado." : e.getMessage();
                Platform.runLater(() -> {
                    if (e instanceof ApiException apiError && apiError.status() == 401 && AppContext.user() != null) {
                        AppContext.setUser(null);
                        Navigator.showLogin();
                        Toast.show("Sua sessão terminou. Entre novamente.", true);
                    } else {
                        onFailure.accept(message);
                    }
                });
            }
        });
    }

    public static void runVoid(Runnable work, Runnable onSuccess, Consumer<String> onFailure) {
        run(() -> {
            work.run();
            return Boolean.TRUE;
        }, ok -> onSuccess.run(), onFailure);
    }
}
