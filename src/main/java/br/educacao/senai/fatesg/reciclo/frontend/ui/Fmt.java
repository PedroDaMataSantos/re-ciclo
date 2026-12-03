package br.educacao.senai.fatesg.reciclo.frontend.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Texto de tela: rótulos dos enums, datas e pesos no formato brasileiro. */
public final class Fmt {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Locale BR = Locale.of("pt", "BR");

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("DISPONIVEL", "Disponível"),
            Map.entry("EM_SOLICITACAO", "Em solicitação"),
            Map.entry("DESCARTADO", "Descartado"),
            Map.entry("PENDENTE", "Pendente"),
            Map.entry("AGENDADA", "Agendada"),
            Map.entry("CONCLUIDA", "Concluída"),
            Map.entry("CANCELADA", "Cancelada"),
            Map.entry("ENTREGA", "Entrega"),
            Map.entry("COLETA", "Coleta"),
            Map.entry("CIDADAO", "Cidadão"),
            Map.entry("OPERADOR", "Operador"),
            Map.entry("ADMIN", "Administrador"),
            Map.entry("ATIVO", "Ativo"),
            Map.entry("INATIVO", "Inativo"));

    private Fmt() {
    }

    public static String label(String code) {
        if (code == null || code.isBlank()) {
            return "—";
        }
        String known = LABELS.get(code);
        if (known != null) {
            return known;
        }
        String text = code.toLowerCase(BR).replace('_', ' ');
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /** Classe de cor da etiqueta de status. */
    public static String chip(String code) {
        if (code == null) {
            return "chip-muted";
        }
        return switch (code) {
            case "DISPONIVEL", "CONCLUIDA", "ATIVO" -> "chip-ok";
            case "PENDENTE" -> "chip-warn";
            case "AGENDADA", "EM_SOLICITACAO" -> "chip-info";
            default -> "chip-muted";
        };
    }

    public static String dateTime(String iso) {
        if (iso == null || iso.isBlank()) {
            return "—";
        }
        try {
            return LocalDateTime.parse(iso).format(DATE_TIME);
        } catch (DateTimeParseException e) {
            return date(iso);
        }
    }

    public static String date(String iso) {
        if (iso == null || iso.isBlank()) {
            return "—";
        }
        try {
            return LocalDate.parse(iso).format(DATE);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(iso).format(DATE);
            } catch (DateTimeParseException e2) {
                return iso;
            }
        }
    }

    public static Optional<LocalDate> parseDate(String iso) {
        if (iso == null || iso.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(iso));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    public static String weight(BigDecimal kg) {
        return kg == null ? "—" : String.format(BR, "%.2f kg", kg);
    }

    public static String dash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
