# E — Documento misto

**Percurso proposto.** F09 F04 F10 F14. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Importar PDF"] --> N1["Acrescentar imagens"]
    N1["Acrescentar imagens"] --> N2["Capturar"]
    N2["Capturar"] --> N3["Inserir página em branco"]
    N3["Inserir página em branco"] --> N4["Reordenar"]
    N4["Reordenar"] --> N5["Guardar"]
    N4 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N3
```

## Acções e resultados

1. Importar PDF.
2. Acrescentar imagens.
3. Capturar.
4. Inserir página em branco.
5. Reordenar.
6. Guardar.

**Variantes e recuperação.** PDF protegido pede palavra-passe legítima; ignorar um ficheiro inválido conserva os restantes e mostra resultado parcial.

**Aceitação.** Preservar, quando tecnicamente possível, elementos nativos. Informar antes de rasterizar e indicar a posição final de cada origem.
