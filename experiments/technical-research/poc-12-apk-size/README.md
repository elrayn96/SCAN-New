# POC-12 | apk-size

**Estado.** Protocolo pendente de execução no ambiente Android.

**Candidatos.** APK mínimo por dependência de Câmara, UI, CV, OCR, PDF, persistência, online.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Fixar toolchain, compilar baseline e uma variante por dependência com chamadas activas e mesmos keep rules, depois combinações. Repetir ABI e universal. Medir ZIP e tempo de arranque do APK no dispositivo.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** Bytes por DEX/libs/assets/res, delta acumulado, 16 KiB, instalado e espaço em execução. Comparar 10 000 000 e 20 000 000 bytes.
