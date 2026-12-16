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
