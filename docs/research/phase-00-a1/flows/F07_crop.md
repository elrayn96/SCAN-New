# F07 — Editor de recorte

## Evidência externa

Adobe Scan e OpenScan servem de referência documental para recorte. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964) · [S012 · GitHub - ethereal-developers/OpenScan: Document Scanner that protects your privacy · GitHub](https://github.com/ethereal-developers/OpenScan)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Rever captura inicia o percurso de editor de recorte a partir da interface indicada. |
| Sequência e resultados | Rever captura → mover canto ou margem → verificar perspectiva → Confirmar. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Quatro alças ampliadas; lupa fora do dedo; rodar 90° visível; rotação livre, espelhar e reposição agrupados |
| Alternativas, interrupção, cancelamento e erros | Um dedo sobre alça ajusta; dois dedos fazem zoom; fora da alça move vista quando ampliada; Voltar preserva recorte confirmado |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Acções acessíveis para mover alça ou margem por passos; marcar polígono inviável antes de confirmar |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f07-01"></a>

- **F07-01** Quatro pontos de controlo nos cantos.

  **Confirmada por documentação oficial.** Adobe documenta puxadores de recorte e pontos nos cantos. [S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964)

<a id="f07-02"></a>

- **F07-02** Ajuste independente das margens.

<a id="f07-03"></a>

- **F07-03** Movimentação de uma margem completa.

<a id="f07-04"></a>

- **F07-04** Ampliação localizada durante o ajuste.

<a id="f07-05"></a>

- **F07-05** Zoom e deslocamento da imagem.

<a id="f07-06"></a>

- **F07-06** Detecção automática novamente.

  **Confirmada por documentação oficial.** No recorte, Auto-Detect recalcula os limites. [S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964)

<a id="f07-07"></a>

- **F07-07** Reposição da imagem completa.

<a id="f07-08"></a>

- **F07-08** Correcção de perspectiva.

<a id="f07-09"></a>

- **F07-09** Rotação de 90, 180 e 270 graus.

<a id="f07-10"></a>

- **F07-10** Rotação livre.

<a id="f07-11"></a>

- **F07-11** Slider de ajuste angular.

<a id="f07-12"></a>

- **F07-12** Pré-visualização em tempo real.

<a id="f07-13"></a>

- **F07-13** Espelhamento horizontal e vertical.

<a id="f07-14"></a>

- **F07-14** Confirmação.

<a id="f07-15"></a>

- **F07-15** Cancelamento.

<a id="f07-16"></a>

- **F07-16** Repetição da captura.

<a id="f07-17"></a>

- **F07-17** Desfazer e refazer.

<a id="f07-18"></a>

- **F07-18** Determinar como evitar conflitos entre os gestos de recorte, zoom e movimentação da imagem.
