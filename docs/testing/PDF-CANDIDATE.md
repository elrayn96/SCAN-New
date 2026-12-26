# Candidato de finalização PDF · 0.1.0-alpha

Base confirmada pelo titular e pelo ZIP anterior: `34c807ec9db5cb864621a8351dc004953c151999`, branch `feat/phase-05-editor-import`, PR #14. As fases 05 e 06 continuam abertas. Os testes físicos abaixo estão pendentes.

## Implementação e limites

A câmara mantém o rascunho existente e entrega as páginas ao editor local. O editor dispõe de Importar (Imagens/PDF), de uma grelha de reordenação e de Finalizar. O Photo Picker fornece o fallback AndroidX para `ACTION_OPEN_DOCUMENT`. O PDF usa o selector Android directamente. Os dois editores ainda usam modelos de sessão distintos. Cancelar o destino mantém um rascunho no editor local. A campanha precisa de validar importação seguida de captura, continuidade de selecção e recriação de actividades.

O primeiro destino PDF é autorizado pelo SAF. Nas exportações seguintes a app tenta reutilizar a árvore autorizada e mostra as pastas consultadas. Em caso de conflito conhecido, sugere um nome numerado e exige novo toque em Guardar PDF. A criação usa uma entrada nova para proteger ficheiros existentes. A capacidade do volume SAF pode ser desconhecida. Versões de aspecto e tamanho foram acrescentadas ao editor local. Os cinco tamanhos limitam a dimensão de entrada a 1200, 1600, 2200, 3000 e 4096 px. O encoder do Android controla a representação interna, pelo que a redução de bytes depende da fonte.

O motor `PdfDocument` recebe uma página rectificada de cada vez com margem de 12 pt. A app verifica a contagem com `PdfRenderer` e compara os bytes no destino com a cópia temporária. Esta implementação cobre folhas de imagem e fotografia. A exportação de uma sessão com folha PDF é bloqueada antes da autorização de destino. `PdfRenderer` descodifica a prévia em bitmap, sem produção de páginas estruturais. Uma futura integração pode avaliar PDFBox-Android (Apache-2.0), importação de páginas, recursos partilhados, transformações, dimensões, licença transitiva, corpus de PDFs mistos, tamanho e desempenho antes de adoptar. Nenhuma dependência foi acrescentada.

A geração é operada pelo executor da actividade e preserva o rascunho. Recuperação de jobs após morte do processo, cancelamento a meio, notificações, indexação na biblioteca/recentes/actividade, controlo efectivo de memória e compatibilidade com fornecedores SAF que recusam apagar ficheiros falhados continuam pendentes. A capacidade real mostrada em Definições refere-se ao volume interno. Os ficheiros e actividades de demonstração preexistentes ainda precisam de migração. A janela de notificações mostra o estado vazio. A versão passou de `0.0.1-alpha` (1) para `0.1.0-alpha` (2).

## Matriz do mandato

