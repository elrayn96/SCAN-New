# Detecção de documentos

| Abordagem | Pipeline | Caso limite |
|---|---|---|
| Kotlin/Android | Luma, Sobel, normalização local, componentes ligados, ajuste de lados | Referência transparente para consumo, sujeita a ruído e contornos rompidos |
| OpenCV selectivo C++ | core/imgproc, blur, Canny, morphology, contours, approxPolyDP e Hough em fallback | Excelente para comparar protótipos; dimensão e 16 KiB devem ser comprovadas |
| Modelo quantizado + geométrica | Segmentador de baixa resolução e ajuste subpixel nos lados | Pode ajudar em branco sobre branco e fundos complexos; licença, domínio, custo e dataset em aberto |

Medir também OpenCV completo como comparação de custo. Otsu serve histograma bimodal, threshold local corrige iluminação variável, fecho morfológico liga segmentos e Hough é fallback orientado a linhas. Classificar candidato por cobertura, convexidade, proporção plausível, suporte contínuo por lado, contraste dentro/fora e consistência temporal. Penalizar corte pela borda, reflexo e cantos invisíveis. Calibrar score em validação separada e mostrar indicação qualitativa enquanto não houver probabilidade calibrada. Usar IoU, distância dos cantos normalizada pela diagonal, falsos positivos e tempo até captura.

Usar estados SEARCH, STABILIZING, READY, CAPTURING, COOLDOWN. Pontuar estabilidade por deslocamento normalizado, variação de brilho e movimento entre frames. Testar janela de ~400 ms como hipótese. Aceitar nova captura após remoção ou mudança sustentada do documento, com override manual. Corpus cobre branco/branco, fundos complexos, sombras, pouca luz, brilho, inclinação, clipping e amarrotados, livros, recibos, cartões e quadros. Em confiança baixa conservar crop manual. Fontes e licença em [39](39_SOURCES.md#visao).
