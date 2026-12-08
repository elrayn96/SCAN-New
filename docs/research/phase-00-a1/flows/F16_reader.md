# F16 — Leitor de documentos

## Evidência externa

Acrobat Android Classic documenta ferramentas de leitura; Xodo mostra organização visual. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S037 · Work with PDFs (Classic experience) — Acrobat for Android Help](https://www.adobe.com/devnet-docs/acrobat/android/en/workingwithpdf.html) · [S143 · How to Use Xodo PDF Reader and Editor Mobile App (2026 Guide)](https://xodo.com/blog/how-to-use-xodo-pdf-reader-and-editor-mobile-app)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Abrir PDF inicia o percurso de leitor de documentos a partir da interface indicada. |
| Sequência e resultados | Abrir PDF → retomar página → tocar para ferramentas → pesquisar ou abrir miniaturas. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Pesquisa e acções no topo; navegação de página em baixo; Editar com entrada explícita; alternar eixo no menu |
| Alternativas, interrupção, cancelamento e erros | Voltar fecha busca ou miniaturas antes de sair; PDF protegido pede segredo; falha de render oferece reabrir mantendo posição |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Texto nativo acessível e conteúdo digitalizado com alternativa OCR; testar zoom sem conflito com paginação |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f16-01"></a>

- **F16-01** Leitura vertical contínua.

<a id="f16-02"></a>

- **F16-02** Leitura horizontal.

<a id="f16-03"></a>

- **F16-03** Zoom.

<a id="f16-04"></a>

- **F16-04** Pesquisa de texto.

<a id="f16-05"></a>

- **F16-05** Selecção e cópia.

<a id="f16-06"></a>

- **F16-06** Marcadores.

<a id="f16-07"></a>

- **F16-07** Navegação directa para uma página.

<a id="f16-08"></a>

- **F16-08** Miniaturas.

<a id="f16-09"></a>

- **F16-09** Recuperação da última página consultada.

<a id="f16-10"></a>

- **F16-10** Ecrã inteiro.

<a id="f16-11"></a>

- **F16-11** Ocultação automática das ferramentas.

<a id="f16-12"></a>

- **F16-12** Rotação.

<a id="f16-13"></a>

- **F16-13** Impressão.

<a id="f16-14"></a>

- **F16-14** Partilha.

<a id="f16-15"></a>

- **F16-15** Entrada no modo de edição.

<a id="f16-16"></a>

- **F16-16** Reconfiguração do tamanho do documento.

<a id="f16-17"></a>

- **F16-17** Abertura de documentos protegidos.
