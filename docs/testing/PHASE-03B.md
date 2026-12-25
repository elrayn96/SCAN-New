# 03-B — Limites do documento, perspectiva e lote

Base 81679597c8a483f0ff4e4813c0660f159e912ee4, integração autorizada do PR #11. O titular confirmou disparo manual pelo ecrã e volume e funcionamento do zoom na 03-A. A branch experimental feat/mvp continua em afeb22eb6034c5bce4bc17ad533410da5bc2ff6e.

## Implementação

O ícone de arranque deixou de incluir lettering. O nome e o rodapé são elementos separados na transição de saída. A máscara nativa depende do sistema. O sino usa contador apenas com alertas por ler, borda e estado acessível. Os exemplos continuam locais. Importar, armazenamento, legendas por pressão longa, flash, som, foco, exposição e escala temporária de zoom foram revistos.

A saída de uma sessão com páginas oferece cancelar, descartar ou guardar um rascunho privado retomado em Scanear. Existe apenas uma sessão local. Sem exportação nesta etapa.

CameraX partilha o enquadramento entre visor, análise e captura. O detector C++ trabalha sobre luminância reduzida, gradientes, componentes conexas, convexidade e suporte das arestas. O contorno é suavizado. A fotografia orientada é analisada de novo, sem reutilizar cegamente as coordenadas do visor. Se a combinação de fluxos falhar, tenta-se manter a captura manual. A estabilidade durante 700 ms, o contraste das arestas e a luz são estimativas, sem garantia de foco óptico. A comparação de amostras reduz disparos repetidos, mas pode confundir páginas semelhantes ou alterações de luz.

A revisão oferece ajuste de cantos e arestas, lupa, eliminação confirmada, rotação, espelho, desfazer e refazer. O último ajuste é persistido por página. O histórico completo mantém-se em memória. A homografia volta à fotografia original com descodificação reduzida até 4096 píxeis e saída limitada a cerca de 10 MP. Rever e editar mostra o resultado da transformação. As ferramentas de filtros e organização pertencem à próxima etapa.

## Evidência

- O programa nativo em app/src/test/cpp/document_test.cpp passou 15 cenários com g++ C++17 e UBSan. Inclui fundos claros e escuros, gradiente de sombra, inclinação, imagem uniforme, círculo e ponteiro nulo.
- 117 XML e referências conferidos, 449 IDs preservados. Inventário de 69 testes JVM e 46 instrumentados.
- O wrapper parou antes das tarefas de compilação, Lint e testes. Distribuição Gradle 9.3.1 ausente da cache e rede inacessível. Sem jni.h no compilador anfitrião, sem ADB ou USB do Galaxy A06. Não há APK, captura, medição de latência ou aprovação visual desta entrega.

## O que deves experimentar na aplicação

1. Abre a frio e compara a nitidez do símbolo. No sino alterna os exemplos, toca na linha destacada e observa o contador. Compara Importar e o aviso de pouco espaço nos dois temas.
2. Em Scanear, pressiona os ícones, experimenta flash e som, toca no papel para focar e amplia com dois dedos. Observa a escala, o limite e a resolução.
3. Fotografa uma folha inclinada em mesa escura e branca. Observa o contorno antes da captura. Arrasta cantos e arestas e compara a lupa, o recorte total e Rever e editar. Vê se as margens e letras ficaram intactas.
4. Usa a miniatura com o sinal de adição. Na segunda fotografia escolhe Digitalizar todas e capta mais páginas. Toca no contador e compara ordem e nitidez. Experimenta desfazer, refazer e eliminar apenas uma página de ensaio.
5. No temporizador escolhe captura automática e observa o tempo até ao disparo. Experimenta a mesma folha imóvel e depois outra página. Desliga a opção para voltar à captura manual.
6. Fecha com X e guarda o rascunho. Volta a Scanear e avalia a retoma. Apenas numa sessão descartável experimenta rejeitar o convite pelo X na segunda captura.

