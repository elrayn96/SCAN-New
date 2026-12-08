# Resultados

## Medições locais

Linux x86_64, kernel 6.18.64 e Python 3.12.16. SQLite 3.53.1, Tesseract 5.5.0, Pillow 13.0.0, NumPy 2.3.5, ReportLab 4.4.9, PyMuPDF 1.26.6 e cryptography 50.0.0. Uma preparação e sete repetições. O host não expôs topologia de CPU ao lscpu. A medição inclui criação e validação por caso, assim como desenho, encode, lançamento do subprocesso e reconhecimento no caso de OCR. Não houve leitura de PSS, energia, temperatura ou RAM no dispositivo.

| Caso | Mediana (ms) | Mín–máx (ms) | Resultado |
|---|---:|---:|---|
| poc03_geometry | 13.908 | 12.981–15.521 | 800 000 pixels de saída, entrada uniforme; não mede precisão |
| poc04_filters | 18.384 | 15.926–26.410 | 1 920 000 pixels, limiar global e verificação do conjunto binário |
| poc05_ocr_single_english_line | 168.304 | 145.673–261.303 | 1 linha inglesa sintética exacta, sem conclusão de precisão por língua |
| poc07_pdf_10 | 4.321 | 3.021–9.079 | 10 páginas vectoriais simples, 5 594 bytes |
| poc08_pdf_500 | 114.234 | 96.259–138.952 | 500 páginas vectoriais simples, 238 684 bytes; ensaio em memória, sem prova de streaming |
| poc09_crypto | 5.846 | 4.972–10.048 | 4 MiB, payload alterado rejeitado; sem Keystore |
| poc11_fts | 52.483 | 41.402–80.395 | 10 000 inserções + consulta FTS4 em WAL, todas encontradas |
| poc15_redaction | 30.700 | 26.335–60.086 | texto nativo simples removido, dois extractores e streams, 721 bytes |

A lista de amostras está em [host-results.json](benchmarks/host-results.json). O [código](../../experiments/technical-research/host_suite.py) reproduz os ensaios.

## Inventário de modelos e rede

A API GitHub retornou o inventário de tessdata_fast no commit 87416418657359cb625c412a48b6e1d6d41c29bd. Os tamanhos da árvore são tamanhos brutos dos blobs. A tentativa de obter todos os modelos para medir compressão não completou por timeout. Dados e receita em [inventário](references/ocr-models.csv).

No asset público jq-linux-amd64, release jq 1.7.1 e asset ID 140520984, GET /releases/download com Range: bytes=0-15 devolveu redireccionamento 302. No endpoint API com Accept: application/octet-stream também foi observado 302. Ambos os pedidos com seguimento expiraram antes de resposta útil do CDN. Sem Content-Range final ou 16 bytes validados, suporte real de Range continua em aberto. Repetir o probe POC-10 numa rede com acesso ao CDN. Não executar o binário baixado.

## Pendências

Não foram detectados ADB, Gradle ou SDK Android prontos no ambiente nem aparelho físico ligado. Câmara, detecção em vídeo, manuscrito, performance e APK Android, Firebase, dewarp e integração dos casos parciais continuam com protocolos nos 15 POCs. Dados do host têm confiança alta como observação local e baixa para transferência de plataforma.
