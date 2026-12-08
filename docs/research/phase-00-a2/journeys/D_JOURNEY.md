# D — Livro

**Percurso proposto.** F04 F06 F07 F10. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Modo Livro"] --> N1["Capturar abertura"]
    N1["Capturar abertura"] --> N2["Separar par"]
    N2["Separar par"] --> N3["Corrigir curva"]
    N3["Corrigir curva"] --> N4["Rever"]
    N4["Rever"] --> N5["Continuar ou Guardar"]
    N4 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N3
```

## Acções e resultados

1. Modo Livro.
2. Capturar abertura.
3. Separar par.
4. Corrigir curva.
5. Rever.
6. Continuar ou Guardar.

**Variantes e recuperação.** Reajustar divisor ou usar página inteira se a divisão falhar; inverter ordem à vista.

**Aceitação.** As páginas entram na ordem escolhida, preservam texto perto da lombada e podem regressar ao original.
