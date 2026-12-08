# Base de dados local

| Candidato | Vantagem | Validação |
|---|---|---|
| Room + SQLite da plataforma | transacções, migrações verificáveis, DAO Kotlin e FTS4 | versão AndroidX compatível e overhead; CJK exige tokenização explícita |
| SQLiteOpenHelper | pouco código externo e controlo exacto | migrações e invariantes ficam sob responsabilidade da app |
| SQLite empacotado com FTS5 | versão uniforme e opção trigram | custo por ABI e comportamento em texto curto/CJK; confirmar Android e termos transitivos |

Tabelas: documents, folders, pages, drafts, revisions, tags, document_tags, bookmarks, favorites, recent_usage, ocr_blocks, tasks, settings, recovery_envelopes, ratings_outbox, sync_state e update_state. Chaves estrangeiras e índices por parent/state, document/order, vencimento, timestamp, hash e task state. Separar blobs endereçáveis, SQLite transaccional e índices derivados. WAL com política de checkpoint, testar limpeza, leitores prolongados, corrupção e migração por versões. Paginar listagens por cursor composto. FTS4 unicode61 para palavras latinas, n-gramas/metadados separados para chinês e normalização testada para Changana e diacríticos. Índice por job com revisão e reprocessamento idempotentes. Conteúdo de documentos protegidos não entra num índice aberto; pesquisa filtrada com índice em memória sob autorização ou extensão encriptada avaliada. Credenciais ficam no Keystore/envelopes, sem plaintext no SQLite.
