# F09 — Importação

## Evidência externa

Word Android documenta exportação PDF; Foxit documenta inserir PDF e imagem. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S084 · Save a PDF of your file on your mobile device | Microsoft Support](https://support.microsoft.com/en-us/word/save-a-pdf-of-your-file-on-your-mobile-device) · [S039 · Foxit PDF Editor Mobile 2025.5: Organize PDF Pages](https://help.foxit.com/manuals/pdf-editor/mobile/en_us/2025.5.0/Organize_PDF_Pages.html)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Criar inicia o percurso de importação a partir da interface indicada. |
| Sequência e resultados | Criar → importar → selector Android → confirmar ordem → rever páginas. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Separar imagem e PDF com selecção múltipla; entrada também por Partilhar e Abrir com; palavra-passe em diálogo por ficheiro |
| Alternativas, interrupção, cancelamento e erros | Conservar páginas já importadas, listar falhas e permitir repetir; pedir confirmação antes de rasterizar elementos nativos |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Testar fornecedores offline, SAF, HEIC por dispositivo, PDFs protegidos e concessões revogadas; recuperação só para ficheiro próprio quando houver chave válida |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f09-01"></a>

- **F09-01** Importação de uma ou várias imagens.

<a id="f09-02"></a>

- **F09-02** JPEG, PNG, WebP e HEIC, quando suportado.

<a id="f09-03"></a>

- **F09-03** Importação de vários PDFs.

<a id="f09-04"></a>

- **F09-04** Importação de PDFs protegidos.

<a id="f09-05"></a>

- **F09-05** Pedido de palavra-passe.

<a id="f09-06"></a>

- **F09-06** Tratamento de restrições e mecanismos de recuperação autorizados.

<a id="f09-07"></a>

- **F09-07** Importação através do menu Partilhar do Android.

<a id="f09-08"></a>

- **F09-08** Abertura de PDFs provenientes de outras aplicações.

<a id="f09-09"></a>

- **F09-09** Combinação de imagens, PDFs e capturas da câmara.

<a id="f09-10"></a>

- **F09-10** Detecção automática de margens em imagens importadas.

<a id="f09-11"></a>

- **F09-11** Gestão de erros de importação.

<a id="f09-12"></a>

- **F09-12** Importação de ficheiros grandes.

<a id="f09-13"></a>

- **F09-13** Importação parcialmente concluída.

<a id="f09-14"></a>

- **F09-14** Preservar texto nativo, formulários, hiperligações, marcadores e gráficos vectoriais sempre que a operação tecnicamente o permitir.

<a id="f09-15"></a>

- **F09-15** Investigar como informar o utilizador quando determinada edição exigir rasterização ou afectar elementos existentes.
