# Publication

```mermaid
stateDiagram-v2
  [*] --> Draft
  Draft --> Staged: Exportar revisão
  Staged --> Checked: Verificar PDF
  Checked --> Published: Gravar, reabrir e confirmar
  Staged --> Recoverable: Interrupção
  Checked --> Recoverable: Falha no destino
  Recoverable --> Staged: Retomar
  Published --> [*]
```
