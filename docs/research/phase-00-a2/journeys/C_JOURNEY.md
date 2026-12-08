# C — Documento de identificação

**Percurso proposto.** F04 F06 F07 F14. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Modo ID"] --> N1["Frente"]
    N1["Frente"] --> N2["Validar frente"]
    N2["Validar frente"] --> N3["Verso"]
    N3["Verso"] --> N4["Validar verso"]
    N4["Validar verso"] --> N5["Compor A4"]
    N5["Compor A4"] --> N6["Guardar"]
    N5 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N4
```

## Acções e resultados

1. Modo ID.
2. Frente.
3. Validar frente.
4. Verso.
5. Validar verso.
6. Compor A4.
7. Guardar.

**Variantes e recuperação.** Só frente é válida. Se não houver escala de referência, explicitar tamanho estimado e permitir ajuste.

**Aceitação.** Medir na impressão com cartão fictício e escala de impressão a 100%. Alterar margem não deforma proporções.
