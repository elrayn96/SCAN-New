# Components

```mermaid
flowchart TD
  UI["Android UI"] --> CORE["Domínio de documentos"]
  CORE --> PROCESS["Câmara, visão, OCR e PDF"]
  CORE --> STATE["DocumentStore e fila"]
  CORE --> OPTIONAL["Serviços online opcionais"]
  STATE --> PROTECT["SQLite, envelopes e SAF"]
```
