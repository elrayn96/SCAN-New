# G — OCR

**Percurso proposto.** F04 F11 F15. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Digitalizar"] --> N1["Reconhecer texto"]
    N1["Reconhecer texto"] --> N2["Pesquisar"]
    N2["Pesquisar"] --> N3["Seleccionar"]
    N3["Seleccionar"] --> N4["Corrigir"]
    N4["Corrigir"] --> N5["Exportar TXT"]
    N4 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N3
```

## Acções e resultados

1. Digitalizar.
2. Reconhecer texto.
3. Pesquisar.
4. Seleccionar.
5. Corrigir.
6. Exportar TXT.

**Variantes e recuperação.** Desde a primeira instalação, o OCR local base funciona em modo avião. Idioma não comprovado apresenta estado honesto; pausa conserva páginas prontas.

**Aceitação.** Exportação contém a correcção confirmada. Caso de reconhecimento parcial indica páginas por concluir sem perder as anteriores.
