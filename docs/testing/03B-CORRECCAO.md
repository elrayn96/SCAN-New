# 03-B | Correcção local em avaliação

Base limpa 9d1a939, feat/phase-03b-crop. PR 12 sem actualização. Nenhuma alteração à main, feat/mvp, dependências, permissões, idiomas, ABI ou roadmap. Mantêm-se os critérios funcionais e a necessidade de validação no SM-A065F.

## Evidência e decisões

- **Detecção.** O motor anterior dependia de gradientes a partir de 22 e extremos diagonais de componentes. Uma diferença de 16 pode ficar abaixo do limiar e perto de 45 graus dois extremos podem corresponder ao mesmo vértice. Na bancada perdeu a diagonal, a folha de baixo contraste e o fundo texturado. Aceitou um pequeno painel escuro. Estas causas explicam limitações do motor. Falta isolar a contribuição da óptica, exposição, orientação e zoom no telefone.
- **Alternativas.** Canny com morfologia e Douglas-Peucker pode fechar interrupções mas também juntar texto. Hough e intersecções toleram limites descontínuos mas multiplicam hipóteses em grelhas. Threshold adaptativo ajuda em sombras e fragmenta interiores impressos. Refinamento subpixel exige bordas já correctas. Um segmentador leve exigiria pesos, licença e medições ARM. Preferi experimentar primeiro o motor existente sem importar código. As alternativas não foram cronometradas.
- **document.hpp.** Gradiente mínimo 13, segunda passagem por regiões acima da média mais cinco, extremos diagonais e axiais, convexidade, área, 32 amostras por lado, continuidade, contraste e coerência de polaridade. Pesos e limiares são decisões experimentais. Área inferior a 13% ou painel escuro inferior a 24% pode rejeitar recibos reais. Ecrãs brilhantes rectangulares continuam ambíguos. Confiança é pontuação heurística. O conjunto usado para ajuste não mede generalização.
- **LivePage, ScanMath, PageImage.** Mantidos CameraX KEEP_ONLY_LATEST, executor, viewport comum, plano Y com strides e cropRect, rotação e fecho em finally. Reutilização de buffers, intervalo 60–160 ms, dois quadros concordantes, suavização dependente do movimento, rejeição após 220 ms e expiração visual a 320 ms. Abaixo de 0,70 não mostrar. Para automático exigir pelo menos 0,78 e os controlos prévios de estabilidade e qualidade. Baixa confiança e ausência partilham a saída manual. Reanálise independente do JPEG orientado por EXIF até 480 px em vez de transplantar coordenadas do visor. Mantém edição inicializada e imagem inteira se não detectar. Não reduz a resolução de captura.
- **LensFeedback, ScanControls.** A exposição separada do alvo dificultava conhecer a sua função. Anel de 56 dp, sol e linha da mesma extensão útil, reposição neutra por toque, limites assimétricos e respostas antigas ignoradas. O foco usa a fábrica de pontos do PreviewView. A margem do flash é 8 dp. Sem compensação suportada não há régua de exposição. Temporizador, som e modos preservados. Hardware por medir.
- **CropEditor, AngleRuler.** O slider tinha extremos e a prévia podia representar apenas a parte rectificada. Agora a régua Canvas com OverScroller move-se sob a marca fixa. A fotografia inteira e a máscara usam a matriz existente. O ajuste abre no ângulo guardado e o atalho de quarto de volta propõe mais 90°. Cancelar abandona o estado temporário. Mantidos histórico por gesto, coordenadas normalizadas, lupa com a mesma transformação e rectificação projectiva. Retirado apenas o botão de espelho. Não foi demonstrado que toda a área escurecida na captura a 270° fosse um erro de matriz. Uma selecção parcial também roda.
- **ReviewStrip.** Três posições em vez de uma imagem fixa ou uma lista de bitmaps completos. Vizinhos até 800 px, ampliação até 5x e gesto multitoque reservado à exploração. Miniaturas recuperam edições e descartam respostas antigas. A prévia central mantém o orçamento anterior. Verificar pressão de memória, mudanças rápidas e documentos estreitos no aparelho.
- **ScanActivity.** Reutilizado o modal comum com capa, contagem e rascunho local. Superfície tonal a 4% da cor escolhida, contraste do botão e largura dos textos medidos. Evitou-se blur. O rascunho depende da gravação dos metadados. Descarte limitado à sessão. Não foi introduzido arquivo permanente.
- **LaunchBrand, MainActivity e recursos.** A marca do sistema era transparente e o bloco de texto deslocava o centro do ícone na Activity. Marca oficial centrada a 96 dp nas janelas de entrada e na aplicação, texto separado, saída sem espera fixa e construção inicial das definições adiada. Android 12+ controla a máscara e o instante da transição. O launcher Samsung, TTID, TTFD e eventuais flashes continuam por medir. Não se inferiu a implementação interna do WhatsApp.
- **HomeScreen.** O fundo lido transparente variava com o popup. Agora termina na superfície normal explícita. Mantidos contorno, matiz semântica escura, estado acessível e transição das não lidas. Verificar temas e cores personalizadas.

## Fontes consultadas

