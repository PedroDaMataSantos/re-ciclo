# Parte II — Design, validação e implantação

## 5 Arquitetura e responsabilidades

O aplicativo reúne uma interface JavaFX, uma API Spring Boot, serviços de aplicação, repositórios Spring Data JPA e PostgreSQL. A interface envia requisições HTTP locais à API. Os controladores encaminham as ações a serviços que verificam regras e acessos; os repositórios persistem as entidades. `UsuarioService` gera e compara hashes BCrypt e `SolicitacaoService` executa a abertura transacional, a gestão de estados e a leitura com AVL. O banco impõe chaves, restrições e gatilhos. Views e procedures do SQL oferecem consultas e operações adicionais para administração e demonstração, mas a criação do pedido na interface usa JPA.

| Componente | Responsabilidade principal |
|---|---|
| JavaFX / `HttpRecicloApi` | Formulários, navegação e comunicação HTTP com a API local. |
| Controladores e `PermissaoConfig` | Rotas, autenticação Basic por requisição e regras gerais de acesso. |
| Serviços | Cadastro, validação, autorização, transações e acompanhamento. |
| Repositórios JPA | Consultas por titular e ponto, gravação de pedidos e itens. |
| PostgreSQL / esquema `reciclo` | Persistência, integridade, gatilhos, views e rotinas SQL do projeto. |

### Principais decisões de design

| Decisão | Justificativa |
|---|---|
| Separar a interface JavaFX da API Spring Boot | Mantém a navegação e os formulários independentes das regras de negócio e da persistência, facilitando mudanças na interface. |
| Enviar à API as credenciais em cada requisição protegida e obter o usuário no backend | Permite que a autorização use a identidade autenticada, sem confiar em um ID de titular escolhido pelo cliente. A comunicação do aplicativo demonstrado ocorre localmente. |
| Concentrar validação e autorização nos serviços | Evita repetir regras nos controladores e verifica titularidade, estado, ponto e perfil antes de alterar dados. |
| Gravar pedido e itens em transação, com restrições adicionais no banco | Uma falha na inclusão de qualquer item reverte a operação; chaves, restrições e gatilhos preservam a integridade também em gravações SQL. |
| Usar uma árvore AVL para a leitura das solicitações do cidadão | Organiza em memória os registros que vieram do banco por identificador e permite listagem ordenada e busca pelo número do pedido. |
| Diferenciar acesso do cidadão, operador e administrador | O cidadão consulta seus pedidos, o operador atende os vinculados ao seu ponto e a administração gerencia a operação. |

## 6 Fluxo funcional demonstrável

O cidadão cadastra e classifica o resíduo, consulta um ponto ativo e solicita ENTREGA ou COLETA, informando o endereço quando necessário. O serviço valida e salva o pedido com status PENDENTE. O titular acompanha o histórico, enquanto operador ou administrador agenda e conclui o atendimento. Os testes registram uma entrega concluída e a rejeição de uma COLETA sem endereço.

O e-mail identifica a conta no login e serve de contato. A consulta ao histórico usa a identidade autenticada. O cidadão acessa os próprios pedidos, o operador acessa os pedidos do seu ponto e o administrador tem acesso de gestão. A seção de [implantação e privacidade](implantacao.md#8-dados-pessoais-e-privacidade) detalha a finalidade, o armazenamento e a proteção dos dados.
