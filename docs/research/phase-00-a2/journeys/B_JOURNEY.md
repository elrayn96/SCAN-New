# B — Digitalização extensa

**Percurso proposto.** F04 F05 F07 F10 F17. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Câmara"] --> N1["Confirmar 1"]
    N1["Confirmar 1"] --> N2["Confirmar 2"]
    N2["Confirmar 2"] --> N3["Escolher contínuo"]
    N3["Escolher contínuo"] --> N4["Rever pilha"]
    N4["Rever pilha"] --> N5["Reordenar"]
    N5["Reordenar"] --> N6["Gerar PDF"]
    N5 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N4
```

## Acções e resultados

1. Câmara.
2. Confirmar 1.
3. Confirmar 2.
4. Escolher contínuo.
5. Rever pilha.
6. Reordenar.
7. Gerar PDF.

**Variantes e recuperação.** Pode continuar individual; detecção incerta abre revisão da página, e sessão interrompida restaura número e ordem.

**Aceitação.** Nas duas primeiras páginas, o modo contínuo nunca contorna a confirmação. O PDF conserva todas as páginas aceites, sem duplicação.
