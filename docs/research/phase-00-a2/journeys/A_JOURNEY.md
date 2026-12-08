# A — Digitalização simples

**Percurso proposto.** F03 F04 F07 F08 F14 F16. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Início"] --> N1["Criar"]
    N1["Criar"] --> N2["Digitalizar"]
    N2["Digitalizar"] --> N3["Captura"]
    N3["Captura"] --> N4["Recorte"]
    N4["Recorte"] --> N5["Filtros"]
    N5["Filtros"] --> N6["Exportar"]
    N6["Exportar"] --> N7["Leitor"]
    N6 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N5
```

## Acções e resultados

1. Início.
2. Criar.
3. Digitalizar.
4. Captura.
5. Recorte.
6. Filtros.
7. Exportar.
8. Leitor.

**Variantes e recuperação.** Captura manual se o contorno falhar; regressar do filtro conserva recorte; falta de espaço mantém rascunho para repetir.

**Aceitação.** Abrir PDF mostra página ajustada no leitor e exportação confirmada antes de limpar temporários.
