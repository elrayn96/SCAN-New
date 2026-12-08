# Navegação e estados

## Criar e regressar à aba

```mermaid
flowchart TD
    A["Aba activa"] --> B["Criar"]
    B --> C["Painel de acções"]
    C -->|Digitalizar| D["Câmara"]
    C -->|Importar| E["Selector Android"]
    C -->|Voltar| A
    D --> F["Editor"]
    E --> F
    F -->|Guardar rascunho| A
```

## Captura contínua

```mermaid
stateDiagram-v2
    [*] --> Individual
    Individual --> Escolha: segundo recorte confirmado
    Escolha --> Individual: confirmar cada página
    Escolha --> Continuo: activar contínuo
    Continuo --> Revisao: detecção incerta
    Revisao --> Continuo: aceitar página
    Continuo --> Individual: mudar modo
    Continuo --> Editor: concluir
    Individual --> Editor: concluir
```

## Retoma de tarefa

```mermaid
sequenceDiagram
    participant U as Utilizador
    participant A as Actividade
    participant T as Tarefa local
    participant D as Armazenamento
    U->>A: Iniciar exportação
    A->>T: Colocar na fila
    loop Cada página
        T->>D: Verificar e guardar checkpoint
        T-->>A: Progresso recuperável
    end
    alt Disco cheio
        T-->>A: Mostrar falha e acção Repetir
        U->>A: Repetir após libertar espaço
        T->>D: Ler último checkpoint
    else Exportação válida
        T->>D: Publicar resultado
        T-->>A: Disponibilizar documento
    end
```

## Actualização obrigatória

```mermaid
flowchart TD
    P["Política obrigatória detectada"] --> L["Registar bloqueio local"]
    L --> D["Transferir e verificar"]
    D -->|Rede perdida ou validação falha| R["Acções de recuperação"]
    R -->|Repetir| D
    D -->|APK válido| I["Instalador Android"]
    I -->|Versão instalada atinge mínimo| A["Reabrir"]
    I -->|Cancelado| R
```
