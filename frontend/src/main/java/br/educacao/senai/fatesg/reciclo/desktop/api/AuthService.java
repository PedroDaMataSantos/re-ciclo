package br.educacao.senai.fatesg.reciclo.desktop.api;

import br.educacao.senai.fatesg.reciclo.desktop.model.Models.Usuario;

/**
 * Fachada de autenticação do desktop.
 *
 * <p>O backend ainda não tem rota de login nem de recuperação de senha. Enquanto isso:
 * <ul>
 *   <li>{@link #login} só confirma que o e-mail existe (a senha NÃO é conferida no servidor);</li>
 *   <li>{@link #requestPasswordReset} não envia nada.</li>
 * </ul>
 * Quando as rotas existirem, só esta classe precisa mudar: as telas continuam iguais.
 */
public final class AuthService {
    private final RecicloApi api;

    public AuthService(RecicloApi api) {
        this.api = api;
    }

    public Usuario login(String email, String senha) {
        try {
            return api.buscarUsuarioPorEmail(email.trim());
        } catch (ApiException e) {
            if (e.status() == 404) {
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
