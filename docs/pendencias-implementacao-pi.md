# Re-Ciclo — Pendências de implementação do P.I.

Registrado em 03/12/2026 a partir da revisão do código e do enunciado geral do Projeto Integrador. Esta lista guarda os quatro trabalhos de implementação escolhidos para continuar o projeto.

## 1. Árvore no acompanhamento

- [x] Consultar no banco os pedidos do cidadão e carregar os resultados em uma árvore AVL implementada em Java e indexada pelo número do pedido.
- [x] Usar a árvore no `SolicitacaoService` para listar os pedidos e buscar um pedido pelo número. Disponibilizar a busca na tela de acompanhamento.
- [x] Verificar com repositório simulado que a lista contém apenas pedidos do cidadão e que a busca encontra um pedido próprio e trata como ausente um pedido inexistente ou de outro cidadão.
- [ ] Demonstrar a busca com JavaFX e PostgreSQL e atualizar o relatório de Estrutura de Dados II para descrever a AVL implementada.

## 2. Validação e reserva na abertura do pedido

- [x] Validar na API se o ponto está ativo, se a data informada é válida, se uma coleta tem endereço e se há pelo menos um resíduo disponível do próprio cidadão. Reaproveitar a verificação de dono existente.
- [x] Gravar o pedido, os itens e a reserva dos resíduos na mesma transação. A trigger no Supabase bloqueia a linha do resíduo para impedir uma segunda reserva simultânea.
- [ ] Demonstrar uma abertura válida e uma rejeição de reserva concorrente usando duas conexões.

## 3. Operador por ponto de coleta

- [x] Vincular a conta do operador a um ponto de coleta no banco e permitir configurar esse vínculo pelas rotas administrativas de usuários.
- [x] Limitar no backend a lista, o detalhe e a edição do operador aos pedidos do ponto vinculado.
- [x] Verificar com repositório simulado que um operador acessa pedidos do próprio ponto e recebe uma rejeição ao tentar acessar os de outro ponto.
- [ ] Demonstrar o fluxo com contas de operador e pontos de teste no Supabase.

## 4. Agendamento, conclusão, cancelamento e histórico

- [x] Adicionar ações na API e no JavaFX para agendar, concluir e cancelar. Implementar o fluxo `PENDENTE → AGENDADA → CONCLUIDA`, com cancelamento antes da conclusão. Usar cancelamento no lugar da exclusão pela tela.
- [x] Gravar o histórico e atualizar os resíduos na mesma transação. Concluir marca os resíduos como descartados e cancelar libera os resíduos reservados.
- [x] Verificar no backend com Supabase as transições, o histórico, as permissões e o reaproveitamento do resíduo após cancelamento.
- [x] Verificar em uma janela JavaFX os botões por perfil, as três ações HTTP e a atualização da situação e do histórico, com servidor de teste local.
- [ ] Demonstrar o fluxo completo do JavaFX até o Supabase em uma única execução.

## Referências

- Enunciado geral do P.I. — `PI2026-2 ENG4-T1.pdf`, páginas 2 a 4.
- Relatório Técnico de Estrutura de Dados II do Re-Ciclo, seção 2.
- Relatório de Banco de Dados II do Grupo 04, regras RN04 a RN09.
