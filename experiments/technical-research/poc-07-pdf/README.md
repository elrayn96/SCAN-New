# POC-07 | pdf

**Estado.** Criação e leitura de PDF simples executadas no host; matriz de preservação ainda por verificar.

**Candidatos.** Android, PDFium/qpdf e PDFBox/alternativa.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Gerar corpus de PDFs nativos com links internos/externos, objectos vectoriais, anexos, duas fontes, campos homónimos, cifragem e assinaturas de teste. Exercitar todas as operações de 12 e comparar árvore, texto e render.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** Invariantes por operação, artefactos visuais, validade de assinatura, objectos retidos e tamanho. Abrir com leitor independente.

## Ensaio de host

Executar `python3 ../host_suite.py` a partir desta pasta, conforme [dependências](../README.md). O script corre a suite e o cenário correspondente consta da sua saída JSON.
