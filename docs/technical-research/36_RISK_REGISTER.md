# Registo de riscos

| ID | Risco | Impacto | Gate / resposta |
|---|---|---|---|
| R1 | Manuscrito fotografado e Changana sem candidato comprovado | alto | corpus licenciado, scripts e baseline de CER/WER POC-05/06 |
| R2 | APK universal acima de 20 MB | alto | R8, recursos, selective builds e APK diferencial; decisão do proprietário se persistir |
| R3 | PDF perde formulários/vectores ou expõe dados censurados | crítico | invariantes estruturais, redacção verificada, POC-07/15 |
| R4 | Chave perdida ou recovery inválido | crítico | restauro comprovado em reinstalação, POC-09 |
| R5 | HAL/OOM/thermal no aparelho de 2 GB | alto | streams conservadores, scheduler comum, POCs 01/02/08 |
| R6 | Acesso ao Documents varia por provider | alto | reautorização, staging privado, teste OEM e permissão URI |
| R7 | Update obrigatório bloqueia indefinidamente | crítico | política assinada e desbloqueio administrativo autorizado |
| R8 | Termos não permitem código privado | alto | gate de licença, substituição ou licenciamento comercial aprovado |
| R9 | Firebase envia dados inesperados ou falha no sideload | alto | diagnóstico allowlist, medir SDK, reavaliar GMS/Play Integrity |
| R10 | Dewarp degrada livro ilustrado/sem texto | médio | medir curvatura e fallback manual/planar, POC-14 |
| R11 | CDN sem suporte consistente a Range | médio | validação no GET final e fallback sequencial |
| R12 | PDF assinado perde garantias de validade ao editar | alto | validar ByteRange/DocMDP e avisar antes de mutar |
