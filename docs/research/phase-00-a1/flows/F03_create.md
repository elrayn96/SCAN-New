# F03 — Menu de criação

## Evidência externa

Bottom sheet modal documentada pelo Material. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S102 · material-components-android/docs/components/BottomSheet.md at master · material-components/material-components-android · GitHub](https://github.com/material-components/material-components-android/blob/master/docs/components/BottomSheet.md)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Criar inicia o percurso de menu de criação a partir da interface indicada. |
| Sequência e resultados | Criar → escolher Digitalizar, Importar imagens, Importar PDFs, Criar documento vazio ou Juntar documentos. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Cinco linhas com ícone e rótulo a partir do fundo; Digitalizar primeiro; alternativa grelha para ecrãs largos |
| Alternativas, interrupção, cancelamento e erros | Voltar ou tocar fora fecha o menu e repõe foco em Criar; permissões no destino, nunca no menu |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Comparar alcance, 2 toques e leitura por ordem; validar conflito com navegação por gestos |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f03-01"></a>

- **F03-01** Digitalizar.

<a id="f03-02"></a>

- **F03-02** Importar imagens.

<a id="f03-03"></a>

- **F03-03** Importar PDFs.

<a id="f03-04"></a>

- **F03-04** Criar documento vazio.

<a id="f03-05"></a>

- **F03-05** Juntar documentos.

<a id="f03-06"></a>

- **F03-06** Bottom sheets.

<a id="f03-07"></a>

- **F03-07** Menus flutuantes.

<a id="f03-08"></a>

- **F03-08** Botões expansíveis.

<a id="f03-09"></a>

- **F03-09** Menus radiais.

<a id="f03-10"></a>

- **F03-10** Grelhas de acções.

<a id="f03-11"></a>

- **F03-11** Menus de ecrã inteiro.

<a id="f03-12"></a>

- **F03-12** Determinar o padrão mais adequado para utilização com uma mão.