- [CameraX análise](https://developer.android.com/media/camera/camerax/analyze), [coordenadas e EXIF](https://developer.android.com/media/camera/camerax/transform-output), [CameraControl](https://developer.android.com/reference/androidx/camera/core/CameraControl).
- [Contornos e contrastes](https://arxiv.org/abs/2008.02615), [OpenCV](https://docs.opencv.org/4.x/), [exemplo público](https://github.com/Ozdemiroguz/document_scan/blob/main/README.md).
- [Desenho](https://developer.android.com/develop/ui/views/layout/custom-views/custom-drawing), [OverScroller](https://developer.android.com/reference/android/widget/OverScroller).
- [Splash](https://developer.android.com/develop/ui/views/launch/splash-screen), [migração](https://developer.android.com/develop/ui/views/launch/splash-screen/migrate), [AndroidX](https://android.googlesource.com/platform/frameworks/support/%2B/4c8f26482c4c4d136e75e327730914e6388c0373/core/core-splashscreen/src/main/java/androidx/core/splashscreen/SplashScreenViewProvider.kt), [discussão sobre o ícone](https://stackoverflow.com/questions/69812590/android-12-splash-screen-icon-not-displaying).

## Bancada Linux

scan_bench.cpp, g++ C++17 -O2, 288×216, 30 repetições de cada imagem. Mesma fonte de teste com o cabeçalho da base e o actual. Dez quadriláteros anotados sintéticos com inclinação, proporções, contraste, textura, gradiente e sombra. Cinco negativos incluem folha truncada, plano uniforme, grelha, painel e riscas. Acerto exige confiança ≥0,70 e IoU ≥0,85. IoU rasterizada média com zero nas ausências. Erro médio dos cantos por diagonal apenas nos detectados, melhor correspondência cíclica.

| Medida | Base | Revisão |
|---|---:|---:|
| Acertos | 7/10 | 10/10 |
| Falsos positivos | 1/5 | 0/5 |
| IoU | 0,6941 | 0,9910 |
| Erro | 0,278% | 0,250% |
| p50 / p95 ms | 0,235 / 0,797 | 0,812 / 1,294 |
| Pico RSS do processo KiB | 1920 | 2176 |

Repetição com --check passou a 0,827 / 1,486 ms. O ganho sintético teve custo de CPU e memória. Não inclui JNI, câmara ou UI. Não há frequência efectiva, medições ARM nem conclusão sobre metas de 100/200 ms. document_test.cpp com UBSan passou 15 verificações. Análise estática de 123 XML e referências, 449 IDs intactos. Inventário de métodos Kotlin passou de 77 para 80 unitários e de 52 para 53 instrumentados. Não corresponde a execução. Gradle 9.3.1 sem cache e rede indisponível antes de testDebugUnitTest, lintDebug, assembleDebug, assembleRelease e assembleDebugAndroidTest. Sem ADB, emulador, APK, captura ou tamanho comparativo.

## O que deves experimentar na aplicação

Todos os cenários estão pendentes para depois da compilação e instalação. Usa documentos de teste sem dados pessoais.

1. **VM-01** Início → Scanear. Enquadra uma A4 sobre mesa escura e inclina devagar. Repete em fundo claro, com sombra e pouca luz. Os quatro lados devem seguir a perspectiva. Repara se o contorno salta para o texto ou abandona uma margem.
2. **VM-02** Retira a folha e aponta para parede, teclado e tecido. O contorno deve desaparecer e o disparador continuar disponível. Um rectângulo persistente ou disparo espontâneo é falha.
3. **VM-03** Toca numa palavra ao centro e junto ao limite inferior. Desliza o sol nos dois sentidos. A luminosidade deve mudar sem refocalizar. Outro toque deve centrar a exposição. O círculo fica no alvo e a linha cabe no visor. Assinala cortes ou respostas atrasadas.
4. **VM-04** Captura uma folha inclinada com marcas A–D. Arrasta cada canto e depois as quatro pegas laterais. A lupa deve centrar a marca e os lados manter a inclinação. Desfaz e refaz um gesto longo. Saltos, cruzamentos ou vários passos por gesto são falhas.
5. **VM-05** No recorte toca nos ajustes de ângulo. Com texto assimétrico, traz 30°, 45°, 90° e 270° para a área visível e toca nos traços. Cruza 359°/0° nos dois sentidos. Procura saltos, deformação ou separação entre foto e máscara. Cancela, volta a abrir, confirma, desfaz e refaz. O ângulo guardado deve acompanhar a página.
6. **VM-06** Fotografa cinco páginas numeradas e toca em Rever e editar. Desliza até à terceira. Devem espreitar as vizinhas. Amplia e explora o texto sem mudar de página. Reduz, muda pela miniatura, adiciona e elimina uma página de teste. Contador, destaque e edições devem concordar.
7. **VM-07** Com três páginas toca em fechar. Avalia capa, contagem, hierarquia e clareza. Cancela e continua. Guarda como rascunho e retoma em Scanear. Descarta apenas outra sessão descartável. Perder alterações ou afectar outros documentos é falha.
8. **VM-08** Abre pelo ícone após paragem completa, depois regressa do segundo plano. Repete em claro e escuro. Observa marca, nome, rodapé Intellectus e continuidade. Assinala flash, deformação, repetição ou espera.
9. **VM-09** No sino do Início compara as linhas. Toca na não lida. Contorno e tom mais escuro devem desaparecer sem fechar o popup ou desvanecer o texto.
10. **VM-10** Com fonte ampliada e cor personalizada percorre câmara, recorte, régua, revisão e saída. Avalia símbolos, contraste, alinhamento e resposta. Procura textos truncados, botões difíceis de tocar ou indicadores invisíveis.
11. **VM-11** Com uma folha quadriculada testa zoom normal e ampliado. Compara as marcas junto às margens do visor com a foto inteira e a revisão. Regista deslocações consistentes, sobretudo depois de uma rotação.
