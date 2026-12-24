# SCAN – New | Consolidação 03 e processamento 04

22 de Dezembro de 2026 · Candidato local em desenvolvimento · Sem aprovação física

## Estado e âmbito

A árvore original fix/03b-scan-review estava limpa em b591d83. A referência remota 8ba90d6 tinha o mesmo conteúdo. A partir de main 8167959 integrei a revisão com git merge --squash, excluindo dois ZIPs de diagnóstico e um Logcat em history. O resultado c340cc5 é um commit com um pai. O Git conserva a branch correctiva separada e não reconhece a sua ancestralidade como fundida. Verificar esta distinção antes de qualquer futura integração remota. MVP preservada. A branch feat/phase-04-image-processing parte de c340cc5. Nenhum push, release, merge desta branch ou Fase 05. O ficheiro COMMITS.txt do pacote identifica todas as revisões.

A primeira captura mostra a página 2 de 3, uma faixa lateral estreita, histórico à esquerda e um interruptor. A segunda orienta o agrupamento central. Não reproduzi os rótulos largos nem o interruptor. Não há capturas posteriores do Android. As imagens estáticas não permitem medir latência ou confirmar o conteúdo da cache.

## Fase 03

- ReviewStrip e CropEditor limpavam todos os slots ao mudar de índice e retiravam os vizinhos durante refresh. Passei a deslocar os slots, com dois por lado, os mais distantes pedidos a 480 px. A chave LRU já incluía Shot, edição e resolução. Mantive o limite de um oitavo do heap até 24 MiB, além das referências visíveis. A largura de ajuste passou de 86% a 76%, altura até 94%, passo 79%, escala lateral até 87%. A posição acompanha o dedo. Um salto para fora dos cinco slots ainda exige descodificação. O custo do pré-carregamento e a memória de bitmaps fora da cache exigem medição.
- A régua recebia o original em modo de recorte. Agora recebe uma rectificação por abertura sem ângulo, aplica a matriz ao mover e confirma parâmetros. Mantive a régua. O histórico está sob o contador e a lupa segue o manipulador. A lupa ainda pode trocar de lado junto ao topo. Uma redetecção falhada conserva o ajuste anterior.
- LensFeedback reserva 11 dp de cada lado do centro do sol, com interpolação de entrada e saída interrompível. Mantém a medição e compensação da câmara. O convite na segunda página distingue dispensar, activar e voltar ao modo individual. O modal comum usa pilha de capas, contador e título centrado, superfície tonal quase opaca e acções adaptáveis. O descarte existente elimina a pasta da sessão. Não há promessa de recuperação após descarte. A gravação exige confirmação local dos metadados.
- HomeScreen aproxima contorno e fundo das não lidas e anima o popup junto ao sino. As notificações nativas mantêm-se. O sistema conserva o controlo das animações da janela. A paleta de edição continua escura.
- MainActivity tinha uma segunda camada de marca só antes da API 31. Removi-a. Mantive a janela inicial e os recursos v31. Em API 33+ pedi icon_preferred. A camada antiga não explica a observação no A06. A animação inicial do launcher, a máscara e o tempo durante o qual o ícone é visível dependem do sistema. Não adicionei Activity, temporizador ou AndroidX SplashScreen. Não identifiquei a implementação privada da Meta ou One UI Home.

## Detector e investigação

O CameraX usa KEEP_ONLY_LATEST, ViewPort comum e libertação em finally. A análise lê o plano Y respeitando recorte, offset e strides, amostra até 288 px no maior lado e regula o intervalo entre 60 e 160 ms. A tarefa JNI usa componentes ligados, gradiente e região preenchida, convexidade, continuidade e polaridade de contraste. O seguimento filtra deslocamentos e lacunas. O JPEG orientado é analisado separadamente. Não há prova de que a geometria do ViewPort coincida no A06 em todos os níveis de zoom. Verificar separadamente no visor e no JPEG.

Uma moldura escura com superfícies mais claras dos dois lados pode produzir dois bons contornos. A nova verificação procura a faixa em pelo menos 24 de 32 amostras em cada um dos quatro lados e impede a recuperação da mesma cena por amplificação secundária quando não houve candidato aceite. Uma fotografia emoldurada ou página com margem preta pode ser rejeitada. Ecrãs sem moldura podem passar. O algoritmo não identifica semanticamente o papel. Em caso incerto continua disponível a captura manual. Na bancada de contraste 8, as alternativas adicionais 3×3, 4×4 e 5×5 deram 33, 34 e 29 acertos em 60. Escolhi 4×4 após falha de 2×2, com confirmação no sinal original e confiança limitada. Este conjunto orientou a escolha, pelo que não constitui validação independente.

