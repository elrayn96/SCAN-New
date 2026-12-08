# Firebase e serviços online

| Serviço | Papel e alternativa | Custo e ensaio |
|---|---|---|
| Auth | Google e e-mail; SDK vs REST | OAuth com fingerprint e assinatura da release, SDK transitivo e dependências do aparelho; testar sideload |
| Firestore | comunidade, questões/respostas/votos/denúncias e filas | ler/paginar, Rules, índices e custos por operações/listeners; cache Android carece de política de dados |
| Remote Config | política de actualização, activation explícita | pode obter política por HTTPS também; manifesto assinado é a autoridade |
| Messaging | push complementar | verificar GMS, permissões, entrega em Doze e variação OEM; sincronização por pull |
| Analytics | métricas opcionais agregadas | medir inicialização, tráfego e consentimento; auditoria de eventos automáticos |
| Crashlytics | diagnóstico opcional | revisão de PII, logs, breadcrumbs e modo sem consentimento |
| App Check | atestação complementar | testar opções para sideload e disponibilidade de Play Integrity; autorização segue Rules/backend |
| Cloud Functions | lógica de votos, moderar, eliminar e deduplicar | confirmar plano/billing/quotas, sem provisioning; REST ou SDK para operações autorizadas |

Manter serviços online isolados do arranque e núcleo. SDK lazy e revisão de content providers que inicializam automaticamente. POC-13 mede APK incremental, dependências, PSS, cold start, bytes de sync, operações estimadas e comportamento sem GMS. Nunca enviar documentos, imagens, OCR, assinaturas ou palavras-passe documentais. Limitar dados diagnósticos ao allowlist. Nas publicações anónimas, exposição pública não inclui UID ou e-mail; a associação de moderação fica restrita com política clara. Operações idempotentes por actor + target, rate limit no serviço, moderação, Rules e App Check complementar. Credenciais Auth seguem os flows do SDK. Avaliações usam outbox persistente inclusive offline, identificadores idempotentes e até duas solicitações por semana enquanto por avaliar. Identidades autenticadas recuperáveis podem restaurar avaliações após reinstalação; uma avaliação sem identidade recuperável depende de exportação/importação consentida ou fica localmente perdida. Propor conservação explícita, desactivação com prazo, reactivação e eliminação transparente de conta. Confirmar prazos, consentimento e tratamento de backups antes de operar. [Fontes](39_SOURCES.md#firebase).
