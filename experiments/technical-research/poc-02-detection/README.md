# POC-02 | detection

**Estado.** Protocolo pendente de execução no ambiente Android.

**Candidatos.** Kotlin Sobel/contorno, OpenCV selectivo e INT8.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Criar anotação dos quatro cantos em pelo menos 30 imagens por condição da secção 06. Replay de luminância determinístico com mesma resolução e ROC; ensaiar estabilidade com sequências contínuas e mudanças de documento.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** IoU, erro de cantos, falso aceite, latência, FPS, cooldown, delta de APK; segregar branco/branco e fundo complexo.
