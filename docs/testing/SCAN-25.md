# SCAN – New · Consolidação de 25 de Dezembro de 2026

Base publicada f0e64113a0d89a1283f9dd9823e981d7c88e3563 na feat/phase-04-image-processing. A cópia anterior 6d886bb tinha a mesma árvore. A revisão Windows é desconhecida. Sem avanço de fase, merge, modelo, biblioteca externa ou exportação. Este registo actualiza o [roteiro de 14 ensaios](PHASE-04.md#o-que-deves-experimentar-na-aplicação). O antigo descarte imediato, o modal com pilha de imagens e os comandos do bundle foram substituídos.

## Matriz de intervenção

|Área|Evidência e estado|
|---|---|
|Tipos e API|LensFeedback tinha dependência circular entre meter e hideControls. Declarei SeekBar e Runnable. Não recebi o patch local nem reproduzi a compilação. CreateContent limita o resize legado a API 26–29. ToneDialog usa WindowInsetsCompat.|
|Foco e exposição|Mantidos 56 dp, dois segmentos, sol, reset do índice, meteringPointFactory, AE/AF/AWB e controlo de pedidos antigos. Falha síncrona de argumento agora reduz o indicador. Flash já afastado 8 dp. Hardware pendente.|
|Resolução|ScanControls e ScanActivity mostram dimensão negociada em MP. O menu ordena candidatos do ResolutionFilter e o CameraX arbitra a combinação. Cada escolha é uma preferência, não uma garantia de compatibilidade. Se escolher outra dimensão informa e limpa a preferência. Auto conserva ordenação do dispositivo. MAXIMIZE_QUALITY pode aumentar a latência. O menu apresenta o último JPEG medido por decode de limites, separado do stream. O ViewPort pode recortar o ficheiro. EXIF preservado. Não assumi acesso a 50 MP.|
|Detector|Y até 288 px no visor, JPEG orientado amostrado até 480 para detecção. Após 2×2 e 4×4 sem sucesso, testar média 3×3 para diferente alinhamento das margens. Confirmar os quatro lados no sinal original. Confiança limitada a 0,76 abaixo da captura automática de 0,78. Mantida captura manual e protecção do recorte.|
|Revisão e lote|Mantidos cantos, lados, lupa, régua circular, histórico, zoom, cache por revisão, oferta na segunda folha e modo individual. Testes de coordenadas, exposição, estabilidade e rotação presentes. Sem prova física de alinhamento ou fluidez.|
|Saída|Aviso, título, contagem e acções verticais. Guardar exige persistência. Descartar move a sessão para pasta privada datada e limpa a selecção. Ao abrir Scanear sem páginas oferece a última sessão elegível. Verifica de novo o limite ao recuperar. Após dez minutos deixa de ser elegível. Limpeza oportunista na próxima consulta, não um apagamento cronometrado. Sem nova política de 30 dias.|
|Filtros|A binarização local perdia traços estreitos com contraste inferior ao limiar. Procura dois lados claros e continuidade perpendicular. Pode realçar ruído estruturado. Os restantes perfis e ajustes foram preservados. A escala de um pixel pode divergir entre prévia e imagem final.|
|Arranque|Janela do sistema já configurada, sem sobreposição de marca, atraso artificial ou alteração no launcher. Instrumentação de callbacks não mede TTID/TTFD por si só. Nenhuma conclusão sobre implementação privada do WhatsApp.|
|Desempenho|Medição opcional em debug. Verificação JPEG e escrita da captura fora da UI. Persistência de edições e fecho ainda podem fazer I/O na UI. A renderização final anterior continua limitada a 4096 px na leitura e 10 MP na geometria. O JPEG de origem mantém-se. Medição de heap, 2 GB, ARM e páginas de 16 KB pendentes.|

## Efeitos de UX

Não encontrei transcrição independente dos doze efeitos. Usei a cobertura indicada no pedido. Cada linha é um ensaio pendente.

|Efeito|Componente e implementação|Ensaio|
|---|---|---|
|1 Toque|HomeViews.tap, ripple existente|Tocar em acções sem activar duas vezes|
|2 Pressão|ScanMotion, escala 95% e retorno|Premir disparador e arrastar para fora|
|3 Háptica|Preferência de vibração e VIRTUAL_KEY|Comparar ligada e desligada|
|4 Foco|Anel e atenuação real|Tocar em superfície sem textura|
|5 Captura|Disparador bloqueado e retorno em lote|Toque duplo cria uma página|
|6 Menus|Flash animado e temporizador nativo|Abrir e dispensar|
|7 Modal|Transição de janela e opacidade|Abrir, voltar e repetir|
|8 Miniatura|Realce azul e transição de opacidade|Alternar rapidamente|
|9 Revisão|Escala contínua e desaceleração|Inverter gesto e ampliar|
|10 Histórico|Alpha e estado habilitado, pressão|Esgotar undo e redo|
|11 Ferramentas|Régua e convite com entrada curta|Cancelar ângulo e dispensar convite|
|12 Estado|Indicação de captura e contagem|Retirar folha e voltar ao visor|

## Pesquisa consultada em 25/12/2026

Referências de estudo, sem copiar código. Android Developers usa em geral CC BY 4.0 para documentação e Apache 2.0 para exemplos. AOSP sob licença do ficheiro. Artigos, blog e repositórios externos sem presunção de direitos de incorporação.

- [ResolutionFilter](https://developer.android.com/reference/androidx/camera/core/resolutionselector/ResolutionFilter), [ImageCapture](https://developer.android.com/reference/androidx/camera/core/ImageCapture), [configuração](https://developer.android.com/media/camera/camerax/configuration) e [discussão sobre recorte](https://stackoverflow.com/questions/62375930/how-can-i-crop-the-live-feed-from-the-camera-on-each-frame-on-android). Preferi a negociação com análise e visor activos à listagem Camera2 isolada. Distância, movimento, exposição, foco, compressão e processamento do fabricante também afectam legibilidade.
- [AOSP](https://android.googlesource.com/platform/frameworks/base/+/37169d9adb45f3e88828c06ec86c6f322b90992a/libs/WindowManager/Shell/src/com/android/wm/shell/startingsurface/SplashscreenContentDrawer.java) e [SplashScreen](https://developer.android.com/develop/ui/views/launch/splash-screen). A janela inicial pertence ao sistema. Comparar primeiro frame e primeira interacção, sem tentar reproduzir o launcher.
- [Scanner de contornos](https://github.com/FarzamFattahi/document-scanner), [SmartDoc](https://smartdoc.univ-lr.fr/smartdoc-2015-challenge-1/smartdoc-2015-challenge-1-dataset/). Sobel/Scharr dão direcção, Canny e morfologia podem unir margens mas também texto. Hough recompõe rectas interrompidas com risco de teclados. Segmentação exigiria licença, runtime e dados. Mantive o motor com validação por lado. Sem demonstração de superioridade sobre essas alternativas.
- [Readdle](https://readdle.com/blog/scanner-pro-shadow) e [Sauvola](https://www.sciencedirect.com/science/article/abs/pii/S0031320399000552). Fundo local e contraste adaptativo são úteis com iluminação irregular. Otsu global é frágil sob sombra. CLAHE e unsharp podem amplificar ruído, Retinex e balanço de brancos podem alterar carimbos. CIELAB e bilateral acrescentam conversões ou vizinhanças caras. Comparei apenas a implementação anterior com a nova regra de traço. Manuscritos reais ainda necessários.

## Ensaios

Linux g++ 14.2, C++17 -O2. Critério experimental definido antes da comparação do detector, melhorar contraste 8 sem perder os restantes acertos ou aumentar falsos positivos. 20 cenas de 288×216 repetidas 30 vezes. 15/15 documentos, 0/5 FP, IoU 0,991847, erro 0,00240741 e RSS reportado 2176 KiB em ambos. Mediana/p95 0,941/2,249 ms para 1,133/2,931 ms. Houve custo. Molduras 0/9 aceites e 0/3 folhas omitidas. Ruído com contraste 8 passou de 34 para 38 em 60, ainda 22 omissões. Contrastes 20 e 80 mantiveram 60/60, negativos 0/60. Sem validação de estabilidade em vídeo. Não considero o auto-recorte resolvido.

ink_test usa cinco gradientes sintéticos com ruído e linhas verticais. Omissões de 9456 para 0 em 24000 pixels, fundo falsamente pintado 0 nos dois. Não prova preservação de assinaturas. document_test 15 verificações, tone_test oito perfis e ajustes passaram. ASan/UBSan sem diagnóstico em ink_test e noise_bench com detecção de fugas desligada. Repetir em Bash a partir da raiz.

```bash
mkdir -p /tmp/base25
for h in tone document; do git show f0e6411:app/src/main/cpp/$h.hpp > /tmp/base25/$h.hpp; done
for inc in /tmp/base25 app/src/main/cpp; do
  for f in scan_bench noise_bench frame_test ink_test tone_test; do
    g++ -std=c++17 -O2 -I"$inc" app/src/test/cpp/$f.cpp -o /tmp/$f && /tmp/$f --check
  done
done
g++ -std=c++17 -O2 app/src/test/cpp/document_test.cpp -o /tmp/document_test && /tmp/document_test
```

ink_test devolve 1 na base e 0 no candidato. 131 XML e referências verificados estaticamente e 449 IDs intactos. OpenJDK 21.0.13, wrapper 9.3.1 não instalado. Cada tarefa Gradle abaixo devolveu 1 antes da configuração com java.net.SocketException Network is unreachable ao obter gradle-9.3.1-bin.zip. adb devices -l devolveu 127. Sem instrumentação executada, APK, medição de tamanho ou confirmação Kotlin/JNI. A correcção local de LensFeedback do titular não estava disponível para comparação.

## O que deves experimentar na aplicação

No Windows com SDK 36, NDK 30.0.16248370, CMake 4.1.2, cache Gradle e A06 autorizado, executar após aplicar o incremento. Se a cache não existir, a primeira resolução precisa de rede. Não desinstalar para contornar assinatura diferente.

```powershell
Set-Location 'C:\WORK\Projectos\Personal\SCAN-New'
adb devices -l
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease :app:assembleDebugAndroidTest --offline --no-configuration-cache
if ($LASTEXITCODE) { throw 'Parar antes de instalar' }
Get-ChildItem app\build\outputs\apk -Recurse -Filter *.apk | Select-Object Name,Length
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell setprop log.tag.ScanTiming DEBUG
adb shell am start -W -n com.intellectus.scwn/.MainActivity
adb logcat -v time ScanTiming:D '*:S'
# Ctrl+C depois da sequência
adb shell dumpsys gfxinfo com.intellectus.scwn framestats
adb shell dumpsys meminfo com.intellectus.scwn
adb shell setprop log.tag.ScanTiming INFO
```

Apenas em dispositivo de ensaio isolado, sem dados reais, usar .\gradlew.bat :app:connectedDebugAndroidTest --offline --no-configuration-cache. O teste de fotografia exige ainda -Pandroid.testInstrumentationRunnerArguments.cameraFixture=true e permissão concedida. Não partilhar Logcat integral.

1. Sem trabalho por guardar, abrir pelo launcher a frio, com processo residente e pelos recentes. Filmar dez vezes por tema. Falha se duplicar marca, piscar ou bloquear.
2. Entrar em Scanear, testar recusa e concessão da câmara. Alternar flash suportado, som, temporizador e zoom por pinça. Registar atrasos ou estado divergente.
3. Focar centro e extremos. Arrastar o sol, voltar a tocar. Deve haver mudança real e reset, sem linha dentro do sol nem disparo de foco no arrastamento.
4. Na barra superior tocar em Auto ou MP. Seleccionar uma dimensão, disparar, adicionar página e reabrir o menu. Anotar pedido, valor negociado, último JPEG e bytes do log. Repetir em Auto. Falha se uma opção bloquear a captura ou desaparecerem páginas.
5. Fotografar a mesma folha fictícia com texto pequeno, caligrafia, carimbo e cores no SCAN e Samsung. Usar suporte, mesma distância, luz e enquadramento, sem flash, zoom ou filtro. Comparar JPEGs originais a 100%, orientação EXIF, bytes, reflexos e leitura. Se não houver acesso ao original privado pelo Device Explorer na variante debug, registar só dimensões e prévia como evidência parcial.
6. Repetir com fundos claro e escuro, sombra, perspectiva, cartão e livro. Apontar para teclado e parede. Medir tempo até contorno estável, observar perda da folha e verificar disparo manual sem contorno. Falha se prender uma borda interior ou disparar repetidamente.
7. Arrastar quatro cantos e arestas, comparar lupa e marca, testar redetecção e imagem inteira. Verificar ângulos 0/30/45/90/180/270, passagem 359–0, cancelar, confirmar e histórico. Não perder partes do recorte.
8. Capturar duas páginas. Dispensar convite e testar novamente noutra sessão activando contínua. Adicionar três páginas, voltar ao individual, eliminar uma. Conferir contador, miniaturas, snap, zoom e pan sem mudança de página.
9. Sair em cada ecrã. Confirmar aviso compacto e três acções verticais. Cancelar, voltar e tocar fora preservam tudo. Guardar e retomar. Descartar sessão fictícia, reabrir Scanear e recuperar antes de dez minutos. Repetir após dez minutos sem recuperar. Falha se oferecer dados expirados ou perder outras sessões.
10. Nos três círculos comparar oito filtros por pressão, brilho, contraste, saturação, nitidez e intensidade. Aplicar a uma página, selecção e todas. Confirmar carimbos e linhas finas, rodar dispositivo e reabrir rascunho. Testar interrupção e espaço reduzido em ambiente de ensaio.
11. Repetir com fonte grande, TalkBack, idiomas disponíveis, claro/escuro, animações desligadas, modo avião e 30 páginas. Navegar pelo Início e Criar. Enviar apenas revisão, passos, tempos, medidas e imagens fictícias. Registar qualquer corte, flash, encerramento, bloqueio ou crescimento persistente da memória.

Todos os ensaios físicos estão pendentes.
