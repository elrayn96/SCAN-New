# Fontes e referências

Data de consulta global 8 de Dezembro de 2026. Os capítulos usam referências por domínio. Folhas de dados e dependências devem ser fixadas por versão/hash antes do release. Documentação de API indica capacidade em escopo, sem garantia de performance em dispositivo. Licenças dependem de versões e dependências efectivas.

## Android

- [CameraX Image Analysis](https://developer.android.com/media/camera/camerax/analyze) e [Camera2](https://developer.android.com/reference/android/hardware/camera2/package-summary). API Android e AndroidX, confiança alta para contrato; performance pendente.
- [Páginas de 16 KB](https://developer.android.com/guide/practices/page-sizes), [AGP release notes](https://developer.android.com/build/releases/gradle-plugin) e [assemble build variants](https://developer.android.com/build/build-variants). AGP ≥8.5.1 e NDK ≥r28 são referências documentais de alinhamento; restantes versões a fixar.
- [Android 16 mudanças](https://developer.android.com/about/versions/16/behavior-changes-16), [serviços de foreground](https://developer.android.com/develop/background-work/services/fgs/changes) e [WorkManager requests](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work). Restrições por API.
- [Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files), [MediaStore](https://developer.android.com/training/data-storage/shared/media), [FileProvider](https://developer.android.com/reference/androidx/core/content/FileProvider). Comportamento de provider requer ensaio OEM.
- [Room FTS](https://developer.android.com/training/data-storage/room/defining-data), [SQLite FTS5](https://www.sqlite.org/fts5.html) e [WAL](https://sqlite.org/wal.html). SQLite host 3.53.1; comparar SQLite do aparelho.
- [Recursos linguísticos](https://developer.android.com/guide/topics/resources/localization), [idioma por aplicação](https://developer.android.com/guide/topics/resources/app-languages) e [Changana em Tsammalex](https://tsammalex.clld.org/languages/tso). Confiança média no fallback proposto.
- [APK Analyzer](https://developer.android.com/studio/debug/apk-analyzer), [R8](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization), [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview) e [Perfetto](https://perfetto.dev/docs/).

## Visão

- [OpenCV Canny](https://docs.opencv.org/4.x/da/d22/tutorial_py_canny.html), [transformações geométricas](https://docs.opencv.org/4.x/da/d54/group__imgproc__transform.html), [licença](https://opencv.org/license/). Série 4.x.
- [Sauvola e Pietikäinen, 2000](https://doi.org/10.1016/S0031-3203(99)00055-2), [DewarpNet, ICCV 2019](https://ieeexplore.ieee.org/abstract/document/9010747) e [DocGeoNet, ECCV 2022](https://github.com/fh2019ustc/DocGeoNet). Resultados publicados próprios dos autores e conjuntos experimentais.
- [Li et al., ICCV 2023, comparações no benchmark DocUNet](https://openaccess.thecvf.com/content/ICCV2023/papers/Li_Foreground_and_Text-lines_Aware_Document_Image_Rectification_ICCV_2023_paper.pdf) e [MIDV-500](https://arxiv.org/abs/1807.05786). Avaliar termos de cada dataset antes de copiar ou distribuir.

## OCR

- [Google ML Kit guia Android 16.0.1](https://developers.google.com/ml-kit/vision/text-recognition/v2/android), [idiomas](https://developers.google.com/ml-kit/vision/text-recognition/v2/languages), [instalação](https://developers.google.com/ml-kit/tips/installation-paths), [Digital Ink](https://developers.google.com/ml-kit/vision/digital-ink-recognition). Valor de fornecedor por script/ABI, sem POC de APK deste estudo.
- [Tesseract](https://github.com/tesseract-ocr/tesseract), [tessdata_fast](https://github.com/tesseract-ocr/tessdata_fast/tree/87416418657359cb625c412a48b6e1d6d41c29bd), [API tree](https://api.github.com/repos/tesseract-ocr/tessdata_fast/git/trees/87416418657359cb625c412a48b6e1d6d41c29bd) e [Leptonica](https://github.com/DanBloomberg/leptonica).
- [PaddleOCR 3.x](https://github.com/PaddlePaddle/PaddleOCR), [tabela de modelos](https://github.com/PaddlePaddle/PaddleOCR/blob/main/docs/version3.x/pipeline_usage/table_recognition_v2.en.md), [LiteRT](https://ai.google.dev/edge/litert) e [ONNX Runtime Mobile](https://onnxruntime.ai/docs/tutorials/mobile/). Validar pesos, redução e exportação.

## PDF

- [PdfRenderer](https://developer.android.com/reference/android/graphics/pdf/PdfRenderer) e [PdfDocument](https://developer.android.com/reference/android/graphics/pdf/PdfDocument). APIs 21+ e capacidades ampliadas a partir de 35 conforme método.
- [PDFium public APIs](https://pdfium.googlesource.com/pdfium/+/refs/heads/main/public/), [qpdf 12.4.3](https://qpdf.readthedocs.io/en/stable/overview.html), [PDFBox 3.x](https://pdfbox.apache.org/), [PDFBox Android upstream port](https://github.com/TomRoush/PdfBox-Android), [PoDoFo](https://github.com/podofo/podofo) e [MuPDF Android](https://mupdf.readthedocs.io/en/latest/guide/using-with-android.html).
- [ETSI EN 319 142-1 v1.3.1](https://www.etsi.org/deliver/etsi_en/319100_319199/31914201/01.03.01_60/en_31914201v010301p.pdf), [CMS RFC 5652](https://www.rfc-editor.org/rfc/rfc5652) e [PyMuPDF redaction](https://pymupdf.readthedocs.io/en/latest/page.html#Page.apply_redactions).

## Segurança

- [Android Keystore](https://developer.android.com/privacy-and-security/keystore), [BiometricPrompt](https://developer.android.com/identity/sign-in/biometric-auth) e [OWASP MASVS](https://mas.owasp.org/MASVS/).
- [NIST SP 800-38D AES-GCM](https://csrc.nist.gov/pubs/sp/800/38/d/final) e [RFC 9106 Argon2](https://www.rfc-editor.org/rfc/rfc9106). Parâmetros de execução são decisões pendentes ao testar dispositivos.

## Actualizações

- [GitHub Release assets](https://docs.github.com/en/rest/releases/assets), [PackageInstaller](https://developer.android.com/reference/android/content/pm/PackageInstaller), [HTTP semantics RFC 9110](https://www.rfc-editor.org/rfc/rfc9110).
- [jq 1.7.1](https://github.com/jqlang/jq/releases/tag/jq-1.7.1), asset jq-linux-amd64 para teste Range. Ambiente Linux com saída de rede limitada.

## Firebase

- [Auth Android](https://firebase.google.com/docs/auth/android/start), [Firestore offline](https://firebase.google.com/docs/firestore/manage-data/enable-offline), [Remote Config](https://firebase.google.com/docs/remote-config/android/get-started), [Messaging](https://firebase.google.com/docs/cloud-messaging/android/client), [Analytics](https://firebase.google.com/docs/analytics/get-started), [Crashlytics](https://firebase.google.com/docs/crashlytics/get-started), [App Check/Play Integrity](https://firebase.google.com/docs/app-check/android/play-integrity-provider), [Functions](https://firebase.google.com/docs/functions) e [preços](https://firebase.google.com/pricing). BoM e condições do plano ficam por fixar/conferir antes do POC.

## Licenças

- [AndroidX](https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt), [OpenCV](https://opencv.org/license/), [SQLite](https://www.sqlite.org/copyright.html), [MuPDF](https://mupdf.com/licensing/index.html), [PDFium](https://pdfium.googlesource.com/pdfium/+/refs/heads/main/LICENSE), [qpdf](https://github.com/qpdf/qpdf/blob/main/LICENSE.txt), [ONNX Runtime](https://github.com/microsoft/onnxruntime/blob/main/LICENSE), [LiteRT](https://github.com/google-ai-edge/LiteRT), [ML Kit terms](https://developers.google.com/ml-kit/terms).
