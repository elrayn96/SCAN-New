# POC-06 | handwritten-ocr

**Estado.** Protocolo pendente de execução no ambiente Android.

**Candidatos.** Reconhecedor por linha, end-to-end e baseline impresso.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Recolher manuscrito fotografado autorizado, estratificar por idioma e escritor, dividir antes de afinar modelos. Confirmar modelo e licença; comparar end-to-end e pipeline de linhas no API 26/36 com mesma resolução.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** CER/WER por idioma/escritor, cobertura, confiança, modelo e latência; manter em aberto quando o corpus faltar.
