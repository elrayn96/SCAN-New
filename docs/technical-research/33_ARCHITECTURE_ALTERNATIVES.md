# Alternativas de arquitectura

| Proposta | Organização | Pontos fortes | Custos e riscos |
|---|---|---|---|
| A Native-first | Camera2 ou CameraX conforme tamanho, Views e SQLite, Canvas e kernels próprios, PDF Android com motor OCR próprio ou modelo mínimo | APK potencialmente menor, controlo, menor superfície de dependências | Compatibilidade de câmara, leitor e editor PDF completos no API 26, manuscrito e manutenção de parsers. Tempo longo e alta validação |
| B Hybrid optimized | Views, CameraX, Kotlin e C++ selectivo, OCR empacotado, adaptador PDF composto, Room, Firebase complementar | Domínio estável, troca de motor, bom equilíbrio de cobertura e controlo de RAM | JNI e dois caminhos PDF, validação de fontes/modelos e ligações por ABI. Tempo intermédio |
| C Library-first | Compose, pacote OpenCV amplo, OCR e PDF integrados de terceiros, SDKs Firebase completos | protótipos rápidos, funcionalidades prontas onde contrato e licença permitem | APK universal grande, memória e cold start, risco de licenças/termos e cobertura real do manuscrito e Changana |

Recomendar B, com subconjuntos de A quando medições indicarem problema de bytes/RAM e componentes de C quando cobertura essencial exigir biblioteca madura. Construir variantes de laboratório comparáveis; congelar a combinação só após gates de OCR/PDF e armazenamento. A e C preservam o mesmo conjunto de requisitos sujeitos à respectiva viabilidade.
