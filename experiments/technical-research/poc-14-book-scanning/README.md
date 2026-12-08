# POC-14 | book-scanning

**Estado.** Protocolo pendente de execução no ambiente Android.

**Candidatos.** Homografias, dewarp por linhas e rede quantizada.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Preparar livros sem PII com lombada plana, assimétrica, luz variável, poucas linhas e ilustração. Anotar divisor, linhas de referência e máscara. Comparar saída por página e fallback manual.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** Erro de divisor/linhas, CER, peso, latência, memória, continuidade e falhas.
