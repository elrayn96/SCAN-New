# POC-05 | printed-ocr

**Estado.** Uma linha sintética inglesa testada em Tesseract host; cobertura pedida ainda por demonstrar.

**Candidatos.** Tesseract, ML Kit bundled e PP-OCR quantizado.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Fixar payload por versão e hashes, construir APK por motor e copiar dataset sintético validado por falantes. Testar primeira instalação em modo avião sem cache, 30 documentos por idioma como piloto e tabelas simples/complexas.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** CER, WER, caixas, ordem, F1 de estrutura, p95 e delta APK por ABI; reportar cobertura por idioma, incluindo Changana.

## Ensaio de host

Executar `python3 ../host_suite.py` a partir desta pasta, conforme [dependências](../README.md). O script corre a suite e o cenário correspondente consta da sua saída JSON.
