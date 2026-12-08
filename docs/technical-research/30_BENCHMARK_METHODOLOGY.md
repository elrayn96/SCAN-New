# Protocolo de benchmarks

Preparar builds release comparáveis com min API 26, mesmo target, assinatura/ABI e conjunto de recursos. Gravar SHA, lockfile, ferramentas, modelo/device, SoC, RAM, versão, ecrã, temperatura, modo energia, espaço, rede, iluminação e bateria. Executar 5 warm-ups quando aplicável; recolher pelo menos 30 amostras por cenário repetível, intercalar candidatos, controlar temperatura e reportar mediana, p90/p95, IQR, min/max e falhas. Startup frio e quente em ensaios separados. Host usa uma preparação e sete repetições por tarefa. Não extrapolar.

| Grupo | Instrumentação |
|---|---|
| APK/instalado | stat e APK Analyzer por fatia e ABI, armazenamento reportado no dispositivo e staging medido à parte |
| Startup/jank/CPU | Macrobenchmark, Perfetto, am start -W como verificação; CPU por cenário |
| Câmara/detecção | marcos monotónicos bind→primeiro frame→captura persistida; análise FPS, IoU/cantos e taxa falha |
| Memória | amostras PSS médio/pico e heap nativa com dumpsys meminfo/heapprofd; medir foreground e lifecycle |
| Imagem/OCR/PDF | latência por resolução/página, CER/WER Levenshtein com NFC e regras por idioma, resultados e tamanho |
| Energia/calor | BatteryStats/Perfetto quando disponível, temperatura ambiente e estado térmico, medidor externo se disponível |
| DB/rede | planos e p95 consulta, taxa e ETA vs duração, bytes e percentagem de falhas |

Guardar CSV por amostra com scenario_id, run, timestamp, device_id, abi, revision, metric, unit, value, outcome e fixture_id. Validar corpus, logs e fotos sintéticas/consentidas. Medir memória e consumo em execução separada se instrumentação alterar timings. [Planos independentes](../../experiments/technical-research/).
