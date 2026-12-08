# L — Actualização

**Percurso proposto.** F17 F22. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Detectar"] --> N1["Notas e versão"]
    N1["Notas e versão"] --> N2["Transferir"]
    N2["Transferir"] --> N3["Quebra de ligação"]
    N3["Quebra de ligação"] --> N4["Retomar"]
    N4["Retomar"] --> N5["Validar"]
    N5["Validar"] --> N6["Instalar"]
    N5 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N4
```

## Acções e resultados

1. Detectar.
2. Notas e versão.
3. Transferir.
4. Quebra de ligação.
5. Retomar.
6. Validar.
7. Instalar.

**Variantes e recuperação.** Opcional pode ser adiada; obrigatória persiste e oferece repetir/ajuda a aprovar. Recurso alterado descarta segmentos incompatíveis.

**Aceitação.** Instalador só recebe pacote validado; após reabrir, versão instalada governa retirada do bloqueio.