[Microsoft Research](https://www.microsoft.com/en-us/research/blog/office-lens-snap/) descreve a evolução do processamento móvel. [Office Lens](https://techcommunity.microsoft.com/blog/microsoft_365blog/what%E2%80%99s-new-in-office-lens-%E2%80%93-october-update/271532) descreve Tap to Select e Snap to Edge. [US10902277B2](https://patents.google.com/patent/US10902277B2/en) é uma pista sobre múltiplas regiões. Uma preferência pelo candidato que contém o toque pode ajudar em mesas com duas folhas, mas disputar o gesto de foco é um risco. Não activei encaixe obrigatório nem inferi como o OneDrive actual escolhe cantos ou posiciona a lupa. Hough e LSD podem recompor lados interrompidos mas também encontram teclados e exigem agrupar linhas. Uma máscara compacta seguida de refinamento geométrico é a alternativa para falsos positivos semânticos.

[Análise CameraX](https://developer.android.com/media/camera/camerax/analyze) · [Transformações](https://developer.android.com/media/camera/camerax/transform-output) · [PageTransformer](https://developer.android.com/develop/ui/views/animations/screen-slide-2) · [One UI Motion](https://developer.samsung.com/one-ui/motion/intro.html) · [Material Shared Axis](https://developer.android.com/reference/com/google/android/material/transition/platform/MaterialSharedAxis) · [Spring](https://developer.android.com/develop/ui/views/animations/spring-animation). Preferi a vista própria, interpolação directa durante o gesto e desaceleração no fim. A mola introduziria ultrapassagem e mais estado.

[Arranque e dimensões](https://developer.android.com/develop/ui/views/launch/splash-screen) · [Migração](https://developer.android.com/develop/ui/views/launch/splash-screen/migrate) · [Compat](https://developer.android.com/reference/androidx/core/splashscreen/SplashScreen) · [TTID e TTFD](https://developer.android.com/topic/performance/vitals/launch-time) · [AOSP](https://android.googlesource.com/platform/prebuilts/fullsdk/sources/android-31/+/refs/heads/androidx-camera-release/com/android/wm/shell/startingsurface/SplashscreenContentDrawer.java). Para ícone sem fundo o desenho deve caber no círculo de 192 dp em 288 dp e com fundo em 160 dp de 240 dp. Mantive o ícone oficial. Confirmar máscara visualmente.

## Fase 04

PageEdit e Tone guardam seis números e curvatura após os dez campos antigos. Rascunhos antigos iniciam com Original. PageImage usa EXIF, perspectiva, malha opcional, processamento e orientação. O percurso sem ajustes mantém a transformação geométrica combinada. O JPEG nunca recebe a saída. A renderização final disponível lê até 4096 px com amostragem do descodificador e limita o resultado geométrico a 10 MP. Não existe exportação da fase seguinte. Esta política pode reduzir imagens maiores. Uma imagem grande com curvatura e ângulo pode exigir vários bitmaps temporários. O orçamento real de 2 GB continua por validar.

ToneDialog trabalha até 900 px, descarta pedidos ultrapassados, compara por pressão e aplica aos destinos escolhidos. A curvatura fica na página actual. Predefinir grava só o perfil global ou por modo. A aplicação em lote cria histórico por página. Desfazer actua na página activa. Os parâmetros confirmados persistem, as pilhas de histórico vivem em memória. Uma falha de escrita em lote pode deixar algumas páginas actualizadas. O convite F08-23 fica em investigação até existir conclusão de documento. Nenhuma mudança implícita da preferência.

O motor tone.hpp usa JNI e [AndroidBitmap](https://developer.android.com/ndk/reference/group/bitmap) da plataforma para alterar apenas a cópia de trabalho. Usa luminância por linhas, percentil 90 em blocos e interpolação do fundo. Original, automático, cinzentos, binário local, cor, sombras, quadro e fotografia têm transformações distintas. Preto e branco pode eliminar tinta ténue. Não é uma implementação literal de [Sauvola](https://www.sciencedirect.com/science/article/pii/S0031320399000552). Não há reconstrução de texto, remoção de dedos ou IA. O balanço de brancos agressivo e a suavização geral arriscam alterar carimbos e traços finos. Preferi limites de ganho e controlo manual. Não implementei estimativa automática de curvatura como no [modelo cúbico](https://github.com/lmmx/page-dewarp). A malha simétrica é uma aproximação manual.

Livro divide o quadrilátero ao meio na orientação de origem. Cada metade tem metadados próprios e uma ligação física ao JPEG imutável. Se o sistema de ficheiros não suportar ligações, a divisão falha. Ajustar manualmente para lombadas assimétricas. Desfazer o recorte esquerdo não elimina a página direita. Mantive a inversão interna sem reintroduzir o botão de espelho.

## Evidência executada

Linux, g++ -std=c++17 -O2. Sem Android, CameraX ou JNI nos tempos nativos.

| Ensaio | main consolidada | Candidato |
|---|---:|---:|
| Documentos e negativos | 15/15 e 0/5 FP | 15/15 e 0/5 FP |
| IoU média e erro normalizado | 0,991847 e 0,00240741 | 0,991847 e 0,00240741 |
| Mediana e p95 do detector, ms | 1,042 e 2,203 | 1,064 e 2,229 |
| RSS reportado, KiB | 2176 | 2176 |
| Molduras aceites e folhas omitidas | 9/9 e 0/3 | 0/9 e 0/3 |
| Contraste 8, acertos e omissões | 27 e 33 | 34 e 26 |
| Contrastes 20 e 80 | 60/60 cada | 60/60 cada |
| Sem documento com ruído | 0/60 FP | 0/60 FP |

Sem ganho de velocidade demonstrado. document_test passou 15 verificações. tone_test passou oito perfis, mistura, ajustes, padding, alfa, linha e sombra. Sombras com nitidez 25, duas passagens de aquecimento e 20 medidas, mediana/p95 de 26,01/28,77 ms em 900×675 e 314,09/393,23 ms em 3000×2250. Sem referência anterior para os filtros. ASan e UBSan em tone_test, frame_test e noise_bench sem erro detectado com detect_leaks=0. LeakSanitizer bloqueado por ptrace. Node verificou sintaxe da ferramenta de anotação. Verificação estática de 129 XML, referências e 449 IDs preservados. Não substitui AAPT ou compilação.

Para repetir em Bash a partir da raiz, usar o mesmo compilador e as duas versões do cabeçalho. O retorno não nulo de frame_test na base é a regressão reproduzida.

```bash
mkdir -p /tmp/scan-base
git show c340cc5:app/src/main/cpp/document.hpp > /tmp/scan-base/document.hpp
for inc in /tmp/scan-base app/src/main/cpp; do
  for f in scan_bench noise_bench frame_test; do
    g++ -std=c++17 -O2 -I"$inc" app/src/test/cpp/$f.cpp -o /tmp/$f && /tmp/$f --check
  done
done
for f in document_test tone_test tone_bench; do
  g++ -std=c++17 -O2 -Iapp/src/main/cpp app/src/test/cpp/$f.cpp -o /tmp/$f && /tmp/$f
done
```

As cinco tarefas Gradle falharam antes da configuração. A distribuição 9.3.1 não estava em cache e a rede estava inacessível. ADB ausente. ToneTest e ProcessingTest preparados, não executados. Sem APK, tamanho, testes instrumentados, evidência visual posterior, medição de arranque, frames, estabilidade em vídeo ou memória Android. Não há validação física.

## Plano para detecção real

O detector permanece insatisfatório em baixo contraste. Não recomendo integrar um modelo sem ensaio independente. [SmartDoc](https://smartdoc.univ-lr.fr/smartdoc-2015-challenge-1/smartdoc-2015-challenge-1-dataset/) serve como referência de avaliação. [FairScan](https://github.com/pynicolas/fairscan-segmentation-model) exemplifica segmentação compacta e quantização TFLite. Há código de treino GPL. Não copiar. Verificar separadamente direitos de dados, pesos, treino e redistribuição proprietária antes de qualquer uso. Não incluí modelos ou bibliotecas.

1. Titular, usa documentos simulados. Começa com 10 cenas por categoria, A4, cartões, recibos, livros e negativos. Repete com dois fundos, três iluminações e duas inclinações, até 600 imagens. Reserva ainda cenas com molduras, ecrãs sem moldura, folhas cortadas e múltiplas folhas. Não uses dados pessoais.
2. Abre tools/annotate.html localmente, escolhe o JPEG, indica o mesmo grupo para variantes da mesma cena, classe e quatro cantos, superior esquerdo primeiro, sentido horário. Guarda o JSON junto à imagem fora do Git. Coordenadas normalizadas após orientação. Negativos e parciais ficam sem contorno. Rever uma amostra com segundo anotador.
3. Separar por cena e documento físico em treino 70%, validação 15%, teste 15%. Nunca separar frames vizinhos. Medir IoU, erro médio dividido pela diagonal, FP, FN, tempo até dois contornos estáveis e variação dos cantos com câmara fixa. Comparar com OneDrive lado a lado no mesmo suporte físico e luz, sem carregar ficheiros pessoais. Anotar resultado visível e tempo até estabilizar.
4. Se o desempenho justificar, treinar localmente uma máscara pequena a 256 px com negativos, distorção, ruído e iluminação variáveis. Comparar máscara mais ajuste de linhas com regressão de cantos e motor clássico. Avaliar FP32 e INT8 calibrado só com treino. Antes de aprovar medir tamanho dos pesos e APK, pico de memória, bateria, p50 e p95, offline nas duas ABI. Metas exploratórias no A06 abaixo de 100/200 ms, sem degradação de precisão. Aprovação separada para runtime e modelo.

## Compilar e instalar sem apagar dados

PowerShell, ZIP extraído em Downloads\SCAN-04. Pré-requisitos Git, JDK 17, SDK 36, NDK 30.0.16248370, CMake 4.1.2 e platform-tools no PATH. O bundle incremental requer 8167959. A importação cria referências locais e uma pasta irmã, preservando a pasta de trabalho e a main do proprietário. Interromper se uma referência ou pasta já existir com trabalho diferente.

```powershell
Set-Location 'C:\WORK\Projectos\Personal\SCAN-New'
$pkg = Join-Path $HOME 'Downloads\SCAN-04'
$bundle = Join-Path $pkg 'SCAN-04.bundle'
git status --short --branch
git bundle verify $bundle
if ($LASTEXITCODE) { throw 'Verificar se a base 8167959 existe neste clone' }
git fetch $bundle refs/heads/feat/phase-04-image-processing:refs/heads/feat/phase-04-image-processing
if ($LASTEXITCODE) { throw 'Verificar a branch local sem forçar a actualização' }
git worktree add ..\SCAN-New-04 feat/phase-04-image-processing
if ($LASTEXITCODE) { throw 'Verificar a pasta de destino' }
Set-Location ..\SCAN-New-04
if ((git rev-parse HEAD) -ne (Get-Content (Join-Path $pkg 'REVISION.txt') -First 1)) { throw 'Revisão diferente' }
git log --oneline 8167959..HEAD
adb devices -l
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease :app:assembleDebugAndroidTest --offline --no-configuration-cache
if ($LASTEXITCODE) { throw 'Corrigir a compilação ou preencher a cache antes de instalar' }
Get-ChildItem app\build\outputs\apk -Filter *.apk -Recurse | Select-Object Name,Length
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
if ($LASTEXITCODE) { throw 'Confirmar a assinatura. Não desinstalar nem limpar dados' }
adb shell am start -W -n com.intellectus.scwn/.MainActivity
```

Se a cache estiver incompleta, repetir a linha Gradle sem --offline com acesso à Internet. A instalação requer um dispositivo autorizado e a mesma chave da versão instalada. Reservar o ensaio instrumentado para um dispositivo de teste sem documentos reais, pois o runner pode instalar e retirar pacotes. Não o executar sobre a única cópia dos dados.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest --offline --no-configuration-cache
adb shell setprop log.tag.ScanTiming DEBUG
adb logcat -v time ScanTiming:D '*:S'
# Interromper com Ctrl+C depois do ensaio
adb shell setprop log.tag.ScanTiming INFO
adb shell dumpsys gfxinfo com.intellectus.scwn framestats
adb shell dumpsys meminfo com.intellectus.scwn
```

## O que deves experimentar na aplicação

Todos os casos estão pendentes. Usa apenas páginas fictícias, confirma que não existe um rascunho importante e regista revisão, One UI, tema, tamanho de letra e passo exacto de qualquer falha.

1. **Arranque.** Depois de guardar o trabalho, fecha a aplicação nas definições e abre pelo ícone. Repete após Voltar e após Início com regresso pelos recentes. Filma em claro e escuro. Falha se houver marca duplicada, fundo a piscar ou recorte. O regresso a uma Activity residente pode não mostrar ícone. Comparar dez aberturas por cenário. O tempo de am start -W não mede a transição do launcher nem o TTFD.
2. **Câmara.** Em Scanear, nega a permissão numa instalação de ensaio e verifica a recuperação após conceder. Desliza entre famílias e toca em Documentos ao centro para escolher Livro ou Documento. Testa flash, temporizador, som e zoom. Não deve mudar o tipo ao capturar.
3. **Limites.** Coloca uma A4 com marcas nos cantos sobre mesas clara e escura. Inclina lentamente e introduz uma sombra. Repete a 1× e com zoom. Compara visor, JPEG e recorte. Assinala lados internos, contorno parado, perda de cantos ou captura automática indevida.
4. **Negativos.** Parede, teclado, tecido, monitor e livro com moldura. Retira a folha da cena. O contorno deve desaparecer. Captura manual tem de continuar acessível. Se não houver proposta, verifica imagem inteira. Redetectar sem resultado não deve apagar o recorte manual.
5. **Foco.** Toca no centro e nos quatro extremos. Arrasta o sol em ambos os sentidos. Verifica alteração real da exposição, linha fora do disco, desaparecimento e reposição neutra ao tocar de novo. Uma falha de foco não pode simular sucesso.
6. **Recorte.** Usa uma página inclinada com letras A, B, C e D nos cantos. Arrasta os oito manipuladores até aos limites. Compara a mira com a letra local e verifica a inclinação das arestas. Desfaz e refaz um gesto completo pelos ícones centrais sob o contador.
7. **Rotação.** Recorta só parte do texto. Abre a régua, escolhe 30°, 45°, 90° e 270°, atravessa 359° nos dois sentidos. Deve aparecer apenas a página rectificada. Cancela, reabre, confirma, desfaz e refaz. Compara letras e margens com a revisão.
8. **Contínua.** Na segunda página dispensa o convite. Confirma que o modo individual permanece. Noutra sessão activa o convite, fotografa mais três páginas e abre a miniatura. Volta ao modo individual. Regista mudanças involuntárias ou sobreposição.
9. **Revisão.** Com cinco e depois trinta folhas numeradas entra em Rever e editar. Desliza devagar, rapidamente e em sentido inverso. A central cresce e as laterais diminuem continuamente. Toca numa miniatura distante, amplia, explora e reduz. Falha se houver flash, página errada, contador desfasado ou mudança ao explorar. Recolhe gfxinfo e meminfo.
10. **Filtros.** No ícone dos três círculos testa os oito perfis com texto pequeno, rubrica fictícia, linhas finas, carimbo e foto. Mantém premido para comparar. Toca no nome Brilho para alternar ajustes e Curvatura. Testa intensidade zero com os restantes ajustes neutros, Repor, Cancelar e Aplicar. Regista perda de tinta, halos ou cor alterada.
11. **Âmbito.** Aplica cinzentos só à página 2, cor a 1 e 3, sombras a todas. Revê miniaturas e histórico em cada página. Altera o recorte e roda o telefone com o painel aberto. Verifica se os ajustes permanecem. Em Predefinir testa global e por tipo, depois repõe Original e Usar global neste tipo.
12. **Livro.** Com a lombada centrada e a fotografia direita escolhe Documentos, Livro. Recorta a abertura, usa o livro aberto e confirma Separar páginas. Ajusta cada metade e testa a curvatura nos dois sentidos. Guarda e recupera a ordem. Remove uma metade de teste e confirma que a outra continua legível.
13. **Saída.** Em câmara, recorte e revisão verifica título, pilha, contagem, contraste e acções com texto ampliado. Cancela e confirma o mesmo estado. Guarda, fecha, reabre Scanear e confere filtros, ordem e recortes. Descarta apenas uma sessão descartável. Verifica que os outros documentos continuam intactos.
14. **Notificações.** No sino abre e fecha rapidamente. Compara lidas e não lidas, altera o estado e verifica contorno e superfície nos dois temas. Repete com animações desligadas e tamanho de texto aumentado. Testa o fluxo de captura e filtros em modo de avião.
