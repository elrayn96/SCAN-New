# Download e retoma

| Opção | Uso provável | Custo |
|---|---|---|
| HttpURLConnection + Coroutines | Streaming e ensaio Range, base pequena | timeouts, validação de resposta, redireccionamento e persistência próprios |
| OkHttp + Coroutines | cancelamento e pooling, testes simples com servidor local | medir delta, evitar duplicação de transportes |
| DownloadManager | referência sequencial gerida pelo sistema | controlo limitado de validação e segmentação |
| Cronet / libcurl | candidatos se já usados ou ganho medido | dependência nativa, ABIs, manutenção e custo de tamanho |

Sondar GET Range bytes=0-15 com Accept-Encoding identity. Validar resposta final 206, Content-Range exacto, total e comprimento. Usar ETag forte ou validadores adequados; If-Range com validator e reset se resposta 200, erro de identidade ou total diferente. Last-Modified tem menor robustez e não substitui hash assinado. 416 leva a revalidar comprimento e estado. Reobter URL temporário no endpoint inicial, sem gravar ou expor cabeçalhos assinados; seguir redireccionamento HTTPS com destinos esperados e sem propagar autorização entre origens. Limites de transferência e espaço antes de trabalho e durante execução.

Preferir sequencial para APK de ~20 MB e redes lentas quando o ganho for insuficiente. POC de 1, 2 e 4 segmentos com offsets disjuntos via FileChannel, ficheiro temporário, bitmap dos segmentos validados, journal e checkpoint. Se houver mudança de validação, reiniciar sequencialmente. Reportar bytes verificados, média móvel da taxa e ETA quando o total é conhecido. Verificar SHA-256 após montagem. Testar falhas interrompidas contra servidor local de fixture e CDN real. Inspecção de resultados de pesquisa no GitHub do proprietário não identificou inequivocamente o projecto académico; a reutilização conceptual de mutex, slots, condições, escrita disjunta e reconstrução continua possível, sem atribuir uma análise do código.
