# F — Edição de documento existente

**Percurso proposto.** F12 F10 F18. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Leitor"] --> N1["Editar"]
    N1["Editar"] --> N2["Anotar"]
    N2["Anotar"] --> N3["Reordenar"]
    N3["Reordenar"] --> N4["Guardar como novo ou Substituir"]
    N4["Guardar como novo ou Substituir"] --> N5["Versões"]
    N4 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N3
```

## Acções e resultados

1. Leitor.
2. Editar.
3. Anotar.
4. Reordenar.
5. Guardar como novo ou Substituir.
6. Versões.

**Variantes e recuperação.** Documento assinado exige aviso antes de gravar alterações; falha de gravação mantém original e rascunho.

**Aceitação.** Guardar como novo preserva o original. Substituir guarda revisão recuperável no âmbito das regras de retenção.
