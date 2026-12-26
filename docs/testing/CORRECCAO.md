# SCAN-New · Correcção de 26 de Dezembro de 2026

**Candidato parcial, sem build Android. Aceitação bloqueada.** Branch feat/phase-05-editor-import. B = f29dd8137e530d911264d7430ba3953ebc036377. PR 14 sem merge. Mantém 0.1.0-alpha (2). Fases 05 e 06 abertas.

## Diagnóstico e percurso

As acções de importação passavam por CreateContent e WorkActivity. A finalização transferia o trabalho para outro editor e apresentava opções de PDF. O percurso principal passou a Criar → Importar → Imagens (Photo Picker) ou PDF (ScanFolder) → CropEditor → Rever e editar → Finalizar → ScanFolder → Guardar. Scan continua a abrir a câmara. A sessão de captura conserva ficheiros, ordem e histórico de página. O serviço serializa um snapshot WorkDocument, sem abrir outro editor. WorkActivity continua para trabalhos antigos e outros fluxos. Os modelos antigos não foram todos migrados.

A identidade é o caminho privado estável. As páginas do mesmo PDF partilham inode com índices diferentes. Esse formato exige suporte local a hard links. A grelha desloca as vistas vizinhas antes do fim do gesto. O histórico de ordem ainda termina com o diálogo. A imagem 45 também é escura no recorte. Não há demonstração de que o preto fosse exclusivamente um problema de cache. Foram isoladas transparência, falha de leitura e resposta obsoleta. Conferir com páginas sintéticas coloridas.

## Testes e limites

JDK 21, Linux, sem SDK, adb ou kotlinc independente. Antes e depois, o wrapper tentou obter gradle-9.3.1-bin.zip e terminou com java.net.SocketException Network is unreachable antes da configuração Foojay. Zero testes Android executados. Não há APK, vídeo, validação do provider ou medições de aparelho. 138 XML de recursos e Manifest analisados com ElementTree. Nomes de strings, cores, arrays e desenhos referenciados nas alterações cruzados com recursos. Esta análise não resolve tipos Kotlin. git diff --check sem erros. Os testes novos incluem SessionTest, WorkStoreTest, CreateScreenTest e RefinementTest. O teste de pasta já usa DialogChecks para esperar o estado da janela. A falha anterior não foi reproduzida. Confirmar foco, animação e janela activa. Verificar permissões, câmara, sessão vazia e argumentos de fixture nos testes de câmara antes de interpretar skips.

Oito executáveis host terminaram com êxito. Repetir na raiz com Bash.

```bash
set -e
for f in app/src/test/cpp/*.cpp; do
  g++ -std=c++17 -O2 -Iapp/src/main/cpp "$f" -o /tmp/runscan
  /tmp/runscan --check
done
```

| Indicador sintético | B | candidato |
|---|---:|---:|
| Acertos e falsos positivos | 15/15 e 0/5 | 15/15 e 0/5 |
| IoU e erro de canto | 0,991847 e 0,00240741 | iguais |
| p50 / p95 detector em ms | 0,857 / 2,046 | 1,115 / 3,126 |
| RSS KiB | 2176 | 2176 |
| Filtros 900×675 ms | 27,26 / 34,82 | 29,21 / 37,27 |
| Filtros 3000×2250 ms | 332,59 / 368,02 | 333,10 / 388,20 |

C++ inalterado. A variação não prova melhoria. paper_test registou 8008 valores recortados no preset 7 contra zero no 6. Investigar a fotografia com a mesma exposição antes de alterar curvas. Sem testes reais em branco sobre branco ou de halos.

## Decisões em aberto

