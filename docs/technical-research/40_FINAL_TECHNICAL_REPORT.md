# SCAN - New | Relatório técnico da Fase 00-B

**Recomendação.** Usar arquitectura híbrida optimizada como base de comparação, com Android nativo em Kotlin, CameraX e processamento selectivo em C++. Isolar motores OCR e PDF atrás de contratos. Priorizar medição do APK por fatia, cobertura offline de OCR e preservação de PDF, antes de fixar as dependências.

**APK universal de 20 MB.** A viabilidade com todas as funcionalidades permanece por demonstrar. O subtotal estimado do núcleo sem OCR/modelos de visão é 5,5–12,5 MB. As variantes de OCR impresso já podem consumir a margem. Changana, manuscrito em imagem, tabelas, dewarp, fontes e preservação de PDF exigem validação específica. O objectivo preferencial de 10 MB tem margem ainda menor. Nenhum requisito funcional foi descartado.

**Memória.** Para 2 GB, uma tarefa pesada de cada vez, pré-visualização reduzida, trabalho por página/tile e backpressure. Um ARGB de 12 Mp ocupa ~45,78 MiB, contra ~1 MiB para tile de 512². Reservas de arquitectura, fora de medição PSS, apontam para 68–161 MiB antes de variação de OEM e modelos. OCR automático sujeito à RAM total/disponível em equipamentos de pelo menos 4 GB. Suporte manual permanece no perfil pequeno.

**Experimentos.** Ensaios sintéticos Linux em geometria, threshold, OCR impresso de uma linha inglesa, PDF de 10 e 500 páginas, AES-GCM com detecção de alteração, SQLite FTS e censura básica. A execução local não valida latência Android, qualidade OCR multilingue, modelos, funcionalidades profundas de PDF, recuperação Keystore ou distribuição. A rede devolveu redireccionamentos HTTP 302 no teste público e na API GitHub Releases, mas a transferência final expirou, sem confirmação de 206. Os 15 POCs têm procedimento e lacunas explícitas.

| Entregável | Localização |
|---|---|
| Visão geral e método | [00](00_TECHNICAL_RESEARCH_OVERVIEW.md), [01](01_RESEARCH_METHODOLOGY.md) |
| Rastreabilidade e fichas | [requisitos](matrices/requirements.csv), [tecnologias](matrices/technologies.csv), [licenças](29_LICENSE_AUDIT.md) |
| Três soluções e recomendação | [33](33_ARCHITECTURE_ALTERNATIVES.md), [34](34_RECOMMENDED_ARCHITECTURE.md) |
| Diagramas | [componentes](diagrams/components.md), [dependências](diagrams/dependencies.md), [publicação](diagrams/publication.md) |
| Orçamentos & optimização | [APK](27_APK_SIZE_OPTIMIZATION.md), [RAM e execução](28_RUNTIME_OPTIMIZATION.md) |
| Experimentos e teste | [protocolo](30_BENCHMARK_METHODOLOGY.md), [resultados](31_BENCHMARK_RESULTS.md), [testes](35_TESTING_STRATEGY.md) |
| Protecção, armazenamento e retenção | [segurança](17_SECURITY_AND_CRYPTOGRAPHY.md), [armazenamento](18_ANDROID_STORAGE.md), [versões](21_DRAFTS_AND_VERSIONING.md) |
| Riscos, escolhas e aprovação | [riscos](36_RISK_REGISTER.md), [decisões](37_DECISION_LOG.md), [questões](38_OPEN_QUESTIONS.md) |
| Evidência e índice de ficheiros | [fontes](39_SOURCES.md), [inventário](FILE_INVENTORY.md) |

Abrir o próximo ciclo com builds isolados no Galaxy A06 e equipamento de 2 GB, verificação de API/ABI, casos sintéticos PDF de alto valor e corpus OCR validado por idioma. Fixar baseline de tamanho por dependência, provar recuperação após reinstalação e testar o caminho público Documents/SCAN - New. A implementação definitiva requer decisões de cobertura, licenças, dados e bloqueio de actualização.
