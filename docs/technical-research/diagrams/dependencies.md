# Dependencies

```mermaid
flowchart TD
  UI["Interface Kotlin"] --> USE["Casos de uso"]
  USE --> PORT["Contratos de domínio"]
  NATIVE["Adaptadores Android e JNI"] --> PORT
  ONLINE["Adaptadores Firebase e Releases"] --> PORT
  NATIVE --> SYS["Android, motores e SQLite"]
```