| ID | Estado inicial | Alteração ou pendência | Verificação |
|---|---|---|---|
| S01 | Sessões CaptureSession e WorkDocument | Reutilizadas. Sessão única e migração de histórico entre modelos pendentes. | SessionTest, WorkDocumentTest; T01/T36 |
| S02 | Editor alterna recorte e prévia | Finalizar abre o destino após transferência da sessão. Histórico unificado ainda pendente. | T10/T11/T22 |
| S03 | Ferramentas misturadas | CropEditor separa acções e expõe seta de retorno. Reorder permanece no editor local. | CameraDeviceTest actualizado, T10 |
| S04 | Históricos de página e de documento | Histórico temporário de ordem no ecrã, uma confirmação no documento. Persistência entre ambos os modelos pendente. | WorkDocumentTest, T11/T17 |
| I01 | Selecção e pré-ordenação redundantes | WorkActivity abre Imagens/PDF e insere directamente no editor. Revisão completa da entrada Criar pendente. | T12/T14 |
| I02 | SAF multi-imagem | Photo Picker AndroidX e progresso existente. Entrada começa no editor local, com acesso à câmara. | T12/T13 |
| I03 | Picker PDF sem biblioteca real | Selector PDF directo. Biblioteca de importação e descoberta de pastas autorizadas pendentes. | T14 |
| I04 | Folhas referem PDF original e ordinal | Mantidas. Sessões com PDF ficam bloqueadas na exportação, composição nativa pendente. | T15/T16 |
| R01 | Lista em diálogo | Grelha de edição de ordem no WorkActivity, números abaixo das imagens. | T17 |
| R02 | Drag aplica após largar | Drag actualiza posições, com autoscroll, reposição ao cancelar e undo/redo; animação fluida por validar. | T17/T36 |
| R03 | Miniaturas inconsistentes | Grelha com proporções preservadas e alvo seleccionado. Componente partilhado e galeria horizontal por reformular. | T18 |
| C01 | Apresentação decimal | ScanActivity mostra 12/50 MP em classes nominais. Dimensões continuam no diagnóstico de JPEG. | ScanMathTest, T03 |
| C02 | Pesquisa prévia da câmara | Fontes abaixo e bancada C++ sintética. Corpus físico ainda pendente. | T03–T07 |
| C03 | Captura bloqueia duplicação e tem informação de foco | Regressão a validar. Sem mudança no pipeline de captura nesta revisão. | CameraDeviceTest, T04/T05/T08 |
| C04 | Auto-recorte com detecção nativa | Sem nova alteração algorítmica. Baixo contraste segue em aberto. | noise_bench, scan_bench, T06/T07 |
| C05 | Rotação existente | Acção restrita ao modo de revisão. | CameraDeviceTest, T19 |
| C06 | Oito perfis e ajustes | Reutilizados na escrita PDF. Desempenho e qualidade física pendentes. | ToneTest, tone_test, T20/T26 |
| C07 | Comparação e cartões existentes | Reformulação visual e botão Limpar pendentes. | T20/T21 |
| P01 | Cache LRU e previews adjacentes | Mantidos. Sem benchmark de cache/heap da app nem instrumentação nova. | T18/T36 |
| P02 | Progresso de importação existente | Acrescentado progresso por páginas na exportação. Cancelamento persistente e lifecycle pendentes. | T13/T27 |
| P03 | Interacções anteriores | Auditoria das 12 interacções pendente. | T35 |
| P04 | Pesquisa inline | Animação solicitada pendente. | T34 |
| P05 | Sessão contínua e arranque anteriores | Regressões por verificar. | T02/T09 |
| G01 | Sem destino de PDF | Árvore SAF persistente, navegação e criação de pastas, validação, alternativa numerada. Autorização inicial e redireccionamento se grant ausente. | T22/T23/T28 |
| G02 | Sem opções PDF reais | Quatro formatos, três orientações, cinco limites de imagem, margem de 12 pt. | ScanPaperTest, T25/T26 |
| G03 | Sem motor de saída | PdfDocument para imagens, staging, contagem, comparação de bytes. Sessões mistas e validação em leitor independente pendentes. | T15/T24/T28 |
| G04 | Sem geração | Executor com progresso e snapshot. Cancelamento, persistência de jobs e indexação pendentes. | T27–T29 |
| L01 | Dados fictícios de biblioteca | Removidos exemplos do painel de notificações. Migração dos restantes seeds pendente. | HomeScreenTest, T31 |
| L02 | Estimativa fictícia em Definições | Capacidade real interna e bytes de fontes/rascunhos. Dados de exportação SAF e outros ecrãs pendentes. | T32 |
| L03 | Badge e alternador de exemplos | Removidos dados fictícios da janela. Badge real depende de fonte real de não lidas. | HomeScreenTest, T33 |
| L04 | 0.0.1-alpha / 1 | 0.1.0-alpha / 2. | build.gradle.kts, T01 |

