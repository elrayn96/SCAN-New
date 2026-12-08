# POC-10 | downloader

**Estado.** Sondagem GitHub Releases parcial com dois HTTP 302 e timeouts no destino; estado final inconclusivo.

**Candidatos.** Sequencial, 2 segmentos e 4 segmentos.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Sondar Release URL e endpoint de asset, validar 206 final e Content-Range. Em servidor controlado simular 200, 206, 416, redireccionamento e representação alterada. Interromper segmento e reobter URL. Repetir em rede Wi-Fi limitada e estável.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** SHA-256 final, bytes retransmitidos, vazão, tempo e falhas por cenário; fallback quando Range não comprovado.

Executar `bash probe.sh` para repetir a sondagem de 16 bytes. Sucesso técnico exige HTTP 206 final, Content-Range começando em `bytes 0-15/`, exactamente 16 bytes e código de saída zero. Esta sondagem não estabelece que outros assets/CDNs se comportam da mesma forma.
