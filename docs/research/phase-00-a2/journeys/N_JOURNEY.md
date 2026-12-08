# N — Preparação para desinstalação

**Percurso proposto.** F15 F18 F19. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Consultar dados"] --> N1["Seleccionar o que preservar"]
    N1["Seleccionar o que preservar"] --> N2["Autenticar"]
    N2["Autenticar"] --> N3["Preparar recuperação"]
    N3["Preparar recuperação"] --> N4["Confirmar"]
    N3 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N2
```

## Acções e resultados

1. Consultar dados.
2. Seleccionar o que preservar.
3. Autenticar.
4. Preparar recuperação.
5. Confirmar.

**Variantes e recuperação.** Se faltar credencial ou espaço, não confirmar backup. Verificar a recuperação antes de sugerir desinstalação.

**Aceitação.** Após reinstalação de teste, recuperar os elementos seleccionados, incluindo metadados e conteúdo previsto, com credenciais legítimas.
