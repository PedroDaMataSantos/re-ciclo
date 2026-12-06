# Re-Ciclo

O Re-Ciclo ajuda cidadãos a encaminhar eletrônicos para descarte. O aplicativo permite cadastrar resíduos, localizar pontos de coleta e acompanhar pedidos de entrega ou coleta. Operadores atendem os pedidos do seu ponto, e administradores gerenciam os cadastros e a operação.

Projeto Integrador do Grupo 04 de Engenharia de Software da Faculdade SENAI FATESG.

## Requisitos

- JDK 21 e Maven.
- PostgreSQL com acesso a um banco de demonstração e permissões para criar esquemas, papéis e extensões.
- Ambiente gráfico para executar a interface JavaFX.

## Como executar

1. Aplique no banco, nesta ordem, os scripts [01 — Esquema](database/01_esquema_reciclo.sql), [02 — Vínculo do operador](database/02_operador_ponto_coleta.sql) e [03 — Permissão de exclusão](database/03_permissao_exclusao.sql).
2. Crie um usuário com login no PostgreSQL e conceda a ele o papel `app_reciclo`. Defina as variáveis de ambiente no terminal. Exemplo em PowerShell 7:

   ```powershell
   $env:RECICLO_DB_URL = 'jdbc:postgresql://localhost:5432/reciclo?currentSchema=reciclo'
   $env:RECICLO_DB_USERNAME = 'reciclo_app'
   $env:RECICLO_DB_PASSWORD = Read-Host 'Senha do banco' -MaskInput
   ```

3. Na raiz do projeto, inicie o aplicativo. O launcher abre o JavaFX e inicia a API local em uma porta disponível.

   ```powershell
   mvn org.springframework.boot:spring-boot-maven-plugin:4.0.6:run '-Dspring-boot.run.main-class=br.educacao.senai.fatesg.reciclo.DesktopLauncher'
   ```

   Para executar somente a API, use `br.educacao.senai.fatesg.reciclo.RecicloApplication` como classe principal. A porta padrão é 8080 e pode ser definida pela variável `PORT`.

## Documentação

- [Requisitos e histórias de usuário](docs/requisitos.md)
- [Design de software](docs/design.md)
- [Testes e evidências](docs/testes.md)
- [Implantação e privacidade](docs/implantacao.md)
- [Diagramas UML](docs/uml/)
- Design de Software em [PDF](pdf/ReCiclo_Design_de_Software.pdf) e [DOCX](pdf/ReCiclo_Design_de_Software.docx)
- [Relatório de Banco de Dados II](pdf/BancoDeDadosII_Grupo04_ReCicloconfirmado.pdf)
- [Relatório de Estrutura de Dados II](<pdf/Relatório Técnico - Estrutura de Dados II - Re-Ciclo - Revisado.pdf>)
- [Relatório de Teoria da Computação](pdf/Teoria_da_Computacao_Relatorio_Tecnico_ReCiclo.pdf)
- [Fundamentos da Administração](pdf/Re-Ciclo_Fundamentos_da_Administracao_Final.pdf) e [planilha de custos](pdf/Re-Ciclo_Planilha_de_Custos_Final.xlsx)
