package br.educacao.senai.fatesg.reciclo.frontend.api;

/** Erro de comunicação ou de regra devolvido pelo servidor, já com mensagem pronta para a tela. */
public class ApiException extends RuntimeException {
    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    /** Código HTTP, ou 0 quando o servidor nem respondeu. */
    public int status() {
        return status;
    }
}
