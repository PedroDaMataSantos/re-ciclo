## 7 Testes do fluxo principal

Os testes da interface foram executados em 05/12/2026, no Windows, com Java 21, JavaFX, API local iniciada pelo `DesktopLauncher` e PostgreSQL 18.3 no esquema `reciclo`. Foram usados dados fictícios. As capturas abaixo integram o relatório técnico.

| Teste e critério | Procedimento | Resultado observado |
|---|---|---|
| T01 – CA04.1, CA05.3, CA06.2 e CA06.3 | O cidadão pediu a ENTREGA de Monitor Demo no Ponto Demo. O administrador agendou para 06/12/2026 e concluiu o atendimento. | A solicitação nº 1 apareceu como CONCLUIDA, com transições PENDENTE → AGENDADA → CONCLUIDA no histórico. A conferência no banco registrou o resíduo como DESCARTADO. **Aprovado.** |
| T02 – CA04.2 e CA04.4 | O cidadão selecionou COLETA, Ponto Demo, Monitor Demo e 06/12/2026; enviou sem preencher o endereço. | O formulário permaneceu aberto e exibiu “Informe o endereço da coleta.” A conferência no banco indicou zero solicitações antes e depois da tentativa nesse cenário. **Aprovado.** |

![Figura 5 - Pedido concluído e histórico na interface.](evidencias/interface/teste_sucesso.png)

![Figura 6 - Validação do endereço de coleta.](evidencias/interface/teste_rejeicao.png)

O relatório de Banco de Dados II apresenta testes complementares de SQL em PostgreSQL 16 local: um pedido criado em PENDENTE com um item e uma tentativa recusada em ponto inativo. Os testes T01 e T02 acima registram o fluxo pela interface.

## 7.1 Testes complementares da API

O relatório de Design de Software registra 46 de 46 casos de teste aprovados em 06/12/2026, com PostgreSQL 16 local e chamadas HTTP como cidadão, operador e administrador. Entre os cenários está o cancelamento de um pedido agendado (CA07.2), que passou a CANCELADA e liberou o resíduo. O quadro completo dos principais casos está no [PDF de Design de Software](../pdf/ReCiclo_Design_de_Software.pdf).
