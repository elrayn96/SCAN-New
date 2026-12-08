# F10 — Editor de documentos

## Evidência externa

Foxit, Xodo e PDFgear documentam gestão de páginas. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S039 · Foxit PDF Editor Mobile 2025.5: Organize PDF Pages](https://help.foxit.com/manuals/pdf-editor/mobile/en_us/2025.5.0/Organize_PDF_Pages.html) · [S143 · How to Use Xodo PDF Reader and Editor Mobile App (2026 Guide)](https://xodo.com/blog/how-to-use-xodo-pdf-reader-and-editor-mobile-app) · [S141 · How to Edit a PDF on Android for Free](https://www.pdfgear.com/pdf-editor-reader/how-to-edit-a-pdf-on-android.htm)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Abrir documento inicia o percurso de editor de documentos a partir da interface indicada. |
| Sequência e resultados | Abrir documento → Editar → Páginas → seleccionar ou arrastar → Guardar. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Grelha virtualizada; barra baixa contextual; arrastar ou Mover para posição; Guardar como novo e Substituir com nomes explícitos |
| Alternativas, interrupção, cancelamento e erros | Desfazer unificado; Voltar oferece manter rascunho; falha em escrita preserva origem; páginas mistas mantêm dimensão |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Validar links, caixas da página, marcadores, formulários e assinaturas após transformação |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f10-01"></a>

- **F10-01** Visualização de páginas.

<a id="f10-02"></a>

- **F10-02** Miniaturas.

<a id="f10-03"></a>

- **F10-03** Navegação horizontal.

<a id="f10-04"></a>

- **F10-04** Visualização contínua.

<a id="f10-05"></a>

- **F10-05** Selecção múltipla.

<a id="f10-06"></a>

- **F10-06** Reordenação por arrastamento.

  **Confirmada por documentação oficial.** Guia PDFgear Android documenta arrastar miniaturas para ordenar. [S141 · How to Edit a PDF on Android for Free](https://www.pdfgear.com/pdf-editor-reader/how-to-edit-a-pdf-on-android.htm)

<a id="f10-07"></a>

- **F10-07** Eliminação de páginas.

<a id="f10-08"></a>

- **F10-08** Duplicação.

<a id="f10-09"></a>

- **F10-09** Substituição.

<a id="f10-10"></a>

- **F10-10** Inserção.

<a id="f10-11"></a>

- **F10-11** Adição de páginas em branco.

  **Confirmada por documentação oficial.** Foxit Mobile 2025.5 documenta inserção de páginas em branco para subscritores. [S039 · Foxit PDF Editor Mobile 2025.5: Organize PDF Pages](https://help.foxit.com/manuals/pdf-editor/mobile/en_us/2025.5.0/Organize_PDF_Pages.html)

<a id="f10-12"></a>

- **F10-12** Inversão da ordem.

<a id="f10-13"></a>

- **F10-13** Divisão de documentos.

<a id="f10-14"></a>

- **F10-14** Extracção de páginas seleccionadas.

<a id="f10-15"></a>

- **F10-15** Junção de documentos.

<a id="f10-16"></a>

- **F10-16** Mistura de páginas de diferentes dimensões.

<a id="f10-17"></a>

- **F10-17** Desfazer e refazer através de um histórico unificado.

<a id="f10-18"></a>

- **F10-18** Guardar como novo documento.

<a id="f10-19"></a>

- **F10-19** Substituir documento existente.

<a id="f10-20"></a>

- **F10-20** Recuperação de alterações não guardadas.
