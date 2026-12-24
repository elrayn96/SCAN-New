# 03-B · Revisão de 21 de Dezembro de 2026

Base 9fea447 da branch feat/phase-03b-crop, incluindo os diagnósticos anteriores do titular. As cópias locais anteriores tinham SHAs diferentes mas conteúdo de aplicação igual. Trabalho isolado em fix/03b-scan-review. Não republicar os ficheiros de history. As imagens de referência são propostas de composição e não constituem dados anotados de precisão ou evidência do resultado desta revisão.

## Auditoria e intervenções

1. ScanControls apresentava dez escolhas sublinhadas. Deslizar só deslocava a lista. Agora o centro selecciona uma de quatro famílias e um segundo toque abre os subtipos. Cartões inclui BI, carta e passaporte. Documentos inclui Scan/PDF, documento, livro e quadro. Recibos inclui cartões de visita. Fotografias mantém o modo próprio. Os dez índices originais continuam nos JPEGs de sessão. O agrupamento não implementa frente e verso, dimensões físicas ou tratamento de livros ainda não executados pelo motor. A velocidade de lançamento foi reduzida a um terço e limitada. Medir a sensação no A06.
2. LivePage já usava KEEP_ONLY_LATEST, executor, plano Y e finally para fechar ImageProxy. O passo inteiro anterior perdia parte da margem e variava muito de resolução. Com 640×480 sem corte daria 213×160. Agora seriam 288×216, amostrando as duas extremidades do cropRect com strides, antes da transformação por rotação. São exemplos calculados. A resolução negociada depende do aparelho. Há uma escrita do plano reduzido, GetByteArrayElements pode copiar no JNI e o resultado contém 11 floats. O intervalo adaptativo de 60–160 ms não garante uma frequência efectiva. O visor partilha ViewPort com a foto. Após captura usa-se a imagem orientada por EXIF e análise independente até 480 px. Nenhuma alteração à régua ou ao algoritmo de perspectiva.
3. document.hpp antes privilegiava componentes de gradiente forte ou regiões claras. Na bancada perdia o papel de contraste 8 e preferia uma moldura interior de contraste alto. Agora tenta uma componente de bordas fracas em cenas esparsas e exige continuidade e inclusão da candidata interior. Se ainda falhar, tenta médias 2×2, expansão de contraste e valida os quatro lados na luminância original. Limite de confiança 0,76 nessas propostas impede o obturador automático que exige 0,78. Abaixo de 0,70 fica o controlo manual. A confiança é heurística. Superfícies rectangulares lisas podem ser indistinguíveis do papel. Movimento, desfocagem e luz instável ainda podem interromper a confirmação temporal.
4. CropEditor relia o JPEG, repetia a detecção e voltava a rectificar até 4096 px ao seleccionar uma página. ReviewCache limita a LRU a 1/8 do heap, máximo 24 MiB, com chave Shot, PageEdit e dimensão. Memoriza até 256 propostas incluindo ausências, antecipa duas vizinhas e posterga detalhe até zoom superior a 1,4×. As miniaturas pedidas limitam-se à janela visível e margem. onTrimMemory esvazia a cache de imagens. As imagens ainda visíveis e as operações transitórias não estão incluídas nesse limite. Após expulsão ou recriação pode haver nova descodificação. Permanece I/O de pequenos metadados na UI. Não há dados físicos de fluidez ou RAM.
5. Historial no topo ao lado do contador para não bloquear cantos. Mantidos comandos inferiores com ícones, pega lateral, lupa e botão sem seta. Miniaturas numeradas e adição com tracejado. Interruptor de digitalização contínua desde a segunda página, em vez de uma pergunta alta. Activar regressa à câmara. Desactivar permite rever cada captura. Verificar com fonte grande e em paisagem.
6. LensFeedback preserva 56 dp, neutralização e compensação CameraX. Dois segmentos e sol que roda proporcionalmente ao gesto. CreationDock intercepta deslocação ascendente dominante de 32 dp iniciada dentro da barra acima da margem inferior do sistema. Usa o mesmo CreateSheet.
7. ScanActivity usa até três miniaturas reais sobrepostas, título e contagem, recuperação por Scanear e descarte limitado à sessão. Guarda depois de escrever edições, índice e preferências. Não foi acrescentada retenção ou sincronização. Verificar erros de disco e recuperação real.
8. No Android 12+ havia o ícone nativo seguido de uma camada da Activity com nova marca. Agora o sistema apresenta o ícone adaptativo oficial sem camada adicional nem atraso. Isto abdica dos textos personalizados de arranque nessas versões. Android 8–11 mantém composição existente. Mantido setTheme antes de super.onCreate. Sem AndroidX core-splashscreen adicional. Não se conhece a implementação interna do WhatsApp nem se confirmou a causa no launcher Samsung.
9. HomeScreen usa sino e documento em estados distintos, mantendo realce, transição e leitura sem fechar. Identificados popup local, avisos no visor, banner, AlertDialog e Toast. Não foram identificados canais Android, progressos do sistema ou Snackbars activos a alterar. Não se introduziram notificações fictícias. Toasts e mensagens funcionais existentes preservados.

