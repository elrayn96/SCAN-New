# F11 — OCR

## Evidência externa

ML Kit distingue imagem de traços digitais; Tesseract fornece dados por idioma. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S041 · Text recognition v2: supported languages  |  ML Kit  |  Google for Developers](https://developers.google.com/ml-kit/vision/text-recognition/v2/languages) · [S042 · Recognizing digital ink with ML Kit on Android  |  Google for Developers](https://developers.google.com/ml-kit/vision/digital-ink-recognition/android) · [S088 · tessdoc/Data-Files-in-different-versions.md at main · tesseract-ocr/tessdoc · GitHub](https://github.com/tesseract-ocr/tessdoc/blob/main/Data-Files-in-different-versions.md?plain=1)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Editor inicia o percurso de ocr a partir da interface indicada. |
| Sequência e resultados | Editor → Reconhecer texto → escolher idioma ou automático → rever confiança → copiar ou exportar. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Tarefa em Actividade; resultado por página com texto e realce de confiança; acções TXT e PDF pesquisável |
| Alternativas, interrupção, cancelamento e erros | Auto com pelo menos 4 GB sujeito a disponibilidade; manual abaixo; pausa entre páginas; modelo ausente pede download contextual |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Comparar métricas por idioma e dispositivo; testar diacríticos, tabelas, manuscrito fotografado e mapeamento da camada de texto |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f11-01"></a>

- **F11-01** OCR automático em dispositivos com pelo menos 4 GB de RAM.

<a id="f11-02"></a>

- **F11-02** OCR manual em dispositivos com menos memória.

<a id="f11-03"></a>

- **F11-03** Reconhecimento de texto impresso.

<a id="f11-04"></a>

- **F11-04** Reconhecimento de texto manuscrito.

<a id="f11-05"></a>

- **F11-05** Detecção automática do idioma.

<a id="f11-06"></a>

- **F11-06** Selecção manual do idioma.

<a id="f11-07"></a>

- **F11-07** Visualização do texto reconhecido.

<a id="f11-08"></a>

- **F11-08** Correcção manual.

<a id="f11-09"></a>

- **F11-09** Cópia parcial ou integral.

<a id="f11-10"></a>

- **F11-10** Exportação para TXT.

<a id="f11-11"></a>

- **F11-11** Pesquisa pelo conteúdo.

<a id="f11-12"></a>

- **F11-12** Criação de camada de texto seleccionável no PDF.

<a id="f11-13"></a>

- **F11-13** Indicadores de progresso.

<a id="f11-14"></a>

- **F11-14** Pausa e cancelamento.

<a id="f11-15"></a>

- **F11-15** Tratamento de resultados de baixa confiança.

<a id="f11-16"></a>

- **F11-16** Português de Moçambique.

<a id="f11-17"></a>

- **F11-17** Português de Portugal.

<a id="f11-18"></a>

- **F11-18** Inglês.

<a id="f11-19"></a>

- **F11-19** Francês.

<a id="f11-20"></a>

- **F11-20** Changana.

<a id="f11-21"></a>

- **F11-21** Alemão.

<a id="f11-22"></a>

- **F11-22** Mandarim.

<a id="f11-23"></a>

- **F11-23** Espanhol.

<a id="f11-24"></a>

- **F11-24** Não confundir disponibilidade de traduções da interface com suporte efectivo de OCR.

<a id="f11-25"></a>

- **F11-25** Investigar separadamente a viabilidade de reconhecimento manuscrito offline para cada idioma.
