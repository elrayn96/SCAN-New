# POC-11 | database

**Estado.** FTS4 WAL medido no host com 10 000 linhas; fontes e Android pendentes.

**Candidatos.** Room FTS4, SQLiteOpenHelper e SQLite com FTS5.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Inserir conjuntos sintéticos de 1k/10k/100k documentos com texto latino e mandarim. Indexar incrementalmente, migrar versão e simular interrupção de escrita. Adaptar n-gramas e comparar relevância.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** p50/p95/pico RAM, bytes DB/WAL, integridade, recall, consistência e transacções concorrentes.

## Ensaio de host

Executar `python3 ../host_suite.py` a partir desta pasta, conforme [dependências](../README.md). O script corre a suite e o cenário correspondente consta da sua saída JSON.
