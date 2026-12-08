# F06 — Documentos de identificação e livros

## Evidência externa

vFlat documenta captura dupla e correcção de curvatura. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S014 · PDF Scanner | vFlat Scan](https://www.vflat.com/en) · [S016 · From a curved book photo to a flat scan](https://vflat.com/en/blog/how-vflat-flattens-a-curved-page)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Modo ID inicia o percurso de documentos de identificação e livros a partir da interface indicada. |
| Sequência e resultados | Modo ID → Frente → escolher Verso ou Só frente → pré-visualizar A4; Livro → capturar abertura → rever duas páginas. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Rótulo Frente/Verso acima do guia; APROVAR escala física na composição; Livro com divisor ajustável e Inverter ordem |
| Alternativas, interrupção, cancelamento e erros | Se falhar a separação, guardar captura e abrir ajuste; dimensões reais exigem perfil conhecido ou calibração; remover dedos fica futuro |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Validar ordem direita–esquerda, documentos fora do perfil e precisão com régua após impressão |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f06-01"></a>

- **F06-01** Guias de enquadramento.

<a id="f06-02"></a>

- **F06-02** Captura da frente e verso.

<a id="f06-03"></a>

- **F06-03** Possibilidade de digitalizar apenas um lado.

<a id="f06-04"></a>

- **F06-04** Organização de ambos os lados numa única folha A4.

<a id="f06-05"></a>

- **F06-05** Preservação das dimensões físicas reais.

<a id="f06-06"></a>

- **F06-06** Pré-visualização da composição.

<a id="f06-07"></a>

- **F06-07** Captura de livros abertos.

  **Confirmada por documentação oficial.** vFlat apresenta a captura de um livro aberto. [S016 · From a curved book photo to a flat scan](https://vflat.com/en/blog/how-vflat-flattens-a-curved-page) · [S149 · vFlat Scan - PDF Scanner, OCR - Apps on Google Play](https://play.google.com/store/apps/details/?hl=en_US&id=com.voyagerx.scanner)

<a id="f06-08"></a>

- **F06-08** Separação de duas páginas.

  **Confirmada por documentação oficial.** O fornecedor vFlat documenta a digitalização de duas páginas de uma vez. [S014 · PDF Scanner | vFlat Scan](https://www.vflat.com/en)

<a id="f06-09"></a>

- **F06-09** Correcção de curvatura.

  **Confirmada por documentação oficial.** O fornecedor descreve aplanamento após a captura; a demonstração 3D é ilustrativa. [S016 · From a curved book photo to a flat scan](https://vflat.com/en/blog/how-vflat-flattens-a-curved-page)

<a id="f06-10"></a>

- **F06-10** Correcção de perspectiva.

<a id="f06-11"></a>

- **F06-11** Alteração da ordem das páginas.

<a id="f06-12"></a>

- **F06-12** A remoção automática de dedos deverá ser investigada como funcionalidade futura, não como requisito obrigatório da primeira versão.
