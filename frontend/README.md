# Re-Ciclo Desktop (JavaFX)

Interface desktop do Re-Ciclo. É um projeto Maven **separado** do backend: nada em `src/` ou no `pom.xml` da raiz foi alterado.

## Como rodar

```bash
cd frontend

# Sem backend nem banco: dados de exemplo só em memória
mvn javafx:run -Djavafx.args="--demo"

# Com o backend no ar (padrão: http://localhost:8080)
mvn javafx:run
mvn javafx:run -Djavafx.args="--api=http://localhost:9090"
```

Variáveis de ambiente equivalentes: `RECICLO_DEMO=true` e `RECICLO_API_URL=...`.

No modo demonstração, entre com `ana@reciclo.example` (cidadã), `operador@reciclo.example` ou `admin@reciclo.example`, com qualquer senha.

## Telas

- Entrada: login, criar conta, esqueceu a senha.
- Cidadão: início, meus resíduos, solicitações (com detalhes e histórico), pontos de coleta, meu perfil.
- Operador e administrador: tudo acima, mais categorias e a gestão de pontos de coleta; solicitações listam todos os usuários.

## O que ainda depende do backend

- **Login:** não existe rota de autenticação. Hoje `AuthService.login` só confirma que o e-mail existe (`GET /reciclo/usuario/email/{email}`); a senha não é conferida.
- **Esqueceu a senha:** não existe rota. `AuthService.requestPasswordReset` está vazio (TODO).
- O backend ainda não tem classe `@SpringBootApplication`, banco configurado nem `GlobalExceptionHandler`, então ele não sobe sozinho.

Quando essas rotas existirem, só `api/AuthService.java` precisa mudar.

## Estrutura

- `api/`: `RecicloApi` (contrato), `HttpRecicloApi` (rotas reais), `DemoRecicloApi` (memória), `AuthService`.
- `ui/`: telas, componentes e tema (`resources/css/reciclo.css`).
- `model/Models.java`: espelho dos DTOs de resposta do backend.
