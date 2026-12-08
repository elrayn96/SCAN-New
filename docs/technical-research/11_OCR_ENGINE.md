# OCR offline

| Solução | Cobertura candidata | Limites e validação |
|---|---|---|
| ML Kit Text Recognition v2 bundled 16.0.1 Latin e Chinese | Linhas, blocos, elementos e geometria a partir da imagem | Modelo disponível ao instalar, ~4 MB por script e arquitectura declarado pelo fornecedor. Medir delta real para ambos scripts e ABIs. Changana, manuscrito fotografado e tabelas exigem evidência própria |
| Tesseract 5 + tessdata_fast + Leptonica | Idiomas oficiais eng/por/fra/deu/spa/chi_sim e chi_tra se aprovado; layout e caixas via API, TSV ou hOCR | Integrar Android e verificar ABI/licenças. Modelo por não comprova precisão por variante; perfis de Changana e manuscrito em aberto |
| PP-OCR mobile + LiteRT ou ONNX Runtime reduzido | Detector + orientação opcional + reconhecedor Latin/Chinese, quantização e runtime por operadores | Validar exportação e equivalência numérica; dependência do runtime e licença de cada peso. ONNX Runtime e LiteRT executam modelos e precisam de pipeline OCR |
| Modelo especializado manuscrito / tabela | Polígonos de linhas, reconhecimento contextual e estrutura de células | Peso, idade do hardware, licença de treino e fontes de dados são gates. Digital Ink consome traços de caneta e não preenche este caso |

| Idioma | Impresso | Manuscrito fotografado |
|---|---|---|
| Português de Moçambique | por ou Latin; validar nomes, léxico e formulários locais | corpus moçambicano e CER/WER a medir |
| Português de Portugal | por ou Latin; validação separada e léxico próprio | corpus separado |
| Inglês | eng ou Latin; ensaio sintético de uma linha no host | validação em fotografias |
| Francês | fra ou Latin; diacríticos | por demonstrar |
| Changana | explorar corpus autorizado, caracteres, léxico, normalização e fine-tuning; hipótese sem suporte verificado | por demonstrar, requer dados de escrita |
| Alemão | deu ou Latin; diacríticos, ß e composição | por demonstrar |
| Mandarim | chinês simplificado candidato, confirmar cobertura de tradicional e texto vertical | corpus e modalidade por demonstrar |
| Espanhol | spa ou Latin; acentos e pontuação | por demonstrar |

Interface OcrEngine produz página → bloco → linha → palavras/grafos, polygons em espaço da página, confiança por fonte, idioma estimado após transcrição e ordem de leitura. Separar detecção, reconhecimento, orientação e layout. Tabelas exigem reconstrução de grelha/células, métricas de estrutura e correcção manual. Permitir edição sem perder mapeamento e exportar TXT UTF-8; no PDF incluir camada invisível alinhada, fontes embebidas/subconjuntos e ToUnicode, com testes de selecção e extracção. Indexar apenas texto permitido pela política de segurança. Automático em aparelhos com pelo menos 4 GB e RAM disponível adequada, com fila de uma tarefa no perfil baixo. Manual continua operacional em 2 GB com tiles e processamento por página.

Cenário ML Kit para dois scripts e duas arquitecturas, usando literalmente o valor de catálogo, implica ordem de grandeza de 16 MB; é uma aproximação que poderá sobrecontar recursos partilhados. Se o restante APK for 5,5–12,5 MB, a soma indicativa é 21,5–28,5 MB antes de manuscrito e modelos adicionais. Arquitectura alternativa avalia tamanhos exactos de tessdata + runtime por APK diferencial, depois um modelo Latin/Chinese partilhado e quantizado. Acurácia por idioma, manuscrito, tabelas e 20 MB simultâneos continuam por provar. O download inicial de modelos falha o gate offline. [Fontes](39_SOURCES.md#ocr).

## Peso verificável de tessdata_fast

Os seis modelos de referência somam 13 515 234 bytes brutos  com Português partilhado entre variantes. OSD acrescenta 10 562 727 bytes e chi_tra acrescenta 2 366 642 bytes. Modelo bruto não é delta comprimido do APK. Acrescentar o motor e dependências por ABI, comparar OSD dentro do motor com estimador leve de orientação e medir compressão/expansão. O conjunto referencia impressão nos idiomas listados e não resolve Changana, manuscrito ou tabela. [Inventário](references/ocr-models.csv).
