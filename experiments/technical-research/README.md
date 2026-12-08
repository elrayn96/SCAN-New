# Experimentos isolados

Cada pasta contém um protocolo independente. Os ensaios locais foram agrupados num script para reprodutibilidade do relatório. Instalar, num ambiente de laboratório separado, Python 3.12, Pillow 13.0.0, NumPy 2.3.5, PyMuPDF 1.26.6, ReportLab 4.4.9 e cryptography 50.0.0. Usar Tesseract 5.5.0 com inglês, pdftotext, DejaVu Sans e SQLite com FTS4. Executar `python3 host_suite.py > host-results.json`. Registar as versões locais ao comparar.

Os programas receberam dados sintéticos. Os POCs Android são procedimentos para builds isolados. A aplicação definitiva continua por iniciar. A disponibilidade de ferramentas e ensaios varia por perfil, indicada em cada README.
- [poc-01-camera](poc-01-camera/README.md)
- [poc-02-detection](poc-02-detection/README.md)
- [poc-03-geometry](poc-03-geometry/README.md)
- [poc-04-filters](poc-04-filters/README.md)
- [poc-05-printed-ocr](poc-05-printed-ocr/README.md)
- [poc-06-handwritten-ocr](poc-06-handwritten-ocr/README.md)
- [poc-07-pdf](poc-07-pdf/README.md)
- [poc-08-large-documents](poc-08-large-documents/README.md)
- [poc-09-security](poc-09-security/README.md)
- [poc-10-downloader](poc-10-downloader/README.md)
- [poc-11-database](poc-11-database/README.md)
- [poc-12-apk-size](poc-12-apk-size/README.md)
- [poc-13-firebase](poc-13-firebase/README.md)
- [poc-14-book-scanning](poc-14-book-scanning/README.md)
- [poc-15-redaction](poc-15-redaction/README.md)
