# Viabilidade técnica

## OCR por idioma

| Idioma | Impresso offline candidato | Manuscrito fotografado offline |
|---|---|---|
| Português de Moçambique | Modelo genérico `por` ou latim; avaliar ortografia local | Não verificado |
| Português de Portugal | Modelo genérico `por` ou latim; avaliar corpus pt-PT | Não verificado |
| Inglês | `eng` ou modelo latino | Não verificado |
| Francês | `fra` ou modelo latino | Não verificado |
| Changana | Testar transferência de modelo latino; suporte dedicado não confirmado | Não verificado; necessita corpus consentido e avaliação própria |
| Alemão | `deu` ou modelo latino | Não verificado |
| Mandarim | Separar chinês simplificado e tradicional em reconhecimento de escrita; `chi_sim` e `chi_tra` como candidatos | Não verificado; medir por sistema de escrita e estilo |
| Espanhol | `spa` ou modelo latino | Não verificado |

Reconhecimento de tinta digital recebe trajectórias da caneta ou dedo. Pesquisa adicional de modelos de imagem manuscrita por idioma, licença, tamanho e execução offline é necessária. Medir erro por carácter/palavra, cobertura, RAM e tempo, incluindo modelo ausente no primeiro arranque em modo avião. A localização da interface tem o seu próprio calendário.

[S041 · Text recognition v2: supported languages  |  ML Kit  |  Google for Developers](https://developers.google.com/ml-kit/vision/text-recognition/v2/languages) · [S042 · Recognizing digital ink with ML Kit on Android  |  Google for Developers](https://developers.google.com/ml-kit/vision/digital-ink-recognition/android) · [S088 · tessdoc/Data-Files-in-different-versions.md at main · tesseract-ocr/tessdoc · GitHub](https://github.com/tesseract-ocr/tessdoc/blob/main/Data-Files-in-different-versions.md?plain=1) · [S137 · ML Kit model installation paths on Android  |  Google for Developers](https://developers.google.com/ml-kit/tips/installation-paths)

## Restantes áreas

- **Câmara e imagem.** Comparar CameraX e controlos por dispositivo com análise de imagem Kotlin e candidato OpenCV/C++ apenas quando o perfil justificar. Provar rotação, recorte e transformação numa imagem com padrões de escala.
- **PDF.** Exigir teste de preservação de texto, links, formulários, marcadores, vectores e assinaturas. Uma operação que altere a aparência pode exigir rasterização ou nova gravação de objectos. Para censura, verificar saída com extracção de texto e inspecção independente de conteúdo e revisões.
- **Segurança.** Modelar protecção visual, autenticação e chave de encriptação separadamente. Repor credencial de um documento próprio exige estratégia de recuperação criada antes da perda. Testar cópias cifradas, perda de chaves e desinstalação.
- **Ficheiros e recuperação.** Separar URI/identidade lógica, ficheiro no fornecedor e metadados na app. Guardar checkpoint antes da limpeza e reconhecer permissões revogadas. Um backup de desinstalação precisa de dados e metadados exportáveis.
- **Distribuição.** Repositório de desenvolvimento privado e releases públicos. Trabalho periódico sujeito ao Android. Testar suporte a intervalos; uma mudança de identificador do recurso invalida segmentos antigos. Verificar hash vindo de metadado autenticado, assinatura e compatibilidade antes da instalação oficial. Simular bloqueio persistido com rede ausente, APK defeituoso e release removida. Excepções de acesso a backup e acções de reparação ficam para aprovação.
- **Firebase.** Conta, comunidade, avaliações e política de versão são complementos. Preservar fluxos locais e tornar explícita a fila de envio. Validar moderação e privacidade.

[S098 · Image analysis  |  Android media  |  Android Developers](https://developer.android.com/media/camera/camerax/analyze) · [S091 · PackageInstaller  |  API reference  |  Android Developers](https://developer.android.com/reference/kotlin/android/content/pm/PackageInstaller.html) · [S159 · Task scheduling  |  Background work  |  Android Developers](https://developer.android.com/develop/background-work/background-tasks/persistent?gclsrc=aw.ds) · [S094 · REST API endpoints for release assets - GitHub Docs](https://docs.github.com/en/rest/releases/assets)
