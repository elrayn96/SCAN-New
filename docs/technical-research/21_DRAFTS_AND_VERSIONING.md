# Recuperação e versões

| Entidade | Retenção |
|---|---|
| Rascunho descartado | 10 min |
| Rascunho abandonado | 30 dias |
| Reciclagem | 30 dias |
| Versões anteriores | cinco dias e máximo inicial de três, configurável |
| Documento eliminado definitivamente | apagar versões e referências associadas |

Comparar cópias integrais, snapshots copy-on-write no modelo e journal de comandos. Proposta: blobs imutáveis com referências, tombstones, checkpoint e garbage collection conciliadora, evitando deduplicação cruzada quando revelar pertença de dados protegidos. Expiração lógica no acesso e arranque além do WorkManager; limpeza física idempotente quando há execução. Testar mudanças de relógio, reboot, job interrompido e processo morto entre escrita no FS e commit SQLite. Decrementos de referências só depois de commit e reconciliação. Em armazenamento flash, exclusão física segura não é garantida. Conteúdo protegido bem encapsulado pode perder acesso com eliminação das chaves conforme política de backup.
