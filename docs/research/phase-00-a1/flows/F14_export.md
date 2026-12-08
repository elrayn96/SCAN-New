# F14 — Configuração e exportação de documentos

## Evidência externa

Genius Scan documenta PDF multipágina; Word ilustra exportação móvel. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S006 · Managing Multi-Page Documents | Genius Scan](https://help.geniusscan.com/document-management/managing-multi-page-documents) · [S084 · Save a PDF of your file on your mobile device | Microsoft Support](https://support.microsoft.com/en-us/word/save-a-pdf-of-your-file-on-your-mobile-device)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Concluir edição inicia o percurso de configuração e exportação de documentos a partir da interface indicada. |
| Sequência e resultados | Concluir edição → Exportar → formato e Tamanho → prévia → guardar ou partilhar. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Formato e Tamanho no painel inicial; 5 níveis com estimativa aproximada ou intervalo; papel, margens, marca e paginação avançados |
| Alternativas, interrupção, cancelamento e erros | Nome duplicado → Renomear ou Substituir com confirmação; falha de armazenamento preserva rascunho; bloquear prévia enganadora |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Validar dimensões físicas, estimativa versus bytes reais, autenticação do PDF e marca/paginação por página |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f14-01"></a>

- **F14-01** Nome automático.

<a id="f14-02"></a>

- **F14-02** Renomeação.

<a id="f14-03"></a>

- **F14-03** Validação do nome.

<a id="f14-04"></a>

- **F14-04** Tratamento de nomes duplicados.

<a id="f14-05"></a>

- **F14-05** PDF.

<a id="f14-06"></a>

- **F14-06** JPEG.

<a id="f14-07"></a>

- **F14-07** PNG.

<a id="f14-08"></a>

- **F14-08** WebP.

<a id="f14-09"></a>

- **F14-09** Exportação individual de imagens.

<a id="f14-10"></a>

- **F14-10** Exportação de imagens num ZIP.

<a id="f14-11"></a>

- **F14-11** Dimensão automática.

<a id="f14-12"></a>

- **F14-12** A4.

<a id="f14-13"></a>

- **F14-13** A5.

<a id="f14-14"></a>

- **F14-14** Letter.

<a id="f14-15"></a>

- **F14-15** Dimensões físicas de documentos de identificação.

<a id="f14-16"></a>

- **F14-16** Orientação automática, vertical e horizontal.

<a id="f14-17"></a>

- **F14-17** Margens.

<a id="f14-18"></a>

- **F14-18** Preservação de proporções.

<a id="f14-19"></a>

- **F14-19** Pré-visualização das dimensões finais.

<a id="f14-20"></a>

- **F14-20** Páginas com dimensões diferentes.

<a id="f14-21"></a>

- **F14-21** Palavra-passe.

<a id="f14-22"></a>

- **F14-22** Marca de água.

<a id="f14-23"></a>

- **F14-23** Paginação.

<a id="f14-24"></a>

- **F14-24** Partilha.

<a id="f14-25"></a>

- **F14-25** Impressão.

<a id="f14-26"></a>

- **F14-26** A interface deverá utilizar o termo Tamanho, em vez de Compressão.

<a id="f14-27"></a>

- **F14-27** Muito pequeno.

<a id="f14-28"></a>

- **F14-28** Pequeno.

<a id="f14-29"></a>

- **F14-29** Médio.

<a id="f14-30"></a>

- **F14-30** Grande.

<a id="f14-31"></a>

- **F14-31** Muito grande.

<a id="f14-32"></a>

- **F14-32** Cada nível deverá apresentar uma estimativa do tamanho final.

<a id="f14-33"></a>

- **F14-33** Investigar como apresentar estimativas sem transmitir uma falsa garantia de precisão.

<a id="f14-34"></a>

- **F14-34** A marca de água deverá suportar texto ou imagem, posição, rotação, dimensão, cor, transparência e selecção de páginas.

<a id="f14-35"></a>

- **F14-35** A paginação deverá suportar diferentes formatos, posições, número inicial personalizado e exclusão de páginas específicas.
