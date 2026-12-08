# J — Processamento em segundo plano

**Percurso proposto.** F10 F14 F17. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Gerar PDF"] --> N1["Sair do editor"]
    N1["Sair do editor"] --> N2["Usar biblioteca"]
    N2["Usar biblioteca"] --> N3["Actividade"]
    N3["Actividade"] --> N4["Cancelar ou Abrir resultado"]
    N3 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N2
```

## Acções e resultados

1. Gerar PDF.
2. Sair do editor.
3. Usar biblioteca.
4. Actividade.
5. Cancelar ou Abrir resultado.

**Variantes e recuperação.** Falha de espaço permite repetir a partir de estado válido. Cancelar permite distinguir interrupção de eliminação de rascunho.

**Aceitação.** Operações interactivas permanecem disponíveis, progresso não inventa total e só se publica um PDF validado.
