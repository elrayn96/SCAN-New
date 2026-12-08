# F01 — Inicialização e navegação

## Evidência externa

Navegação Material e Voltar preditivo. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S102 · material-components-android/docs/components/BottomSheet.md at master · material-components/material-components-android · GitHub](https://github.com/material-components/material-components-android/blob/master/docs/components/BottomSheet.md) · [S105 · Predictive back design  |  Mobile  |  Android Developers](https://developer.android.com/design/ui/mobile/guides/patterns/predictive-back?authuser=39)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Abrir a app; mostrar Início com biblioteca local; abrir ajuda opcional a partir de Definições inicia o percurso de inicialização e navegação a partir da interface indicada. |
| Sequência e resultados | Abrir a app; mostrar Início com biblioteca local; abrir ajuda opcional a partir de Definições. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Barra baixa com quatro destinos e Criar ao centro; tutorial por tarefa, opção Ignorar sempre visível |
| Alternativas, interrupção, cancelamento e erros | Permissão só ao iniciar operação; manter aba, posição e rascunho após rotação ou morte do processo |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Fechar modal → voltar na aba → sair pela navegação do sistema; testar gesto e três botões |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f01-01"></a>

- **F01-01** Primeira abertura.

<a id="f01-02"></a>

- **F01-02** Splash screen.

<a id="f01-03"></a>

- **F01-03** Inicialização offline.

<a id="f01-04"></a>

- **F01-04** Pedido contextual de permissões.

<a id="f01-05"></a>

- **F01-05** Tutorial inicial interactivo.

<a id="f01-06"></a>

- **F01-06** Tutorial ignorado ou interrompido.

<a id="f01-07"></a>

- **F01-07** Repetição de tutoriais.

<a id="f01-08"></a>

- **F01-08** Navegação inferior flutuante.

<a id="f01-09"></a>

- **F01-09** Preservação do estado de cada aba.

<a id="f01-10"></a>

- **F01-10** Botão central expansível.

<a id="f01-11"></a>

- **F01-11** Configuração do ecrã inicial.

<a id="f01-12"></a>

- **F01-12** Navegação por gestos.

<a id="f01-13"></a>

- **F01-13** Botão Voltar do Android.

<a id="f01-14"></a>

- **F01-14** Alteração da orientação.

<a id="f01-15"></a>

- **F01-15** Recuperação após encerramento inesperado.

<a id="f01-16"></a>

- **F01-16** Início.

<a id="f01-17"></a>

- **F01-17** Ficheiros.

<a id="f01-18"></a>

- **F01-18** Criar (+).

<a id="f01-19"></a>

- **F01-19** Actividade.

<a id="f01-20"></a>

- **F01-20** Definições.

<a id="f01-21"></a>

- **F01-21** Investigar como melhorar esta estrutura sem aumentar desnecessariamente a complexidade.
