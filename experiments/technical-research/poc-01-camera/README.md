# POC-01 | camera

**Estado.** Protocolo pendente de execução no ambiente Android.

**Candidatos.** CameraX, Camera2 e captura simples.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Aplicar os comandos de 03. Construir três variantes com mesma resolução, preview e temporização; automatizar 30 ciclos de bind, primeiro frame, toque autofocus e captura por variante. Alternar rotação, torch, zoom e condições de luz. Testar analyzer com stride/padding e perda de foco.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** ms até primeiro frame e gravação, FPS, frames descartados, PSS, falhas, calor; seleccionar variante funcional mais leve.
