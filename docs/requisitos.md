# Parte I — Problema, requisitos e modelagem

## 1 Problema, público e escopo

O descarte de eletrônicos exige que a pessoa identifique o material, encontre um ponto de coleta e acompanhe a destinação. O Re-Ciclo reúne essas etapas em uma interface para cidadãos e oferece a operadores e administradores recursos de atendimento e gestão. O cidadão cadastra resíduos, consulta locais ativos e abre solicitações de ENTREGA ou COLETA; o operador acompanha os pedidos vinculados ao seu ponto; o administrador gerencia os cadastros e a operação.

O sistema registra o encaminhamento e o andamento dos pedidos. A retirada física, a triagem e a reciclagem dos materiais ocorrem fora do aplicativo.

## 2 Histórias de usuário e critérios de aceitação

### HU01 · RF01

Como cidadão, quero criar minha conta e entrar no aplicativo para usar as funcionalidades com segurança.

- CA01.1: com nome, e-mail ainda não cadastrado e senha de 8 caracteres a 72 bytes, a conta é criada com o perfil CIDADAO (RN01).
- CA01.2: um e-mail já cadastrado é recusado (restrição UNIQUE).
- CA01.3: a senha é guardada apenas como hash bcrypt, nunca em texto (RN02).
- CA01.4: com e-mail e senha corretos o usuário entra; com credenciais erradas o acesso é negado.

### HU02 · RF02 e RF03

Como cidadão, quero cadastrar e classificar meus eletrônicos para depois selecioná-los no descarte.

- CA02.1: com nome, categoria existente, quantidade inteira maior que zero e peso unitário maior que zero, o resíduo é gravado com status DISPONIVEL e vinculado ao cidadão (RN03).
- CA02.2: o cidadão vê apenas os próprios resíduos.

### HU03 · RF04

Como cidadão, quero consultar os pontos de coleta para escolher onde descartar.

- CA03.1: a consulta mostra nome, endereço, cidade, telefone e horário de funcionamento dos pontos ativos.
- CA03.2: pontos inativos não aparecem para o cidadão.

### HU04 · RF05

Como cidadão, quero solicitar a entrega ou a coleta dos meus resíduos para encaminhá-los ao descarte.

- CA04.1: com ponto ativo e ao menos um resíduo próprio e disponível, sem repetição, a solicitação é criada como PENDENTE, os resíduos passam a EM_SOLICITACAO e o histórico registra a criação (RN04, RN06, RN09).
- CA04.2: uma solicitação do tipo COLETA exige endereço de coleta (RN05).
- CA04.3: a data, quando informada, não pode estar no passado (RN04).
- CA04.4: ponto inativo, coleta sem endereço ou resíduo de outro usuário ou indisponível geram mensagem de erro e nada é gravado.

### HU05 · RF06

Como cidadão, quero ver a situação e o histórico dos meus pedidos e buscar um pedido pelo número para acompanhar o atendimento.

- CA05.1: a listagem mostra os pedidos do titular em ordem crescente de número, inclusive os cancelados; sem pedidos, a lista fica vazia.
- CA05.2: a busca pelo número retorna o pedido do titular; número inexistente ou de outro usuário retorna "Solicitação não encontrada".
- CA05.3: o titular vê o histórico de mudanças de status do pedido.

### HU06 · RF07

Como operador, quero atualizar a situação dos pedidos do meu ponto para refletir o atendimento.

- CA06.1: o operador vê apenas os pedidos do ponto ao qual está vinculado.
- CA06.2: um pedido PENDENTE pode ser agendado para hoje ou uma data futura; um pedido AGENDADO pode ser concluído (RN07).
- CA06.3: ao concluir, os resíduos do pedido ficam DESCARTADOS (RN08); cada mudança aparece no histórico (RN09).

### HU07 · RF05 e RF07

Como cidadão, quero cancelar um pedido que não vou mais usar.

- CA07.1: o titular pode cancelar um pedido PENDENTE ou AGENDADO; a edição dos dados só é permitida enquanto o pedido estiver PENDENTE (RN07).
- CA07.2: ao cancelar, os resíduos voltam a ficar DISPONIVEIS (RN08); pedido concluído ou cancelado não pode ser cancelado de novo.

### HU08 · RF07 e RF08

Como administrador, quero gerenciar categorias, pontos e usuários para manter a operação organizada.

- CA08.1: apenas o perfil ADMIN cria, altera e exclui categorias e pontos (telas Categorias e Pontos de coleta) e cadastra operadores vinculados a um ponto pela rota de administração da API (POST /reciclo/usuario/admin).
- CA08.2: ao inativar um ponto, ele deixa de ser oferecido para novos pedidos.
- CA08.3: categorias e pontos em uso não podem ser excluídos (chaves estrangeiras do banco).

## 3 Regras de negócio e decisões

| Regra | Comportamento |
|---|---|
| RN01 | E-mail único e senha de 8 caracteres a 72 bytes. |
| RN02 | Armazenamento da senha como hash BCrypt. |
| RN03 | Quantidade e peso maiores que zero. |
| RN04 | Ponto ativo e data de agendamento no presente ou no futuro. |
| RN05 | Endereço obrigatório na modalidade COLETA. |
| RN06 | Resíduos próprios, disponíveis e sem repetição. |
| RN07 | Um pedido PENDENTE pode ser agendado ou cancelado. Um pedido AGENDADO pode ser concluído ou cancelado. |
| RN08 | A conclusão marca os resíduos como descartados e o cancelamento os devolve ao estado disponível. |
| RN09 | O histórico registra cada mudança de status. |


O backend obtém o usuário autenticado do contexto da requisição HTTP Basic. Na abertura, o serviço verifica o perfil CIDADAO, a atividade do ponto, a modalidade, o endereço de COLETA, a data e cada resíduo selecionado; IDs repetidos ou pertencentes a outro usuário são rejeitados. A criação de `Solicitacao` e de `ItemSolicitacao` ocorre dentro de uma transação. Restrições e gatilhos SQL complementam a validação; se uma gravação falhar, a transação é revertida.

A edição de dados do pedido exige estado PENDENTE. O cancelamento é permitido nos estados PENDENTE ou AGENDADA a quem tem acesso ao pedido; operador só acessa pedidos de seu ponto e administrador tem escopo de gestão. O fluxo de status adotado é PENDENTE → AGENDADA → CONCLUIDA, com possibilidade de CANCELADA antes da conclusão. Solicitações concluídas e canceladas não voltam aos estados anteriores. A conclusão marca os resíduos como DESCARTADO e o cancelamento libera seus itens quando os gatilhos estão instalados.

O acompanhamento do cidadão carrega solicitações filtradas pelo titular, insere as entidades em `ArvoreSolicitacao` e as lê por ID crescente ou busca exata. O sistema usa `SolicitacaoResponse` para a interface; `vw_acompanhamento` é um recurso SQL independente, não a fonte dessa consulta JPA.

## 4 Diagramas UML

As figuras seguintes mostram as ações por perfil e o fluxo de solicitação, incluindo uma alternativa de rejeição. O modelo de classes representa as entidades persistidas. No pacote de demonstração, a API Spring Boot é iniciada localmente pelo aplicativo; a porta é escolhida automaticamente pelo `DesktopLauncher`.

![Figura 1 — Casos de uso e perfis do Re-Ciclo.](uml/01_casos_de_uso.png)

![Figura 2 — Atividades da solicitação de descarte.](uml/02_atividades.png)

![Figura 3 — Sequência da abertura de solicitação.](uml/03_sequencia.png)

![Figura 4 — Classes de domínio e relacionamentos.](uml/04_classes.png)