- [PDFBox Android](https://github.com/TomRoush/PdfBox-Android), com.tom-roush:pdfbox-android:2.0.27.0, Apache 2.0. Solicita-se autorização para um protótipo isolado. Medir transitivas, licenças, APK, ARM32/64, memória, rotação de MediaBox/CropBox e selecção antes de integrar. PdfRenderer é usado na prévia. Uma única fonte integral intacta em Auto é copiada byte a byte, com contagem verificada. Misturas e edições de PDF ficam bloqueadas. Não presumir preservação de assinaturas.
- Sem referência física e associação inequívoca frente/verso, a exportação dos modos 2, 3 e 8 fica bloqueada. Confirmar tipos de tamanho conhecido e como recolher medidas dos restantes. Não inferir escala por pixels.
- [Samsung A06](https://www.samsung.com/africa_fr/smartphones/galaxy-a/galaxy-a06-black-128gb-sm-a065fzkgafb/) e [Camera2](https://developer.android.com/reference/android/hardware/camera2/params/StreamConfigurationMap). A ficha do sensor não garante uma saída JPEG disponível à app. Comparar tamanhos expostos e dimensões gravadas. Não há medição Infinix ou Samsung nesta bancada.
- [Sauvola](https://scikit-image.org/docs/stable/auto_examples/segmentation/plot_niblack_sauvola.html) adapta a decisão a média e desvio locais. Otsu global é mais simples mas sensível à iluminação desigual. CLAHE pode ampliar ruído. Não trocar o motor sem corpus de texto fino e carimbos.
- JobScheduler, um trabalho por vez. Reagenda ao abrir se houver ticket. Marcador impede repetir criação incerta, sem recuperação transaccional de um PDF parcial após interrupção do provider. Confirmar a pasta antes de repetir. Alerta interno do último evento. Sem notificação Android do serviço. Índice de exportações não sincroniza alterações externas. Progresso de páginas e cancelamento cooperativo em Actividade antes da escrita. Margem fixa de 12 pt. Recibo vertical com largura de 420 pt e altura crescente quando a proporção ultrapassa a área útil A5. Sem classificador novo.

## Rastreabilidade

I = IMPLEMENTADO NÃO VALIDADO. B = BLOQUEADO. N = NÃO IMPLEMENTADO integralmente. A evidência nesta tabela é inspecção de código. Nenhum T foi aprovado.

| ID | Símbolo ou ficheiro | Teste | Estado | Evidência ou lacuna |
|---|---|---|---|---|
| N01 | MainActivity.openCreation | T01 | I | Câmara |
| N02 | ScanActivity.receive | T01 | I | Captura para recorte |
| N03 | CreateViews.importChoices | T02 | I | Menu mantido |
| N04 | ScanActivity.photos | T02 | I | Picker múltiplo |
| N05 | ScanFolder.onCreate | T04 | I | Gestor sem introdução |
| N06 | ScanFolder.other | T04 | I | OpenMultipleDocuments |
| N07 | ScanActivity.imported | T02 | I | Recorte directo |
| N08 | CaptureSession.appendSource | T05 | I | Índice por página |
| N09 | CropEditor.refresh | T07 | I | Mesma sessão |
| N10 | ScanActivity.onCreate | T08 | I | Back regressa a recorte |
| N11 | ScanActivity.acceptPage | T12 | I | Lança gestor |
| N12 | PdfJob.onStartJob | T16, T19 | B | Apenas fontes suportadas |
| I01 | ScanActivity.receiveSources | T02, T03 | I | Ordem e cópia incremental |
| I02 | ScanFolder.load | T04 | N | Árvore própria e Outro, sem atalhos adicionais |
| I03 | CaptureSession.restore | T06, T08 | I | Índice persistido e compatibilidade a testar |
| I04 | ScanPdf.save | T19 | B | Composição nativa por autorizar |
| I05 | ScanActivity.showImport | T27 | N | Progresso por ficheiro e retry em conjunto, sem detalhe individual completo |
| E01 | CropEditor.attach | T07 | I | Ferramentas de recorte |
| E02 | CropEditor.refresh | T07, T08 | I | Visibilidade por etapa |
| E03 | EditHistory.save | T34 | N | Histórico de ordem não persiste após confirmação |
| E04 | ScanControls.decode | T09 | N | Retry principal, sem skeleton completo |
| E05 | HomeViews.tool | T35 | I | Controlos partilhados |
| R01 | SessionGrid.show | T10 | I | Grelha adaptável |
| R02 | SessionGrid.track | T10 | I | Reflow em MOVE, cancelamento e acções acessíveis |
| R03 | SessionGrid.visible | T11 | I | Janela limitada e cache |
| R04 | SessionGrid.track | T10 | B | Sem vídeo |
| G01 | ScanFolder.layout | T12 | I | Ecrã completo com componentes partilhados |
| G02 | ScanFolder.createFolder | T13, T15 | N | Hierarquia implementada, paridade de ordenação incompleta |
| G03 | ScanFolder.filename | T14, T17 | I | Valida nome e propõe sufixo |
| G04 | InlineSearch.searchBar | T15 | N | Sem todos os filtros |
| G05 | ScanFolder.allowed | T16 | I | Restringe ao grant primário exacto |
| G06 | PdfJob.submit | T18, T26, T27 | N | Snapshot e índice, interrupção SAF pendente |
| G07 | WorkActivity.finalizePdf | T12 | I | Opções removidas |
| P01 | SettingsPanel.selector | T20, T25 | N | Três preferências, margens fixas |
| P02 | PdfJob.submit | T22, T23 | B | Medidas e associação pendentes |
| P03 | ScanPdf.render | T21, T24 | N | Auto parcial, sem PDF misto |
| P04 | ScanPdf.save | T18, T19 | B | Texto misto pendente |
| P05 | app/build.gradle.kts | T20 | I | Versão preservada |
| Q01 | ScanActivity | T28, T29 | N | Sem correcção adicional demonstrada |
| Q02 | PageImage.rectify | T30 | N | Filtros existentes, fidelidade por medir |
| Q03 | ReviewCache.rendered | T09, T36 | N | Cache existente reutilizada, sem PSS |
| Q04 | SessionGrid.place | T10, T34 | N | Movimento local sem auditoria global |
| Q05 | InlineSearch.searchBar | T31 | N | Entrada e Limpar, fecho inverso pendente |
| Q06 | HomeScreen.refreshBadge | T32 | N | Apenas último evento |
| Q07 | DemoFiles.sync | T33 | N | Produção sem seed inicial, migração e cache por medir |
| Q08 | ScanActivity.closeSession | T34, T35 | B | Modal preservado, comparativo físico pendente |

## Evidência recebida, por ordem cronológica

1. `fotos/Screenshot_20261226_104335_SCAN - New.png` — Início com exemplos
2. `fotos/Screenshot_20261226_104342_SCAN - New.png` — Arranque
3. `fotos/Screenshot_20261226_104349_SCAN - New.png` — Sino vazio
4. `fotos/Screenshot_20261226_104400_SCAN - New.png` — Recentes expandidos
5. `fotos/Screenshot_20261226_104407_SCAN - New.png` — Sobreposição no scroll
6. `fotos/Screenshot_20261226_104418_SCAN - New.png` — Pesquisa
7. `fotos/Screenshot_20261226_104425_SCAN - New.png` — Limpar com fundo azul
8. `fotos/Screenshot_20261226_104429_SCAN - New.png` — Ordenar
9. `fotos/Screenshot_20261226_104445_SCAN - New.png` — Período
10. `fotos/Screenshot_20261226_104448_SCAN - New.png` — Ordenação
11. `fotos/Screenshot_20261226_104456_SCAN - New.png` — Resultados de imagem
12. `fotos/Screenshot_20261226_104501_SCAN - New.png` — Visualização
13. `fotos/Screenshot_20261226_104504_SCAN - New.png` — Grelha
14. `fotos/Screenshot_20261226_104508_SCAN - New.png` — Detalhes
15. `fotos/Screenshot_20261226_104512_SCAN - New.png` — PDF em lista
16. `fotos/Screenshot_20261226_104515_SCAN - New.png` — PDF em grelha
17. `fotos/Screenshot_20261226_104523_SCAN - New.png` — Espaço simulado
18. `fotos/Screenshot_20261226_104526_SCAN - New.png` — Alerta simulado
19. `fotos/Screenshot_20261226_104530_SCAN - New.png` — Menu de visualização
20. `fotos/Screenshot_20261226_104535_SCAN - New.png` — Pastas em grelha
21. `fotos/Screenshot_20261226_104543_SCAN - New.png` — Ordem
22. `fotos/Screenshot_20261226_104611_SCAN - New.png` — Pastas
23. `fotos/Screenshot_20261226_104614_SCAN - New.png` — Actividade provisória
24. `fotos/Screenshot_20261226_104617_SCAN - New.png` — Definições
25. `fotos/Screenshot_20261226_104620_SCAN - New.png` — Tema
26. `fotos/Screenshot_20261226_104626_SCAN - New.png` — Idioma
27. `fotos/Screenshot_20261226_104631_SCAN - New.png` — PDF
28. `fotos/Screenshot_20261226_104636_SCAN - New.png` — Digitalização
29. `fotos/Screenshot_20261226_104640_SCAN - New.png` — Espaço divergente de 17
30. `fotos/Screenshot_20261226_104644_SCAN - New.png` — Segurança
31. `fotos/Screenshot_20261226_104648_SCAN - New.png` — Alertas
32. `fotos/Screenshot_20261226_104652_SCAN - New.png` — Versão 0.1.0-alpha 2
33. `fotos/Screenshot_20261226_104657_SCAN - New.png` — Criar
34. `fotos/Screenshot_20261226_104702_SCAN - New.png` — Criar na pesquisa
35. `fotos/Screenshot_20261226_104706_SCAN - New.png` — Imagens ou PDF
36. `fotos/Screenshot_20261226_104709_SCAN - New.png` — Introdução de imagens rejeitada
37. `fotos/Screenshot_20261226_104723_SCAN - New.png` — Introdução PDF rejeitada
38. `fotos/Screenshot_20261226_104730_SCAN - New.png` — Vazio fora do âmbito
39. `fotos/Screenshot_20261226_104740_SCAN - New.png` — Junção fora do âmbito
40. `fotos/Screenshot_20261226_104747_SCAN - New.png` — Recorte 4/4 escuro
41. `fotos/Screenshot_20261226_104750_SCAN - New.png` — Revisão mostra contínua
42. `fotos/Screenshot_20261226_104821_SCAN - New.png` — Página 1 preta
43. `fotos/Screenshot_20261226_104840_SCAN - New.png` — Editor duplicado
44. `fotos/Screenshot_20261226_104843_SCAN - New.png` — Reordenação escura
45. `fotos/Screenshot_20261226_104848_SCAN - New.png` — Original escuro no recorte
46. `fotos/Screenshot_20261226_104902_SCAN - New.png` — Acções erradas
47. `fotos/Screenshot_20261226_104914_SCAN - New.png` — Diálogo de destino rejeitado
48. `fotos/Screenshot_20261226_104931_SCAN - New.png` — Progresso
