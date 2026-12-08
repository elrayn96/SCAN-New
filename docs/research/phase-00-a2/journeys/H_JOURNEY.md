# H — Segurança

**Percurso proposto.** F19 F16 F18. Os controlos e excepções são critérios de produto por validar.

```mermaid
flowchart TD
    N0["Proteger"] --> N1["Autenticar"]
    N1["Autenticar"] --> N2["Abrir"]
    N2["Abrir"] --> N3["Alterar protecção"]
    N3["Alterar protecção"] --> N4["Recuperar acesso autorizado"]
    N3 -->|Falha ou cancelamento| X["Recuperar estado"]
    X --> N2
```

## Acções e resultados

1. Proteger.
2. Autenticar.
3. Abrir.
4. Alterar protecção.
5. Recuperar acesso autorizado.

**Variantes e recuperação.** Se biometria falha, oferecer credencial ou recuperação conforme configurado. Palavra-passe desconhecida de PDF externo não pode ser substituída por biometria.

**Aceitação.** Restauro próprio comprovado por chave válida. Erro ou cancelamento não altera estado anterior nem expõe miniaturas.
