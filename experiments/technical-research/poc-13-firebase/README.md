# POC-13 | firebase

**Estado.** Protocolo pendente de execução no ambiente Android.

**Candidatos.** SDKs individuais e APIs REST quando aplicável.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Usar emuladores locais ou mocks sem criar serviço pago. Construir incrementos Auth/Firestore/Remote Config/Messaging/Analytics/Crashlytics/App Check. Sideload assinado de ensaio e verificar comportamento offline e sem GMS.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** APK, PSS, cold start, consumo de dados, filas e ausência de conteúdo sensível; preços/custos por cenário a validar antes de lançamento.
