# M — Avaliação offline

**Percurso proposto.** F21. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Convite discreto"] --> N1["Estrelas"]
    N1["Estrelas"] --> N2["Comentário opcional"]
    N2["Comentário opcional"] --> N3["Guardar localmente"]
    N3["Guardar localmente"] --> N4["Sincronizar"]
    N3 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N2
```

## Acções e resultados

1. Convite discreto.
2. Estrelas.
3. Comentário opcional.
4. Guardar localmente.
5. Sincronizar.

**Variantes e recuperação.** Adiar fora de tarefa crítica. Sessão offline preserva edição e mostra estado pendente. Duplo envio não duplica.

**Aceitação.** Depois de editar em modo avião, a sincronização transmite só a versão mais recente e suspende novos convites após avaliação.