Aguardar avaliação do titular. Sem integração da 03-B ou início da etapa D.

## Revisão de e291921 no PR #12

O titular instalou a versão anterior no Galaxy A06 (Android 16) e comunicou 66 aprovações, três falhas e zero ignorados em 69 testes JVM no Windows. O índice HTML anexado não inclui os relatórios por classe, XML ou stack traces completos. Em SessionTest:16 e CropTest:66 a segunda captura tentava renomear um temporário sobre pages.tsv existente. Em CropTest:31 save devolvia falso ao renomear sobre o ficheiro já criado pelo teste. File.renameTo não garante substituição no Windows. Usamos Files.move com substituição explícita e preferência por movimento atómico. Os JPEG mantêm nomes únicos. Acrescentámos regressões de escrita interrompida, substituição repetida e isolamento das coordenadas.

Em ScanActivity.render:175, requireNotNull(preview.viewPort) podia falhar antes do bind. Sem Logcat do A06 não sabemos qual dimensão ou estado de ligação causou o nulo. O visor ocupa o espaço do contentor, aguarda o pré-desenho e admite uma nova medição. Só utiliza geometria medida e rotação real. Diagnóstico em ScanCamera. CameraPreviewTest exige permissão já concedida, traseira disponível, ausência de páginas e modo manual. Verifica transmissão e disparador em duas aberturas, sem tirar fotografias.

A versão anterior só adicionava texto na saída animada e omitia-o com animações desligadas. A janela inicial usa o fundo do tema, sem ampliar o launcher. A primeira superfície da Activity combina ícone, nome e rodapé com margens do sistema. Intellectus permanece em texto por falta de símbolo oficial confirmado. Referências consultadas em https://developer.android.com/develop/ui/views/launch/splash-screen e https://developer.android.com/develop/ui/views/launch/splash-screen/migrate . O popup usa fundo semântico com mistura de 5% da cor de destaque. A transição de leitura afecta apenas o fundo e a borda.

Nesta revisão passaram os 15 cenários C++ com UBSan e a verificação de 117 XML e referências. Os 449 IDs permanecem intactos. Gradle 9.3.1 sem cache e descarga bloqueada antes das tarefas. Sem ADB ou USB. Inventário de 71 JVM e 47 instrumentados, sem confirmação de aprovação. Sem APK ou gravação nova.

### O que deves experimentar na aplicação

- Abre a frio e volta à aplicação. Avalia a nitidez da marca, a posição do nome e do rodapé e a continuidade até ao Início.
- Toca em Scanear no Início ou em Criar e avalia o tempo até à imagem real e a fluidez ao enquadrar.
- Fotografa uma folha inclinada com texto perto das margens. Avalia a passagem ao recorte e compara as letras e os cantos em Rever e editar.
- No sino, usa Alternar exemplo na versão debug. Compara as duas linhas nos temas claro e escuro e toca na destacada para apreciar a mudança de tonalidade.

## Diagnóstico v2 e comparação com a 03-A

Na execução anterior à correcção, o relatório do titular confirma 71 testes JVM aprovados, 39 instrumentados aprovados, sete falhas e um ignorado. O teste de captura automática da suite exige autorização explícita por cameraFixture. O teste de transmissão ultrapassou a verificação de permissão e falhou na primeira abertura. ScanActivity.kt:185 registou Preview 720x0 no A06 antes de bindToLifecycle.

A 03-A (8167959) ligava pré-visualização e fotografia directamente. A 03-B acrescentou a camada de análise e dois espaçadores na barra. Com altura WRAP_CONTENT, as vistas genéricas podiam esgotar a altura da coluna. Os dois Space agora têm altura zero e peso apenas na largura. Mantivemos o enquadramento partilhado e o detector. Uma regressão mede as duas orientações sem exigir autorização para a câmara.

Três falhas envolveram a posição ou o toque no botão Criar durante a rotação. Apenas o símbolo roda agora. Os relatórios dos outros três testes mostraram Filtros e Nova pasta ainda seleccionados como janela do Espresso e o nome antigo após a tentativa de renomear. Os testes aguardam o teclado e o fecho real das janelas. A origem da falha de renomeação ainda requer confirmação.

