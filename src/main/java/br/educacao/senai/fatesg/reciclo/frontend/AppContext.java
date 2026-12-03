package br.educacao.senai.fatesg.reciclo.frontend;

import br.educacao.senai.fatesg.reciclo.frontend.api.AuthService;
import br.educacao.senai.fatesg.reciclo.frontend.api.DemoRecicloApi;
import br.educacao.senai.fatesg.reciclo.frontend.api.HttpRecicloApi;
import br.educacao.senai.fatesg.reciclo.frontend.api.RecicloApi;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.List;

/** Estado global do app: servidor escolhido e usuário logado. */
public final class AppContext {
    private static final ObjectProperty<Usuario> USER = new SimpleObjectProperty<>();

    private static RecicloApi api;
    private static AuthService auth;
    private static String baseUrl;
    private static boolean demo;

    private AppContext() {
    }

    /**
     * Lê a configuração. Argumentos: {@code --demo} e {@code --api=http://host:porta}.
     * Variáveis de ambiente equivalentes: {@code RECICLO_DEMO} e {@code RECICLO_API_URL}.
     */
    public static void init(List<String> args) {
        String url = System.getenv("RECICLO_API_URL");
        boolean useDemo = "true".equalsIgnoreCase(System.getenv("RECICLO_DEMO"));
        for (String arg : args) {
            if (arg.equals("--demo")) {
                useDemo = true;
            } else if (arg.startsWith("--api=")) {
                url = arg.substring("--api=".length());
            }
        }
        if (url == null || url.isBlank()) {
            url = "http://localhost:8080";
        }
        baseUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        demo = useDemo;
        api = demo ? new DemoRecicloApi() : new HttpRecicloApi(baseUrl);
        auth = new AuthService(api);
    }

    public static RecicloApi api() {
        return api;
    }

    public static AuthService auth() {
        return auth;
    }

    public static String baseUrl() {
        return baseUrl;
    }

    public static boolean demo() {
        return demo;
    }

    public static ObjectProperty<Usuario> userProperty() {
        return USER;
    }

    public static Usuario user() {
        return USER.get();
    }

    public static void setUser(Usuario usuario) {
        USER.set(usuario);
    }

    public static boolean isStaff() {
        Usuario usuario = USER.get();
        return usuario != null && usuario.staff();
    }
}