## Câmara, filtros e referências

As oito referências OneDrive mostram recorte em ecrã próprio, grelha de duas colunas com número e deslocamento dos cartões, e miniaturas de filtro da página actual. As 19 referências SCAN registam a UI em avaliação. A referência serviu à grelha e à separação de ferramentas. A paridade visual precisa de comparações no dispositivo.

CameraX negocia resolução entre os casos de uso ligados e a capacidade do equipamento. Camera2 publica classes de streams e pode expor configuração máxima separada. A ficha do Infinix Hot 12 Play especifica 13 MP e JPEG traseiro máximo de 4208×3120. A gama Samsung tem vários sensores principais de 50 MP. Estes números de ficha técnica não demonstram uma sessão CameraX de 50 MP, exposição, algoritmo de texto, HDR, AF, AWB, ruído ou sharpening. A confirmação compara dimensões e legibilidade do JPEG original, recorte, prévia e PDF, à mesma distância e iluminação.

O trabalho de Sauvola e Pietikäinen (2000) fornece referência para limiar adaptativo. Comparar binarização local e global, normalização de iluminação e nitidez em texto fino, lápis, cor e sombras antes de alterar perfis nativos. A bancada actual contém 39 acertos, 21 ausências e zero detecções erradas nas 60 amostras de contraste 8. Para contraste 20 e 80 deu 60 acertos por grupo. Este é um indicador sintético do limite de baixo contraste.

- [CameraX, configuração e selecção de resolução](https://developer.android.com/media/camera/camerax/configuration)
- [Camera2, metadados e modos](https://developer.android.com/reference/android/hardware/camera2/CameraCharacteristics)
- [Infinix Hot 12 Play](https://ru.infinixmobility.com/specs/hot-12-play)
- [Samsung, gama Galaxy A](https://www.samsung.com/fr/guide-achat-mobile/comparatifs/samsung-galaxy-a-series-2025/)
- [Sauvola e Pietikäinen, Adaptive document image binarization](https://doi.org/10.1016/S0031-3203(99)00055-2)
- [PdfDocument](https://developer.android.com/reference/android/graphics/pdf/PdfDocument)
- [PdfRenderer](https://developer.android.com/reference/android/graphics/pdf/PdfRenderer)
- [Android Photo Picker](https://developer.android.com/training/data-storage/shared/photopicker)

## Resultado dos comandos no ambiente de execução

- Linux, JDK 25.0.3 e Gradle 9.3.1. `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest` e `lintDebug` pararam na configuração por indisponibilidade da resolução do plugin Foojay, incluindo a tentativa online. O SDK Manager não conseguiu obter os manifestos. Sem APK ou relatório Android gerado. Instrumentação e teste físico por executar; zero casos instrumentados aprovados, falhados ou marcados como ignorados por esta execução.
- Kotlin 2.2.21 e JUnit 4.13.2, compilação isolada das classes puras usadas por ScanMathTest, ScanPaperTest, SessionTest, ToneTest e WorkDocumentTest: 23 testes passaram. Inclui os dois novos testes para dimensões. Este comando não compilou as actividades Android nem o integrador SAF.
- Oito executáveis C++ em Linux, todos com código 0. Comando por ficheiro: `g++ -std=c++17 -Iapp/src/main/cpp -O2 app/src/test/cpp/<ficheiro>.cpp -o <executável>`, seguido de `<executável> --check`. `scan_bench`: 15/15 alvos detectados, 0/5 falsos positivos e IoU médio de 0,991847. Sem medição de latência/PSS no Galaxy A06.
- XML de valores analisado e `git diff --check` aprovado.
- A falha anterior de RefinementTest permanece por reproduzir. A base já aguarda estabilização do IME e detachment real da janela. A instrumentação nesta revisão não foi executada. As condições de câmara real incluem permissão, hardware disponível, sessão de teste vazia e a opção `cameraFixture=true`.