Após a alteração passaram 15 verificações C++ com UBSan, 117 XML e referências e git diff --check. Preservados os 449 IDs. Sem execução Gradle por falta da distribuição 9.3.1 na cache e rede inacessível. Sem ADB. Nenhum resultado anterior valida automaticamente esta revisão.

### O que deves experimentar na aplicação

Abre Scanear no Início e depois em Criar. Avalia o tempo até à imagem real e a fluidez ao enquadrar uma folha. Fotografa texto próximo das margens e compara o contorno com o recorte. Avalia se o botão central permanece no mesmo lugar ao abrir e fechar o painel.

## Revisão do visor e do recorte em 16 de Dezembro de 2026

Ponto de partida e7b3050 no PR #12. Continuamos na 03-B. Os 71 resultados JVM positivos do diagnóstico anterior incluem recoversOrderModeAndExifWithoutIndex, batchChoiceSurvivesRestartAndDeletion e editsAreIndependentAndRestorable. A revisão actual requer nova execução. A causa documentada do visor de altura zero já tinha sido tratada na branch.

### Diagnóstico e decisões

O recorte limitava as coordenadas de cada extremo separadamente. Agora a projecção usa a proporção da fotografia e um único factor limita o movimento conjunto. A validação rejeita inversão e área insuficiente. A transformação da imagem posiciona os oito controlos e a lupa. A inversa converte o toque. O histórico só recebe o gesto concluído. Os EXIF com reflexão usam a mesma descodificação nas miniaturas e no editor. A rectificação continua a partir do JPEG orientado, com os limites descritos acima.

A escolha de lote podia mudar em memória mesmo com falha na escrita. Agora depende da substituição dos metadados. Guardar verifica páginas, ajustes, índice e página activa. Descartar continua a eliminar apenas a sessão privada, sem período de recuperação. Os ajustes provisórios devem ser confirmados com OK. Cancelar o diálogo preserva a edição. O modo de disparo continua independente do lote.

O primeiro controlo de regressão passou nas 15 verificações C++ e na análise estática dos recursos. Sem execução Kotlin nesse ponto por bloqueio do wrapper. Não se observaram regressões bloqueantes nas verificações disponíveis.

Comparei cartões com legenda permanente e uma faixa de vectores próprios de 24 dp com traço de 1,8 e alvos de 48 dp. Escolhi a faixa com descrição e ajuda por pressão longa para dar mais altura à fotografia. O ícone de rotação propõe mais 90 graus e o de ajustes começa no ângulo actual. Ambos usam a mesma régua, em vez de um diálogo sobre a imagem. Os botões de quartos de volta também permitem repor 0°. Em ecrãs baixos a faixa de páginas e as acções partilham a linha. Mantive o diálogo central para que a decisão sobre a sessão não pareça outra ferramenta de recorte.

### Referências consultadas em 16 de Dezembro de 2026

OneDrive e Lens orientaram a hierarquia da captura. Adobe e Drive motivaram separar a correcção manual da detecção. Genius Scan ajudou a comparar a revisão imediata com a continuidade em lote. CamScanner foi uma referência de enquadramento. Google Fotos serviu para contrastar rotação livre e quartos de volta. Consultei resumos públicos e as referências locais, sem reproduzir recursos das marcas. A página inicial de Material 3 exigiu JavaScript. Usei a documentação de diálogos Android como complemento. A documentação Android orientou o estudo da superfície de toque, da análise de fotogramas e do ciclo de vida. A integração actual usa Views e mantém a libertação de ImageProxy em finally.

