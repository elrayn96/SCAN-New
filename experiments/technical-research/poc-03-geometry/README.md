# POC-03 | geometry

**Estado.** Amostra de host em Pillow, geometria uniforme; kernels Android e precisão ainda por executar.

**Candidatos.** Android Matrix, homografia própria e OpenCV.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Criar grelha e quatro pontos de referência; aplicar EXIF 1 a 8, crop, rotação e espelhamento; comparar previsão e saída original no API 26 e 36. Exercer quads degenerados e coordenadas clipping.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** Erro de reprojecção, similaridade de imagem, PSS, ms; comparar uma e várias reamostragens.

## Ensaio de host

Executar `python3 ../host_suite.py` a partir desta pasta, conforme [dependências](../README.md). O script corre a suite e o cenário correspondente consta da sua saída JSON.
