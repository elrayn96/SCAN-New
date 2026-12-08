# F05 — Digitalização contínua

## Evidência externa

Genius Scan documenta Batch e edição rápida da última página. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S006 · Managing Multi-Page Documents | Genius Scan](https://help.geniusscan.com/document-management/managing-multi-page-documents) · [S008 · Quick edit actions | Genius Scan](https://help.geniusscan.com/getting-started/quick-start-guide/quick-edit-actions)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Confirmar recortes 1 e 2 inicia o percurso de digitalização contínua a partir da interface indicada. |
| Sequência e resultados | Confirmar recortes 1 e 2 → escolher modo → capturar → rever pilha → Concluir. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Escolha depois da segunda confirmação; chip Contínuo junto ao contador; tocar no chip muda para confirmação individual |
| Alternativas, interrupção, cancelamento e erros | Contorno instável → revisão manual nessa página; deduplicação por intervalo e mudança de enquadramento; aviso antes de descartar |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Não limitar páginas por política; medir armazenamento e retoma entre capturas; testar falsos duplicados semelhantes |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f05-01"></a>

- **F05-01** A SCAN - New deverá apresentar a confirmação do recorte nas duas primeiras capturas.

<a id="f05-02"></a>

- **F05-02** Após a segunda captura, deverá oferecer a possibilidade de continuar com confirmação individual ou activar digitalização contínua.

<a id="f05-03"></a>

- **F05-03** Como apresentar esta escolha.

<a id="f05-04"></a>

- **F05-04** Como indicar que a digitalização contínua está activa.

<a id="f05-05"></a>

- **F05-05** Como regressar ao modo individual.

<a id="f05-06"></a>

- **F05-06** Como terminar a sessão.

<a id="f05-07"></a>

- **F05-07** Como adicionar páginas posteriormente.

<a id="f05-08"></a>

- **F05-08** Como impedir capturas repetidas.

<a id="f05-09"></a>

- **F05-09** Como tratar erros de detecção durante uma sessão contínua.

<a id="f05-10"></a>

- **F05-10** Não impor um limite arbitrário de páginas.
