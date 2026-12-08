# Desempenho e orçamento

| Caminho | Risco | Hipótese / medição |
|---|---|---|
| Câmara | Análise e render disputam memória | Descartar frames atrasados; limitar resolução da análise; medir p95 do intervalo dispara→revisão |
| Biblioteca e editor | Miniaturas e imagens grandes pressionam heap | Grelha virtualizada e cache em disco com orçamento contabilizado; medir scroll e pico RSS |
| Exportação | Repetição de cópias e ficheiros temporários | Processar por página e publicar depois de validar; simular disco cheio e medir espaço temporário |
| OCR | Modelos e processos simultâneos | Testar memória em 2 GB e 4 GB; benchmark com uma fila de CPU e I/O separada como hipótese |
| Visual | Camadas caras em GPU | Superfícies opacas e animações curtas; medir arranque, jank e tempo de resposta após rotação |
| APK | SDKs, ABIs e modelos ultrapassam orçamento | Medir APK público assinado por ABI e universal, instalação e modelos separados. Meta preferida 10 MB, máximo visado 20 MB. |

O critério de RAM para OCR automático é o requisito de produto. Disponibilidade no instante, temperatura, bateria e tamanho do trabalho entram no teste de viabilidade. Nenhum número de benchmark foi produzido.
