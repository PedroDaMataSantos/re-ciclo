package br.educacao.senai.fatesg.reciclo.frontend.ui;

import br.educacao.senai.fatesg.reciclo.frontend.AppContext;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Solicitacao;
import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class DashboardView extends ScrollPane {
    private final Label offline = Ui.banner();
    private final Label availableValue = Ui.text("–", "stat-value");
    private final Label openValue = Ui.text("–", "stat-value");
    private final Label doneValue = Ui.text("–", "stat-value");
    private final Label next = Ui.wrapped("Carregando…", "muted");
    private final FlowPane categories = new FlowPane(8, 8);

    public DashboardView(ShellView.Nav nav) {
        Usuario user = AppContext.user();
        String first = user == null || user.nome() == null ? "" : user.nome().trim().split(" ")[0];

        Button addWaste = Ui.button("Cadastrar resíduo", "btn-primary", () -> nav.go("residuos", true));
        Button addRequest = Ui.button("Nova solicitação", "btn-secondary", () -> nav.go("solicitacoes", true));
        HBox actions = new HBox(10, addWaste);
        if (!AppContext.isStaff()) {
            actions.getChildren().add(addRequest);
        }

        HBox stats = new HBox(16,
                statCard("Resíduos disponíveis", availableValue, () -> nav.go("residuos", false)),
                statCard("Solicitações em andamento", openValue, () -> nav.go("solicitacoes", false)),
                statCard("Solicitações concluídas", doneValue, () -> nav.go("solicitacoes", false)));

        VBox nextCard = Ui.card(Ui.text("Próxima data agendada", "h3"), next);
        VBox categoriesCard = Ui.card(Ui.text("O que recebemos", "h3"), categories);

        VBox page = Ui.page();
        page.getChildren().addAll(
                Ui.pageHeader("Olá, " + first, "Veja como estão seus resíduos e solicitações.", actions),
                offline, stats, nextCard, categoriesCard);

        setContent(page);
        setFitToWidth(true);
        load(user);
    }

    private static VBox statCard(String title, Label value, Runnable onClick) {
        VBox card = Ui.card(Ui.text(title, "muted"), value);
        card.getStyleClass().add("stat-card");
        card.setPrefWidth(200);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setOnMouseClicked(e -> onClick.run());
        Motion.lift(card);
        return card;
    }

    private void load(Usuario user) {
        Tasks.run(() -> AppContext.api().listarResiduosDoUsuario(user.id()),
                list -> availableValue.setText(String.valueOf(
                        list.stream().filter(r -> "DISPONIVEL".equals(r.status())).count())),
                this::fail);

        Tasks.run(() -> AppContext.api().listarSolicitacoesDoUsuario(user.id()), this::showRequests, this::fail);

        Tasks.run(() -> AppContext.api().listarCategorias(),
                list -> list.forEach(c -> categories.getChildren().add(Ui.text(c.nome(), "chip", "chip-ok"))),
                this::fail);
    }

    private void showRequests(List<Solicitacao> list) {
        long open = list.stream().filter(s -> "PENDENTE".equals(s.status()) || "AGENDADA".equals(s.status())).count();
        long done = list.stream().filter(s -> "CONCLUIDA".equals(s.status())).count();
        openValue.setText(String.valueOf(open));
        doneValue.setText(String.valueOf(done));

        LocalDate today = LocalDate.now();
        Optional<Solicitacao> upcoming = list.stream()
                .filter(s -> "PENDENTE".equals(s.status()) || "AGENDADA".equals(s.status()))
                .filter(s -> Fmt.parseDate(s.dataAgendada()).filter(d -> !d.isBefore(today)).isPresent())
                .min(Comparator.comparing((Solicitacao s) -> Fmt.parseDate(s.dataAgendada()).orElse(today)));
        next.setText(upcoming
                .map(s -> Fmt.date(s.dataAgendada()) + " · " + Fmt.label(s.tipoSolicitacao()) + " · solicitação #" + s.id())
                .orElse("Nenhuma data agendada. Crie uma solicitação para marcar a entrega ou a coleta."));
    }

    private void fail(String message) {
        Ui.error(offline, message);
        availableValue.setText("–");
        openValue.setText("–");
        doneValue.setText("–");
        next.setText("Sem dados no momento.");
    }
}
