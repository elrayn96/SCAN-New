# I — Interrupção

**Percurso proposto.** F01 F10 F17 F18. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Editar"] --> N1["Interrupção"]
    N1["Interrupção"] --> N2["Reabrir"]
    N2["Reabrir"] --> N3["Recuperar rascunho"]
    N3["Recuperar rascunho"] --> N4["Continuar"]
    N3 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N2
```

## Acções e resultados

1. Editar.
2. Interrupção.
3. Reabrir.
4. Recuperar rascunho.
5. Continuar.

**Variantes e recuperação.** Se checkpoint incompleto, voltar ao último válido e informar operação retomável. Mostrar opção de descartar.

**Aceitação.** Terminar processo a meio de edição preserva ordem, opções e referência ao ficheiro original.