## Investigação e alternativas

- [CameraX](https://developer.android.com/media/camera/camerax/analyze), [ImageAnalysis](https://developer.android.com/reference/androidx/camera/core/ImageAnalysis), [discussão 639](https://github.com/android/camera-samples/discussions/639). Prioridade ao quadro recente, sem bloquear a prévia. Relatos não substituem medições.
- [Bordas e contraste](https://arxiv.org/abs/2008.02615), [exemplo móvel](https://github.com/zynkware/Document-Scanning-Android-SDK). Canny e aproximação poligonal dependem de contornos conectados. Hough e LSD toleram lacunas mas geram combinações em grelhas. Cor exige crominância e mais tráfego. Optou-se por duas escalas de intensidade com confirmação no original. Não se cronometraram as alternativas nem se incorporou código externo.
- [LRU](https://developer.android.com/reference/android/util/LruCache), [bitmaps](https://developer.android.com/topic/performance/graphics/load-bitmap). Cache de RAM em vez de duplicar documentos no armazenamento.
- [Splash](https://developer.android.com/develop/ui/views/launch/splash-screen), [migração](https://developer.android.com/develop/ui/views/launch/splash-screen/migrate), [AndroidX](https://developer.android.com/reference/androidx/core/splashscreen/SplashScreen), [AOSP](https://android.googlesource.com/platform/frameworks/base/%2B/a4c6d8f82897), [Samsung Motion](https://developer.samsung.com/one-ui/motion/basic.html), [relato sobre o launcher](https://stackoverflow.com/questions/69812590/android-12-splash-screen-icon-not-displaying), [TTID e TTFD](https://developer.android.com/topic/performance/vitals/launch-time), [diálogos](https://developer.android.com/develop/ui/views/components/dialogs).

## Medições locais reproduzíveis

Linux g++ C++17 -O2. Na raiz executar em bash com a base disponível.

```bash
base=$(mktemp -d)
git show 9fea447:app/src/main/cpp/document.hpp > "$base/document.hpp"
for h in "$base" app/src/main/cpp; do
  for b in scan_bench noise_bench; do
    g++ -std=c++17 -O2 -Wall -Wextra -Werror -I"$h" app/src/test/cpp/$b.cpp -o "$base/$b"
    "$base/$b"
  done
done
"$base/scan_bench" --check
g++ -std=c++17 -fsanitize=undefined app/src/test/cpp/document_test.cpp -o "$base/test" && "$base/test"
```

20 cenas sintéticas de 288×216, 30 repetições por cena. Incluem folha, cartão, recibo estreito, livro com dobra, inclinação, fundo claro, sombra, textura, moldura interior, painel escuro, grelha, riscas, plano uniforme e folha truncada. Limiar de acerto IoU ≥0,85 e confiança ≥0,70. Média IoU com zeros nas ausências. Erro médio dos cantos por diagonal nos detectados com correspondência cíclica.

| Métrica | Base | Revisão |
|---|---:|---:|
| Acertos em 15 | 13 | 15 |
| Ausentes / mal localizados | 1 / 1 | 0 / 0 |
| Falsos positivos em 5 | 0 | 0 |
| IoU | 0,89677 | 0,99185 |
| Erro | 0,867% | 0,241% |
| p50 em ms, três execuções | 1,062 / 0,955 / 1,025 | 0,973 / 0,975 / 0,998 |
| p95 em ms | 3,086 / 1,556 / 2,015 | 1,842 / 2,971 / 1,953 |
| Pico RSS do processo | 2176 KiB | 2176 KiB |

Sem conclusão robusta de aceleração. Outra execução da revisão atingiu p95 de 4,726 ms. Segunda bancada de 240 cenas com ruído e iluminação variável, 60 por grupo, tolerância 5 px por coordenada. Contraste 8 passou de 0 para 27 acertos. Houve 33 ausências. A expansão sem rever o original tinha produzido 9 localizações erradas, removidas pela verificação final. Contrastes 20 e 80 mantiveram 60/60 cada. Sem papel, 0/60 falsos positivos nas duas versões. São testes de desenvolvimento usados no ajuste, sem validade estatística para o aparelho.

15 verificações UBSan aprovadas. ASan+UBSan passou sem pesquisa de fugas. LeakSanitizer falhou sob ptrace. 122 XML e referências verificados. 449 IDs inalterados. Inventário 81 unitários e 55 instrumentados, execução Android pendente. As tarefas testDebugUnitTest, lintDebug, assembleDebug, assembleRelease e assembleDebugAndroidTest pararam no download do Gradle 9.3.1 sem cache/rede. Sem ADB, APK, TTID, TTFD ou captura real.

## Plano opcional, sujeito a aprovação

Primeiro avaliar 120 cenas locais inéditas, sem documentos pessoais. Usar 20 de cada grupo (folha, cartão fictício, talão inventado, livro, foto impressa e negativos). Variar mesa, perspectiva, sombra, zoom e luz. Anotar em CVAT local os quatro cantos no sentido horário desde o superior esquerdo, ausência e truncagem. Separar por documento e ambiente, nunca por frame vizinho. Se persistirem erros, testar um piloto de 1200 cenas com divisão 70/15/15, mantendo as 120 finais fora do treino. Quantidade experimental a rever pelas curvas de aprendizagem.

[SmartDoc 2015 Challenge 1](https://smartdoc.univ-lr.fr/smartdoc-2015-challenge-1/smartdoc-2015-challenge-1-dataset/) indica CC BY 4.0 com atribuição. [DocAligner](https://github.com/DocsaidLab/DocAligner) declara Apache-2.0 no repositório. Verificar pesos e dados separadamente antes de qualquer redistribuição. Comparar regressão de cantos com classe de ausência, máscara compacta e proposta híbrida verificada pelas bordas. Treinar localmente, calibrar INT8 com amostras representativas, comparar com FP32 e C++ em ARM32/64, medindo erros, tamanho adicional de runtime e pesos, RAM, energia e aquecimento em 10 minutos. Sem modelo ou dependência adicionada. Participação opcional do titular limitada à recolha de cenas anónimas. Sem envio externo.

## O que deves experimentar na aplicação

Todos pendentes no A06. Usar páginas sem dados pessoais.

1. Em Início desliza para cima a partir de um ícone da barra. Deve abrir Criar uma vez. Compara com tocar no +. Um toque normal ou deslize lateral não deve abrir o painel.
2. Em Scanear desliza devagar entre as quatro famílias. A central deve ficar destacada sem sublinhado. Toca numa lateral e depois na central para escolher Livro, BI ou cartão de visita. Observa se salta opções.
3. Enquadra uma A4 com uma moldura interior, um recibo e um livro. Repete em mesa clara, escura e com sombra. Inclina e aproxima. Compara os quatro cantos do visor e da foto. Em teclado, monitor e tecido procura falsos contornos. Com incerteza deve continuar possível fotografar e ajustar à mão.
4. Toca no texto e arrasta o sol. Verifica mudança de luminosidade, alinhamento, rotação e reposição ao tocar noutro ponto, inclusive perto das margens.
5. Ajusta um lado inclinado e um canto. Observa lupa e inclinação. Usa desfazer/refazer no topo. Na régua cruza 359° e confirma 270°. Verifica que a máscara acompanha a foto.
6. Depois da segunda folha activa Digitalização contínua. Fotografa páginas numeradas. Em Rever e editar alterna por gesto e por miniatura. Compara cinco e vinte páginas, regressa à primeira, amplia e explora. Procura pausas, páginas trocadas, perda de nitidez ou alterações perdidas.
7. Fecha com três páginas. Avalia capas, título e acções em fonte grande. Cancela, depois guarda e retoma em Scanear. Descarta apenas uma sessão descartável.
8. Abre pelo launcher após paragem completa. Regressa do segundo plano. Compara claro e escuro. Procura duplicação ou salto do ícone. No sino abre uma linha por ler e avalia o contraste e a passagem a lida.

Para diagnóstico opcional, ligar adb shell setprop log.tag.ScanTiming DEBUG e observar adb logcat -s ScanTiming. t é o instante de amostragem em ms, yUs é o tempo de cópia e jniUs inclui a chamada nativa. Desactivar com adb shell setprop log.tag.ScanTiming INFO. Comparar adb shell dumpsys meminfo com.intellectus.scwn e adb shell dumpsys gfxinfo com.intellectus.scwn framestats nas duas sessões. Sem fotografias nos registos. Não inferir tempo até estabilização a partir da latência isolada.
