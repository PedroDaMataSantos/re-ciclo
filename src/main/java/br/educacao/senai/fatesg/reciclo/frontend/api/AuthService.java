package br.educacao.senai.fatesg.reciclo.frontend.api;

import br.educacao.senai.fatesg.reciclo.frontend.model.Models.Usuario;

/** Fachada de autenticação do desktop. */
public final class AuthService {
    private final RecicloApi api;

    public AuthService(RecicloApi api) {
        this.api = api;
    }

    public Usuario login(String email, String senha) {
        try {
            return api.login(email.trim(), senha);
        } catch (ApiException e) {
            if (e.status() == 401) {
                throw new ApiException(401, "E-mail ou senha incorretos.");
            }
            throw e;
        }
    }

    public Usuario register(String nome, String email, String senha, String telefone) {
        return api.criarUsuario(nome.trim(), email.trim(), senha, telefone == null ? null : telefone.trim());
    }

    public void requestPasswordReset(String email) {
        // TODO: chamar a rota de recuperação de senha quando o backend a oferecer.
    }
}
