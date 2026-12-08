# F04 — Câmara e digitalização

## Evidência externa

Drive documenta Auto/Manual; Adobe documenta captura e modos; OneDrive documenta tipos. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S138 · Scan documents with Google Drive - Android phone & tablet - Google Drive Help](https://support.google.com/drive/answer/3145835?co=GENIE.Platform%3DAndroid&hl=en&trk=article-ssr-frontend-pulse_little-text-block) · [S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964) · [S057 · Scan a whiteboard, document, business card, or photo in OneDrive for Android | Microsoft Support](https://support.microsoft.com/en-us/onedrive/scan-a-whiteboard-document-business-card-or-photo-in-onedrive-for-android) · [S098 · Image analysis  |  Android media  |  Android Developers](https://developer.android.com/media/camera/camerax/analyze)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Criar inicia o percurso de câmara e digitalização a partir da interface indicada. |
| Sequência e resultados | Criar → Digitalizar → enquadrar → capturar → validar recorte. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Captura e contador junto ao polegar; Auto/Manual acima do disparador; flash no topo; tipos numa faixa com botão Todos |
| Alternativas, interrupção, cancelamento e erros | Câmara indisponível → importar; luz insuficiente → mostrar sugestão sem bloquear manual; persistir a página antes de confirmar |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Exigir CAMERA só na entrada; exposição e foco separados; volume, vibração, som e avisos a validar em aparelhos |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f04-01"></a>

- **F04-01** Captura manual.

  **Confirmada por documentação oficial.** Drive alterna Manual/Auto; Adobe indica disparador como alternativa quando falta detecção. [S138 · Scan documents with Google Drive - Android phone & tablet - Google Drive Help](https://support.google.com/drive/answer/3145835?co=GENIE.Platform%3DAndroid&hl=en&trk=article-ssr-frontend-pulse_little-text-block) · [S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964)

<a id="f04-02"></a>

- **F04-02** Captura automática.

  **Confirmada por documentação oficial.** Drive e Adobe documentam o modo automático. Temporizador e sensibilidade estão por validar. [S138 · Scan documents with Google Drive - Android phone & tablet - Google Drive Help](https://support.google.com/drive/answer/3145835?co=GENIE.Platform%3DAndroid&hl=en&trk=article-ssr-frontend-pulse_little-text-block) · [S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964)

<a id="f04-03"></a>

- **F04-03** Contagem decrescente configurável.

<a id="f04-04"></a>

- **F04-04** Detecção automática de margens.

  **Confirmada por documentação oficial.** Drive mostra contorno azul; Adobe documenta detecção ao vivo com pontos nos cantos. [S138 · Scan documents with Google Drive - Android phone & tablet - Google Drive Help](https://support.google.com/drive/answer/3145835?co=GENIE.Platform%3DAndroid&hl=en&trk=article-ssr-frontend-pulse_little-text-block) · [S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964)

<a id="f04-05"></a>

- **F04-05** Detecção do tipo de documento.

<a id="f04-06"></a>

- **F04-06** Alteração manual do tipo.

<a id="f04-07"></a>

- **F04-07** Flash desligado, ligado, automático e iluminação contínua.

<a id="f04-08"></a>

- **F04-08** Zoom por pinça.

<a id="f04-09"></a>

- **F04-09** Foco por toque.

<a id="f04-10"></a>

- **F04-10** Ajuste de exposição.

<a id="f04-11"></a>

- **F04-11** Captura pelos botões de volume.

<a id="f04-12"></a>

- **F04-12** Vibração.

<a id="f04-13"></a>

- **F04-13** Som de captura.

<a id="f04-14"></a>

- **F04-14** Detecção de imagens desfocadas.

<a id="f04-15"></a>

- **F04-15** Avisos de pouca iluminação.

<a id="f04-16"></a>

- **F04-16** Instruções contextuais.

<a id="f04-17"></a>

- **F04-17** Detecção de capturas duplicadas.

<a id="f04-18"></a>

- **F04-18** Detecção de orientação.

<a id="f04-19"></a>

- **F04-19** Captura de documentos sobre superfícies da mesma cor.

<a id="f04-20"></a>

- **F04-20** Importação de imagens directamente durante a digitalização.

<a id="f04-21"></a>

- **F04-21** Pré-visualização das páginas capturadas.

  **Confirmada por documentação oficial.** Tocar na miniatura para ver ou editar. [S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964)

<a id="f04-22"></a>

- **F04-22** Repetição de uma captura.

  **Confirmada por documentação oficial.** Retake na revisão permite substituir a captura. [S138 · Scan documents with Google Drive - Android phone & tablet - Google Drive Help](https://support.google.com/drive/answer/3145835?co=GENIE.Platform%3DAndroid&hl=en&trk=article-ssr-frontend-pulse_little-text-block) · [S157 · Scan — Adobe Scan for Android](https://www.adobe.com/devnet-docs/adobescan/android/en/scan.html?msockid=30e4df23a38368b010aec9e8a2b06964)

<a id="f04-23"></a>

- **F04-23** Eliminação de uma captura.

  **Confirmada por documentação oficial.** Delete na revisão retira a página. [S138 · Scan documents with Google Drive - Android phone & tablet - Google Drive Help](https://support.google.com/drive/answer/3145835?co=GENIE.Platform%3DAndroid&hl=en&trk=article-ssr-frontend-pulse_little-text-block)

<a id="f04-24"></a>

- **F04-24** Encerramento da câmara.

<a id="f04-25"></a>

- **F04-25** Recuperação de uma sessão interrompida.

<a id="f04-26"></a>

- **F04-26** Documento geral.

<a id="f04-27"></a>

- **F04-27** Bilhete de identidade.

<a id="f04-28"></a>

- **F04-28** Carta de condução.

<a id="f04-29"></a>

- **F04-29** Passaporte.

<a id="f04-30"></a>

- **F04-30** Recibo.

<a id="f04-31"></a>

- **F04-31** Quadro branco.

<a id="f04-32"></a>

- **F04-32** Fotografia.

<a id="f04-33"></a>

- **F04-33** Cartão de visita.

<a id="f04-34"></a>

- **F04-34** Livro.

<a id="f04-35"></a>

- **F04-35** Investigar a localização ideal dos selectores de modo, controlos de flash, botão de captura, contador de páginas e opções secundárias.

<a id="f04-36"></a>

- **F04-36** A câmara frontal não faz parte dos requisitos iniciais.
