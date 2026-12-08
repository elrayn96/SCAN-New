# Navegação

A barra flutuante tem Início, Ficheiros, Criar, Actividade e Definições, nessa ordem. Criar abre uma camada acima da aba e devolve foco ao fechar. Câmara, Recorte e Leitor podem ocupar a área inteira, com retorno ao estado anterior. Confirmar que teclado, zoom e gesto do sistema não competem com a barra.

```mermaid
flowchart TD
    A["Aba activa"] --> B["Painel Criar"]
    B --> C["Câmara ou importação"]
    C --> D["Rascunho do editor"]
    D --> E["Exportação"]
    E --> F["Leitor"]
    B -->|Voltar| A
    D -->|Manter rascunho| A
```

Ao regressar, fechar primeiro menu, modal ou teclado relevante, depois terminar selecção, depois sair do contexto. Uma acção do sistema não deve apagar rascunho ou reverter edição confirmada.
