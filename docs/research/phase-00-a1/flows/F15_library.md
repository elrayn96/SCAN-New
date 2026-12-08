# F15 — Biblioteca e gestão de ficheiros

## Evidência externa

Files by Google documenta menu, selecção e Move to; My Files descreve pressão longa; Explorer é Windows. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S018 · Move files to an existing folder in Internal storage - Files by Google Help](https://support.google.com/files/answer/9808833) · [S019 · Manage files on your Galaxy phone or tablet](https://www.samsung.com/us/support/answer/ANS10002531/?msockid=1bd6092129cb641e02641fe4284e65a0) · [S017 · Back up and restore data or files on your Galaxy phone or tablet](https://www.samsung.com/us/support/answer/ANS10002780/)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Ficheiros inicia o percurso de biblioteca e gestão de ficheiros a partir da interface indicada. |
| Sequência e resultados | Ficheiros → pasta real → seleccionar documentos → mover/copiar → escolher pasta → confirmar. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Breadcrumb com transbordo; busca nome/conteúdo; propriedades no menu; barra de lote em baixo |
| Alternativas, interrupção, cancelamento e erros | Permissão SAF perdida → pedir nova escolha; alterações externas → reconciliar na retoma e por acção Actualizar; preservar metadados de ficheiros ausentes até confirmar |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Hash para igualdade, revisão humana para semelhança; validar pasta externa, cartão SD e conflito de nomes |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f15-01"></a>

- **F15-01** Investigar padrões do Windows Explorer, Files by Google e outros gestores.

<a id="f15-02"></a>

- **F15-02** Pastas reais.

<a id="f15-03"></a>

- **F15-03** Criação de pastas.

<a id="f15-04"></a>

- **F15-04** Renomeação.

<a id="f15-05"></a>

- **F15-05** Movimentação.

  **Confirmada por documentação oficial.** Files by Google documenta selecção e Move to com destino. [S018 · Move files to an existing folder in Internal storage - Files by Google Help](https://support.google.com/files/answer/9808833)

<a id="f15-06"></a>

- **F15-06** Cópia.

<a id="f15-07"></a>

- **F15-07** Eliminação.

<a id="f15-08"></a>

- **F15-08** Navegação hierárquica.

<a id="f15-09"></a>

- **F15-09** Breadcrumbs.

<a id="f15-10"></a>

- **F15-10** Lista e grelha.

<a id="f15-11"></a>

- **F15-11** Miniaturas.

<a id="f15-12"></a>

- **F15-12** Favoritos.

<a id="f15-13"></a>

- **F15-13** Etiquetas.

<a id="f15-14"></a>

- **F15-14** Categorias.

<a id="f15-15"></a>

- **F15-15** Pesquisa por nome.

<a id="f15-16"></a>

- **F15-16** Pesquisa por conteúdo OCR.

<a id="f15-17"></a>

- **F15-17** Ordenação.

<a id="f15-18"></a>

- **F15-18** Selecção múltipla.

  **Confirmada por documentação oficial.** Files by Google documenta círculos por item para acrescentar à selecção. [S018 · Move files to an existing folder in Internal storage - Files by Google Help](https://support.google.com/files/answer/9808833)

<a id="f15-19"></a>

- **F15-19** Operações em lote.

<a id="f15-20"></a>

- **F15-20** Propriedades dos documentos.

<a id="f15-21"></a>

- **F15-21** Espaço ocupado.

<a id="f15-22"></a>

- **F15-22** Detecção de ficheiros exactamente iguais.

<a id="f15-23"></a>

- **F15-23** Detecção de documentos visualmente semelhantes.

<a id="f15-24"></a>

- **F15-24** Sincronização com alterações efectuadas por gestores de ficheiros externos.

<a id="f15-25"></a>

- **F15-25** Partilha de documentos.

<a id="f15-26"></a>

- **F15-26** Abertura com aplicações externas.
