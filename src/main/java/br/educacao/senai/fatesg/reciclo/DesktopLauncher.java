package br.educacao.senai.fatesg.reciclo;

import br.educacao.senai.fatesg.reciclo.frontend.App;
import javafx.application.Application;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Inicia o backend e o JavaFX no mesmo processo no pacote Windows. */
public final class DesktopLauncher {
    private DesktopLauncher() {
    }

    public static void main(String[] args) throws URISyntaxException {
        List<String> configuracao = new ArrayList<>(List.of("--server.address=127.0.0.1", "--server.port=0"));
        Path arquivoLocal = buscarConfiguracaoLocal();
        if (arquivoLocal != null) {
            configuracao.add("--spring.config.additional-location=" + arquivoLocal.toUri());
        }

        try (var contexto = (ServletWebServerApplicationContext) SpringApplication.run(
                RecicloApplication.class, configuracao.toArray(String[]::new))) {
            int porta = contexto.getWebServer().getPort();
            Application.launch(App.class, "--api=http://127.0.0.1:" + porta);
        }
    }

    private static Path buscarConfiguracaoLocal() throws URISyntaxException {
        Path origem = Path.of(DesktopLauncher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        for (Path pasta = Files.isDirectory(origem) ? origem : origem.getParent(); pasta != null; pasta = pasta.getParent()) {
            Path arquivo = pasta.resolve("application-local.properties");
            if (Files.isRegularFile(arquivo)) {
                return arquivo;
            }
        }
        return null;
    }
}
