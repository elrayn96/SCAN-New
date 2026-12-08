# Motor PDF

D = capacidade documentada relevante. P = parcial/API recente ou combinação. V = validar preservação com POC. — = fora do âmbito principal. A matriz descreve bibliotecas de origem; cada wrapper Android pode expor um subconjunto.

| Operação | PdfRenderer | PdfDocument | PDFium | qpdf | PDFBox | MuPDF | PoDoFo |
|---|---|---|---|---|---|---|---|
| Renderizar | D 21+ | — | D | — | D desktop, V Android | D | — |
| Criar páginas e dimensões / em branco | — | D | D edição | P | D | D | D |
| Junção/divisão/extracção/reordenação/inserção/eliminação | — | — | P/V | D/V | D/V | D/V | D/V |
| Rodar página nativa | — | P desenho | D | D | D | D | D |
| Manipular objectos | — | P Canvas | D/V | D/V | D | D | D |
| Texto nativo, vector, imagens | P render/texto API 35 | D criação/V extracção | D | V preservar | D | D | D |
| Hiperligações, formulários e marcadores | P API 35, V | — | P/V | V | D/V | D/V | P/V |
| Anotações | P API 35+ dependente de operação | P desenho | D/V | V preservar | D/V | D/V | P/V |
| Encriptação e metadados | P API 35 para abrir protegido; V | — | P/V | D AES e objectos | D | D | D/V |
| Pesquisa/selecção | P API 35 | — | D | — | P extracção | D | P extracção |
| Optimização/compressão | — | P implementação | P | D streams/limpeza | P | D | P |
| Assinatura CMS/PAdES | — | — | P leitura | V preservação | D CMS com provedor/V PAdES | P/V | P/V |
| Censura que elimina conteúdo | — | — | P objectos/V | P reconstrução/V | P edição/V | D API/V | P edição/V |

Proposta de composição: PdfRenderer para thumbnails básicos, PDFium ou equivalente se a leitura no API 26 exigir pesquisa e selecção, e qpdf para transformação estrutural de páginas. PDFBox Android é candidato à camada de criação avançada e assinatura se um port mantido vencer os gates; as classes desktop não são garantia de Android. PoDoFo é alternativa de manipulação C++ com análise LGPL de ligação/distribuição; MuPDF exige cumprimento AGPL ou licença comercial. Evitar manter três motores sem ganhos demonstrados. PdfDocument serve criação simples. Geração de OCR pesquisável exige texto extraível, fontes e alinhamento testados.

Preservar páginas existentes como referência a objectos fonte. Testar formulários com campos homónimos, destinos internos, Outline, links URI, fontes, dimensões, marcadores, anexos, transparência, layer e vectores após cada mutação. Somar comparação semântica ao render. Junção, divisão, novas assinaturas e regravações alteram contexto/ByteRange; tratar assinaturas existentes como potencialmente afectadas e exibir aviso antes da mutação. Avaliar DocMDP e revisão assinada separadamente. Ver [fontes](39_SOURCES.md#pdf).

## Como avançar

O gate é preservar a semântica sem rasterizar o documento importado quando a operação for estrutural. Preferir edição de páginas por qpdf. Censura é um modo distinto com validação de sanitização.
