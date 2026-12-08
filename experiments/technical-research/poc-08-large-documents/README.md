# POC-08 | large-documents

**Estado.** PDF host de 500 páginas simples em memória executado; staging e limites no alvo pendentes.

**Candidatos.** Writer página a página, staged intermediates e criação integral controlada.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Exportar conjuntos 1/10/50/100/500 páginas em 150/300 ppi. Interromper a cada fase e retomar. Testar pouco disco, processo morto e revogação de URI.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** PSS pico, ms/página, PDF final, espaço temporário, duplicações e dados recuperáveis.

## Ensaio de host

Executar `python3 ../host_suite.py` a partir desta pasta, conforme [dependências](../README.md). O script corre a suite e o cenário correspondente consta da sua saída JSON.
