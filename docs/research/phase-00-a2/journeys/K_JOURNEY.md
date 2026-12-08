# K — Gestão de ficheiros

**Percurso proposto.** F15 F18. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Pesquisar"] --> N1["Seleccionar lote"]
    N1["Seleccionar lote"] --> N2["Mover"]
    N2["Mover"] --> N3["Etiquetar"]
    N3["Etiquetar"] --> N4["Reciclar"]
    N4["Reciclar"] --> N5["Restaurar"]
    N4 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N3
```

## Acções e resultados

1. Pesquisar.
2. Seleccionar lote.
3. Mover.
4. Etiquetar.
5. Reciclar.
6. Restaurar.

**Variantes e recuperação.** Destino com conflito pede decisão por item; fornecedor revogado mantém operação pendente e reporta itens afectados.

**Aceitação.** Etiquetas são mantidas ao mover e restaurar, e alterar selecção não elimina nada.