- Scan a whiteboard, document, business card, or photo in OneDrive for Android | Microsoft Support (https://support.microsoft.com/en-us/onedrive/scan-a-whiteboard-document-business-card-or-photo-in-onedrive-for-android)
- Microsoft Lens para Android | Microsoft Learn (https://support.microsoft.com/pt-pt/lens/microsoft-lens-for-android)
- Modify your scans — Adobe Scan for iOS (https://www.adobe.com/devnet-docs/adobescan/ios/en/modify.html)
- Scan documents with Google Drive - Android phone & tablet - Google Drive Help (https://support.google.com/drive/answer/3145835?+co=GENIE.Platform%3DAndroid&co=GENIE.Platform%3DAndroid&hl=en)
- CamScanner Developers | Power your app with intelligent document scanning. (https://dev.camscanner.com/?language=en-us)
- Quick edit actions | Genius Scan (https://help.geniusscan.com/getting-started/quick-start-guide/quick-edit-actions)
- Edit your photos - Android phone & tablet - Google Photos Help (https://support.google.com/photos/answer/6128850?co=GENIE.Platform%3DAndroid&hl=en-en)
- Dialog  |  Jetpack Compose  |  Android Developers (https://developer.android.com/develop/ui/compose/components/dialog?hl=en)
- Material Design (https://m3.material.io/)
- Material Symbols and Icons - Google Fonts (https://fonts.google.com/icons)
- Make apps more accessible  |  App quality  |  Android Developers (https://developer.android.com/guide/topics/ui/accessibility/apps)
- CameraX overview  |  Android media  |  Android Developers (https://developer.android.com/media/camera/camerax)
- Drag and scale  |  Views  |  Android Developers (https://developer.android.com/develop/ui/views/touch-and-input/gestures/scale)
- Image analysis  |  Android media  |  Android Developers (https://developer.android.com/media/camera/camerax/analyze)
- Lifecycle in Jetpack Compose  |  App architecture  |  Android Developers (https://developer.android.com/topic/libraries/architecture/lifecycle)

### Evidência e limites

15 verificações nativas com C++17 e UBSan aprovadas, 122 XML e referências conferidos, 449 IDs preservados. Inventário de 75 testes JVM e 50 instrumentados. Os quatro novos JVM cobrem aresta inclinada, espelho, recuperação de lote e rascunho e falha de escrita. Dois novos instrumentados exercitam gestos transformados, cancelamento e rectificação sintética. O wrapper tentou obter Gradle 9.3.1 antes de iniciar as tarefas offline e recebeu Network is unreachable. Sem SDK, ADB ou A06 ligado. Nenhuma prova de compilação, Lint, testes Android/JVM, desempenho, APK, fotografia real ou aprovação visual nesta revisão.

### O que deves experimentar na aplicação

1. Em Início ou Criar, toca em Scanear. Enquadra uma folha e compara o acesso ao flash, aos modos e ao disparador. Avalia a rapidez e o espaço útil.
2. Fotografa texto inclinado perto das margens. Arrasta um círculo e depois uma cápsula. Compara a cruz da lupa e a inclinação da aresta com as letras em Rever e editar.
3. Usa a folha com + e fotografa outra página. Avalia o convite Digitalizar todas, o contador no visor e o regresso pela miniatura. Percorre várias páginas e observa a selecção. Numa nova sessão podes dispensar o convite pelo X.
4. Usa os ajustes para uma inclinação pequena. Compara com Rodar, repõe 0° e confirma. Experimenta o espelho nos dois eixos e as setas curvas. Indica os símbolos que precisaram de explicação.
5. Toca no X, avalia a clareza das consequências e cancela. Guarda uma sessão de teste e volta a Scanear. Reserva Descartar para páginas sem valor.

## Auditoria de 17 de Dezembro de 2026

Revisão de c7bbed6 no PR #12, com o pacote anterior e nove capturas do titular. Os sufixos identificam os ficheiros privados, que ficam fora do Git.

| Evidência | Observação e decisão |
|---|---|
| 7134 | Aresta oblíqua, lupa e canto independente. Mantidos os controlos. A lupa reutiliza o drawable original e muda para a zona oposta ao ponto. |
| 7136 | A selecção à direita mede cerca de 415 dos 661 píxeis da largura. |
| 7227 e 7229 | Ficheiros iguais. Aos 270°, a faixa superior mede cerca de 261 dos 417 píxeis da altura. A fracção é compatível com a selecção anterior rodada. As imagens não demonstram erro de matriz. |
| 7231 | O diálogo não identificava o conteúdo. Agora apresenta a página, a quantidade, uma acção principal sólida e duas alternativas. O descarte elimina a sessão privada sem recuperação temporizada. |
| 7242, 7307 e 7310 | Aviso persistente, controlo de exposição sem indicação e contador sobre a foto. As imagens têm movimento e não constituem um par calibrado de visor e JPEG. |
| 7312 | A segunda página conserva o convite de lote. A barra mantém desfazer e refazer. Simplificados os símbolos de orientação e enquadramento. |

A interface de rotação apresentava o original inteiro mascarado mesmo quando o utilizador vinha do resultado rectificado. Agora calcula uma base rectificada sem rotação uma vez por abertura do painel e aplica a mesma matriz de orientação da saída. O selector não recodifica o JPEG. A saída final continua a usar o original. A resolução reduzida e o arredondamento de píxeis podem introduzir diferenças de amostragem. Cancelar mantém o histórico. Confirmar fica indisponível durante a preparação. Na edição continuam visíveis a fotografia completa e os oito controlos.

No percurso de contingência sem análise a ligação de dois fluxos perdia o ViewPort. Ambos os percursos agora usam o mesmo enquadramento. O anel assinala o toque aceite para medição, sem certificar nitidez. A exposição surge pelo sol. A mensagem de enquadramento aguarda 900 ms sem limites em modo automático. O contador tem fundo próprio. O modo de captura acompanha a gravação do rascunho. O tema pede sans-serif e respeita a configuração Android. A origem exacta da fonte vista no telefone não foi determinada.

Comparação local dos vectores próprios a 22 e 41 px. Mantidos os alvos de 48 dp. Referências consultadas em 17/12/2026 para coerência do traço, interacção e enquadramento

- https://lucide.dev/contribute/icons/design-principles
- https://developer.android.com/reference/androidx/camera/core/ViewPort
- https://www.adobe.com/devnet-docs/adobescan/ios/en/modify.html
- https://helpx.adobe.com/photoshop/desktop/crop-resize-transform/crop-straighten/crop-photos.html

Passaram 15 casos C++ com UBSan, análise de 123 XML e referências, preservação dos 449 IDs e git diff --check. Um cálculo independente em NumPy verificou os quatro vértices de um trapézio, limites e inversa para 360 ângulos com e sem espelho. Não executou as classes Kotlin. Inventário de 77 JVM e 52 instrumentados, incluindo quatro regressões novas. O wrapper sem Gradle 9.3.1 na cache falhou com Network is unreachable. Sem ADB, SDK, emulador, USB, APK ou capturas posteriores. Pendentes compilação, Lint, testes Android, correspondência óptica, desempenho e aprovação.

### O que deves experimentar na aplicação

- Em Scanear, enquadra uma folha com letras próximas dos quatro cantos. Avalia as margens capturadas, o foco junto à borda, a exposição pelo sol e a leitura da contagem.
- No recorte, desloca a aresta esquerda até sobrarem dois terços da folha. Compara as letras seleccionadas com a proposta a 270° e com Rever e editar. Experimenta também Página inteira para incluir as quatro letras.
- Com uma folha inclinada, aprecia a cruz da lupa, a visibilidade das cápsulas e a resposta ao rodar e espelhar. Indica qualquer ícone que continue ambíguo.
- Com duas páginas descartáveis, toca no X. Avalia a identificação da sessão e a clareza das opções antes de cancelar ou guardar. Descartar elimina as páginas.

[Correcção local, bancada sintética e avaliação pendente](03B-CORRECCAO.md)

[Revisão correctiva de 21 de Dezembro e critérios físicos](03B-REVISAO-21.md)
