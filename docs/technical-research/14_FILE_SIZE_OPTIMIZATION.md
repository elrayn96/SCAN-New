# Tamanho de ficheiros

Perfis iniciais para exportações raster, sujeitos a corpus. PPI é resolução física da página e qualidade usa escala conceptual 0–100; evitar upscale e preservar vector de origem.

| Tamanho | PPI tecto de ensaio | JPEG inicial | Uso |
|---|---:|---:|---|
| Muito pequeno | 120 | 45 | Pré-visualização e partilha, com aviso se texto fino degradar |
| Pequeno | 150 | 60 | Documentos simples |
| Médio | 200 | 75 | Perfil inicial |
| Grande | 300 | 85 | Impressão e OCR com contraste delicado |
| Muito grande | fonte, sem upscale | 95 ou sem perdas | Arquivo conforme modo escolhido |

JPEG 4:2:0 para fotografias quando aceitável; preferir 4:4:4 ou sem perdas em cor de texto fino. PNG para PNG exportado e Flate interno para pixels/fontes adequados; WebP para imagens/miniaturas com suporte validado. CCITT G4 para binário. JBIG2 com substituição de símbolos fica excluído do fluxo documental. Só investigar JBIG2 lossless e JPEG 2000 se interoperabilidade e licenças justificarem. Deduplicar XObjects, subset de fontes com mapa Unicode, remover não referenciados e recomprimir fluxos elegíveis. Para PDFs nativos, manter objectos e aplicar optimização estrutural antes de considerar perdas.

Estimativa rápida com amostra estratificada de páginas e envelope fixo preliminar. Estimativa mais cara usa contagem de bytes em encode preliminar com cache por receita, e geração reaproveita bytes quando possível. Quantificar erro absoluto em MB, mediana/p90 da percentagem absoluta e viés por perfil com corpus independente. Margem real ainda desconhecida. Testar como hipótese inicial aviso quando intervalo calculado exceder ±20%, sem prometer essa precisão.
