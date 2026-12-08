# POC-04 | filters

**Estado.** Amostra de host com NumPy e threshold global; variantes Android ainda por executar.

**Candidatos.** Kotlin, C++ scalar/NEON e GPU.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Preparar cenas com sombras, fundo colorido, quadro e manuscrito sintéticos. Executar presets e sliders idênticos, com e sem tiles de 512²; capturar timings completos de upload e readback.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** Latência, RAM, temperatura, perda de traço, artefactos entre tiles e impacto no CER.

## Ensaio de host

Executar `python3 ../host_suite.py` a partir desta pasta, conforme [dependências](../README.md). O script corre a suite e o cenário correspondente consta da sua saída JSON.
