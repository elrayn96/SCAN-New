# F17 — Actividade e tarefas

## Evidência externa

Telegram documentou lista e pausa individual/global em 2022; WorkManager documenta trabalho persistente. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S029 · Download Manager, New Attachment Menu, Live Streaming With Other Apps and More](https://telegram.org/blog/downloads-attachments-streaming/id?setln=en) · [S159 · Task scheduling  |  Background work  |  Android Developers](https://developer.android.com/develop/background-work/background-tasks/persistent?gclsrc=aw.ds)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Iniciar tarefa inicia o percurso de actividade e tarefas a partir da interface indicada. |
| Sequência e resultados | Iniciar tarefa → Actividade → inspeccionar progresso → Pausar, Retomar, Cancelar ou Repetir quando aplicável. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Linhas de tarefa com estado e contadores reais; progresso indeterminado quando não há total; painel de detalhe por toque |
| Alternativas, interrupção, cancelamento e erros | Retoma pelo último checkpoint validado; falha de espaço permite libertar armazenamento e repetir; Voltar deixa a tarefa em execução |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Medir fila de CPU, transferências e memória; reserva de disco, idempotência e recuperação após morte |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f17-01"></a>

- **F17-01** Geração de PDFs em segundo plano.

<a id="f17-02"></a>

- **F17-02** OCR.

<a id="f17-03"></a>

- **F17-03** Exportação.

<a id="f17-04"></a>

- **F17-04** Importação.

<a id="f17-05"></a>

- **F17-05** Download de actualizações.

<a id="f17-06"></a>

- **F17-06** Progresso real.

<a id="f17-07"></a>

- **F17-07** Progresso indeterminado.

<a id="f17-08"></a>

- **F17-08** Pausa.

  **Confirmada por documentação oficial.** Telegram documentou pausa individual e global em 2022; build actual por confirmar. [S029 · Download Manager, New Attachment Menu, Live Streaming With Other Apps and More](https://telegram.org/blog/downloads-attachments-streaming/id?setln=en)

<a id="f17-09"></a>

- **F17-09** Retomada.

  **Confirmada por documentação oficial.** Telegram documentou retoma individual e global em 2022; build actual por confirmar. [S029 · Download Manager, New Attachment Menu, Live Streaming With Other Apps and More](https://telegram.org/blog/downloads-attachments-streaming/id?setln=en)

<a id="f17-10"></a>

- **F17-10** Cancelamento.

<a id="f17-11"></a>

- **F17-11** Repetição de operações falhadas.

<a id="f17-12"></a>

- **F17-12** Notificações.

<a id="f17-13"></a>

- **F17-13** Continuação de outras operações enquanto existem tarefas em execução.

<a id="f17-14"></a>

- **F17-14** Recuperação após encerramento da aplicação.

<a id="f17-15"></a>

- **F17-15** Falta de armazenamento.

<a id="f17-16"></a>

- **F17-16** Gestão de memória.

<a id="f17-17"></a>

- **F17-17** Processamento incremental.

<a id="f17-18"></a>

- **F17-18** Libertação segura de recursos.

<a id="f17-19"></a>

- **F17-19** Investigar como o Telegram e gestores de downloads apresentam operações concorrentes.

<a id="f17-20"></a>

- **F17-20** Não eliminar partes essenciais de um rascunho antes de existir um resultado intermédio validado e recuperável.
