# Arquitectura recomendada

Kotlin para interface, domínio, persistência, orquestração e rede. Portas para CameraEngine, VisionEngine, OcrEngine, PdfEngine, DocumentStore, KeyEnvelopeStore, UpdateSource e CommunitySource. CameraX fornece frames e high-res file; C++ apenas para kernels comprovados. WorkRepository e fila persistente coordenam trabalho pesado. Views oferecem edição rápida com preview reduzido e operações não destrutivas. PDF composto com PdfRenderer como referência e qpdf/PDFium ou outro conjunto final conforme POC e licenças. OCR compara Tesseract fast, ML Kit bundled e modelos móveis exportados. Módulo online só recebe dados de comunidade e telemetria filtrada. Os documentos ficam sob DocumentStore com metadata/Room, índices derivados, staging e SAF.

[Componentes](diagrams/components.md) · [Dependências](diagrams/dependencies.md) · [Publicação de documentos](diagrams/publication.md)

Sequência para fase seguinte, dependente de aprovação. Primeiro ambiente e POC-12, depois motores OCR/PDF e licença, então câmara/visão e persistência/recuperação. Em paralelo de trabalho futuro, validar autorizações para armazenamento e experiência de recuperação. Estabilizar contratos e só então consolidar com UI/UX da Fase 00-A. Métricas de aceitação finais ficam para aprovação após medir a distribuição inicial no aparelho.
