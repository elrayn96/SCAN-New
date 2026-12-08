# POC-15 | redaction

**Estado.** Texto nativo simples removido no host; imagens, OCR e revisões incrementais pendentes.

**Candidatos.** Reescrita, sanitização de objectos e fallback raster seguro.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Inserir sentinelas de teste em texto nativo, OCR, raster, XObjects partilhados, metadata e revisão incremental. Aplicar censura, exportar para novo ficheiro e verificar por dois extractores independentes, streams e render.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** Ausência de sentinela na informação removida, preservação fora da região, nenhuma revisão antiga recuperável. Verificar partes ocultas e utilizadores de objectos partilhados.

## Ensaio de host

Executar `python3 ../host_suite.py` a partir desta pasta, conforme [dependências](../README.md). O script corre a suite e o cenário correspondente consta da sua saída JSON.
