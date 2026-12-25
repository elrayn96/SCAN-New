# Editor e importação · candidato de 25 de Dezembro de 2026

## Estado e rastreabilidade

Base local indicada pela branch 04, 4878a4ee2a0c4f94be64c63344ddfbe5636e4a76. A correcção de diálogo e9578aabe466ff8ae3752aa3c7e3782580c32ee4 faz parte da entrega. PR 13 aberto, integração bloqueada pela revisão automática. Main observada em 81679597c8a483f0ff4e4813c0660f159e912ee4. A árvore calculada para a integração coincide com a ponta da 04. A branch feat/phase-05-editor-import partiu dessa ponta. Sem integração da 05. A versão do modal já está na base 4878a4e.

## Resultados anteriores e mudanças a verificar

| Ensaio | Relato anterior | Intervenção e limite |
|---|---|---|
| T01 | Segunda imagem ausente | Mantido arranque nativo. Uma segunda imagem não é objectivo. Sem medição A06. |
| T02 | Auto e 12,5 MP | Auto explícito, cruzamento JPEG normal e alta resolução com CameraX. Conferir tamanho no ficheiro. |
| T03 | Funcional, movimento fraco | Expansão seguida de contracção em LensFeedback. Resultado real de AF. |
| T04 | Texto inferior à câmara nativa | JPEG 100, tempos e dimensões. Sem prova de paridade. |
| T05 | Estável | Histerese visual e expiração independente do disparo. |
| T06 | Falha sobre branco | Nova tentativa de baixo contraste em document.hpp. Ainda falha com ruído. |
| T07 | Falhou | CropEditor.redetect relê a fotografia orientada com limite 2048, tenta 512 e 288, rejeita resposta obsoleta. Preserva ajuste se falhar. |
| T08 | Passou | Régua e botões de quarto de volta, retorno táctil nos ângulos notáveis. |
| T09 | Passou | Histórico adicional de estrutura por documento. |
| T10 | Passou | Cache instrumentada e vizinhos. |
| T11 | Parcial | Persistência do convite ao atingir 2, ocultação em 5, reapresentação em 10. |
| T12 | Animação visível, demora | Bloqueio e opacidade, protecção de conclusão, medição separada de JPEG e persistência. |
| T13 | Parcial | Ver 12 verificações. Cobertura global incompleta. |
| T14 | Ícones e amostras difíceis | Vectores próprios, amostras de 96 por 70 dp e acções com descrição. |
| T15 | Aceitável provisoriamente | Mantido diálogo compacto. |
| T16 | Qualidade insuficiente | Ganho de papel revisto no automático e quadro, comparação na mesma curvatura. Falta validação com lápis e assinaturas reais. |
| T17 | Sem queda, lento | Registo de tempos e dimensões. Sem medição física nova. |
| T18 | Reprocessamento | Registo de acertos por resolução, miniaturas visíveis, geração de pedidos, reutilização de prévias. Persistem reconstruções de vistas. |
| T19 | Sem queixa | Regressão necessária após alterações. |

## Decisões e fontes

[CameraX](https://developer.android.com/media/camera/camerax/analyze), [CameraCharacteristics](https://developer.android.com/reference/android/hardware/camera2/CameraCharacteristics), [HAL](https://source.android.com/docs/core/camera) e [StreamConfigurationMap](https://developer.android.com/reference/android/hardware/camera2/params/StreamConfigurationMap). A resolução do sensor não prova que a configuração simultânea prévia, análise e JPEG permite 50 MP. O mapa máximo e modo de pixel máximo não foram activados. Não simular com interpolação. Sem evidência para atribuir o processamento proprietário do A06 ou do Infinix HOT 12 PLAY a um algoritmo específico. Comparar primeiro o JPEG sem ajustes. Um valor de qualidade maior pode aumentar bytes e tempo, sem melhorar foco. ZSL, extensões e ajustes manuais de redução de ruído ficam por medir no hardware.

[Office Lens](https://www.microsoft.com/en-us/research/blog/office-lens-snap/) inspira intervenção manual sem prender o canto à aresta. A implementação actual do OneDrive é desconhecida. Não foi adicionado modelo. Para medir em contexto real usar dez cenas por combinação de fundo e luz, com folha, livro, cartão, recibo e negativos. Marcar quatro vértices normalizados na fotografia orientada, registar ausência explicitamente. Separar teste por cena, nunca por fotograma. Comparar IoU, erro médio pela diagonal, rejeições, falsos positivos e tempo até estabilidade nas mesmas condições. Sem novas fotografias privadas no Git.

[SAF](https://developer.android.com/training/data-storage/shared/documents-files), [PdfRenderer](https://developer.android.com/reference/android/graphics/pdf/PdfRenderer), [LoadParams](https://developer.android.com/reference/android/graphics/pdf/LoadParams), [arranque](https://developer.android.com/develop/ui/views/launch/splash-screen). Escolhidos componentes do sistema sem nova dependência. Fonte privada imutável, página de PDF identificada por índice a partir de zero. PdfRenderer desenha só a prévia. Uma imagem renderizada não oferece pesquisa, edição de formulários nem links. Não há exportação da Fase 06. Senha em memória, sem recuperação automática, API 35+. Não presumir que todas as restrições de um PDF podem ser inspeccionadas. Testar apenas documentos fictícios autorizados.

WorkStore em noBackupFilesDir/works5 guarda cada manifesto por substituição e originais por UUID. WorkDocument escreve assinatura SCN5, identificador, nome, vista, tabela de versões e índices dos estados. Até 40 comandos estruturais recuperáveis. Cada confirmação do editor de imagem constitui um comando. Revisão da câmara copiada pelo botão de pilha, sem migrar nem apagar o rascunho antigo. A divisão mantém o original. Falha de escrita da segunda parte tenta retirar a primeira. Interrupção do processo entre gravações não é transaccional. Uma importação ainda não confirmada pode ter de ser repetida. Falta recolha completa de ficheiros órfãos, isolamento de PDFs não fiáveis, reconciliação de editores concorrentes, reabertura automática da selecção de importação e confirmação de limites sob pressão. Usar material descartável. Sem garantia de ausência de perda neste candidato.

## Medições locais

Oito programas C++ com g++ -std=c++17 -Iapp/src/main/cpp -O2 e --check, contra sete anteriores. Executar cada ficheiro de app/src/test/cpp separadamente. Computador Linux, dados artificiais, uma corrida antes e outra depois.

| Medida | Base | Candidato |
|---|---:|---:|
| Correcções, falsos positivos | 15/15, 0/5 | 15/15, 0/5 |
| IoU e erro | 0,991847 e 0,00240741 | iguais |
| Ruído, contraste 8 | 38/60 | 39/60 |
| p50 e p95 do detector em ms | 0,822 e 2,063 | 0,920 e 2,497 |
| RSS do ensaio em KiB | 2176 | 2176 |
| Filtros 900 × 675 em ms | 27,99 e 31,33 | 30,13 e 41,08 |
| Filtros 3000 × 2250 em ms | 325,51 e 373,17 | 317,06 e 515,90 |

P95 pior nesta amostra, repetir com carga controlada. paper_test por preset registou zero pixels saturados no automático e quadro, 275591 no binário. Isto não prova legibilidade. Sem APK ou métricas de Android. O wrapper 9.3.1 falhou antes das tarefas por rede inacessível, adb ausente. XML e referências verificados estaticamente (137 ficheiros). 449 IDs conservados. Contagem textual de métodos de teste 86→91 e 57→59, não execuções. O relatório anterior de 58/60 não permite inferir totais sem XML. DialogChecks aguardou um diálogo que permaneceu aberto. Hipótese de foco/IME, cancelamento explícito e espera pelo foco requerem repetição. CameraDeviceTest exige cameraFixture=true, permissão e pasta vazia. CameraPreviewTest exige permissão, câmara, ausência de JPEG e auto desligado. Não apagar dados para forçar execução.

## O que deves experimentar na aplicação

1. No Galaxy A06 usa apenas materiais fictícios. Prepara uma folha A4 com letras de 8 e 12 pontos, linha fina e lápis, duas imagens identificadas A e B e dois PDF com três páginas numeradas, um com senha conhecida. Guarda primeiro quaisquer rascunhos importantes.
2. Em Criar escolhe a origem e toca em Abrir no editor local. A interface de demonstração antiga ainda existe abaixo. Em Ficheiros ou Actividade usa Documentos locais. Na revisão de uma digitalização toca na pilha para copiar a sessão.
3. No editor, + insere, ajustes abre o recorte, visto devolve a edição, grelha ordena, três pontos abre operações. Mantém uma miniatura premida para seleccionar e toca noutras. No diálogo de ordem usa toque para posição ou pressão longa para arrastar. Aplica e confirma os números, depois desfaz.
4. Faz cada linha abaixo a partir de uma sessão independente. Regista PASS se todos os resultados forem observados, FAIL se incorrectos, PARTIAL se incompletos ou SKIP com motivo. Desvio de ordem, UI bloqueada, texto perdido, ficheiro alterado ou duplicação de captura são falhas. Reporta ID, versão, acção, esperado, observado e tempos. Não envies fotos pessoais.

| ID | Acções e resultado exigido |
|---|---|
| R01 | Arranque frio/quente 5 vezes, claro/escuro, sem logo duplicado/flash; medir tempos. |
| R02 | Instalação nova Auto, menu MP, seleccionar cada modo, capturar e verificar JPEG efectivo; comparar 12/50 com nativa sem prometer 50. |
| R03 | Foco em texto pequeno centro/extremidade, slider sol, reset, animação, zoom inalterado; luz fraca. |
| R04 | Mesma A4 nativa/SCAN, luz natural/artificial, original e filtros a 100%, guardar diagnóstico sem dados pessoais. |
| R05 | Contorno 10s, tremor, movimento real, remover folha, espessura visível. |
| R06 | Branco sobre branco, castanho/vinho/preto, sombras, recibo, caderno, cartão, teclado/parede; falsos positivos. |
| R07 | Alterar crop manual, auto-recorte editor, undo/redo, sem documento preserva crop, mudar página durante detecção. |
| R08 | Captura lenta, 20 taps rápidos/volume, botão desactivado, reactivação, erro/cancelamento, contador único e animação. |
| R09 | Rotação rectificada, 30→120→30, wrap, régua, ícones, cancelar/confirmar, controlos superiores. |
| R10 | Filtros 8×0/50/100, ajustes, tinta/lápis/assinatura, actual/seleccionadas/todas, press-hold original e release. |
| R11 | 5 páginas, voltar a já processada, cache hit, shimmer só quando necessário, swipe/pinch/pan, mudança rápida sem resultado errado. |
| R12 | Contínua: aceitar após 2, X, reaparecer após 10, ignorar 3 (não bloqueante), animações Sim/X. |
| R13 | Modal saída cancelar/guardar/retomar/descarte recuperar antes e expirar depois de 10min. |
| R14 | Microinteracções em todos os ecrãs, pesquisa, filtros de lista, notificações/contador, settings, menus, 12 efeitos individuais, animações desactivadas, TalkBack e fonte grande. |
| R15 | 20+ páginas, alta resolução, cache, memória, aquecimento, sem crash, guardar/reabrir, medir tempos e frames. |
| R16 | Dialog directFolderActionAndCompactDisplayMenu: reproduzir fluxo real, fechar e reabrir, teste isolado e suite. |
| P01 | Importar 1 e várias JPEG/PNG/WebP/HEIC, EXIF, ordem, cancelar, crop automático e manual. |
| P02 | Importar vários PDFs, escolher páginas, preview lazy, texto/links/forms/bookmarks/vectores preservados na fonte. |
| P03 | PDF protegido: password correcta/errada/cancelar, lote parcial, sem log de segredo. |
| P04 | Partilhar uma/várias imagens e PDF de outras apps, abrir PDF externo, cold/warm, sessão existente, grant revogado. |
| P05 | Lote misto câmara+imagem+PDF, adicionar antes/depois/fim, cancelar picker sem alteração. |
| P06 | Ficheiro grande/corrompido, low storage, erro parcial, retry, cancelar e process death, sem perda. |
| P07 | Criar vazio, adicionar blank, dimensões/orientações mistas, estado vazio válido. |
| P08 | Horizontal/contínua, zoom, miniaturas, contador e posição restaurada. |
| P09 | Multi-select, seleccionar todas/limpar, acções contextuais, eliminar e undo. |
| P10 | Drag reorder primeira/última, autoscroll, mover para posição, cancelar, confirmar e undo. |
| P11 | Duplicar, editar duplicado sem alterar fonte, substituir e desfazer. |
| P12 | Inserir páginas e inverter ordem, undo/redo. |
| P13 | Juntar documentos mistos, ordem, originais intactos, cancelar/erro. |
| P14 | Dividir em intervalos, manter/eliminar original com confirmação, erro parcial sem perda. |
| P15 | Extrair selecção, ordem correcta, fonte preservada, undo se removida. |
| P16 | Histórico misto estrutural+filtros/crop/rotação, lote atómico, novo comando invalida redo, isolamento de documentos. |
| P17 | Guardar novo/substituir, conflito nome, permissão/erro, preservação original; distinguir draft de PDF final. |
| P18 | Autosave, vários drafts, fechar/retomar, process death, migração de draft antigo, actividade real. |
| P19 | Aviso antes de rasterização, cancelar, fonte PDF intacta, testar capacidades realmente implementadas. |
| P20 | Regressões: modo avião, permissão câmara, rotação aparelho, minimizar/reabrir, temas, fonte grande, TalkBack, Android 8 e 2GB se disponível. |

## R14 em detalhe

1. Dispara e segue a fotografia até à miniatura, sem novo incremento.
2. Toca em texto e depois no limite. O anel cresce e contrai. Falha de foco deve atenuar o anel.
3. Mantém e solta um ícone. Deve reduzir ligeiramente e regressar ao tamanho normal.
4. Arrasta a página a meio, inverte a direcção e solta. Confirma posição sem salto.
5. Toca +90 e −90 com ângulo inicial de 30 graus. Deve voltar a 30.
6. Move canto e lado. Verifica máscara, lupa correspondente e inclinação.
7. Cruza 45 graus devagar com vibração activa e inactiva. Respeitar o sistema.
8. Muda para a página 8. Confirma miniatura destacada e faixa deslocada.
9. Abre filtros e roda o dispositivo. Confirma acesso aos comandos e ausência de sobreposição.
10. Mantém a fotografia premida e solta. Apenas a tonalidade deve mudar.
11. Sai, cancela e volta. Verifica fundo atenuado e estado inalterado.
12. Move e elimina uma página de teste. Observa se a lista acompanha sem flash. Regista reconstrução visível como falha.

Repetir toques no Início, Criar, Ficheiros, pesquisa, ordenação, Actividade, Definições e notificações. Confirmar que o contador diminui uma vez. A animação de todas as listas, menus, notificações e reordenação não foi concluída.

## Tempos e memória

PowerShell com um só dispositivo autorizado. Usar primeiro na versão anterior e depois na candidata. Executar antes de abrir a aplicação. A propriedade é temporária. Se o sistema não autorizar a mudança, omitir ScanTiming e registar SKIP.

```powershell
$run = Read-Host "antes ou depois"
$log = Join-Path $env:TEMP "scan-$run"
$old = adb shell getprop log.tag.ScanTiming
adb shell setprop log.tag.ScanTiming DEBUG
adb shell dumpsys gfxinfo com.intellectus.scwn reset
adb logcat -T 1 -v time ScanTiming:D '*:S' > "$log-timing.txt"
```

Em R15 captura 20 páginas, navega 1→5→1 cinco vezes e amplia a terceira. Pára o log com Ctrl+C e recolhe os dados antes de fechar.

```powershell
adb shell dumpsys meminfo com.intellectus.scwn > "$log-memory.txt"
adb shell dumpsys gfxinfo com.intellectus.scwn framestats > "$log-frames.txt"
if ($old) { adb shell setprop log.tag.ScanTiming $old } else { adb shell "setprop log.tag.ScanTiming ''" }
adb shell am start -W -n com.intellectus.scwn/.MainActivity
```

Compara TOTAL PSS, percentagem de frames lentos, cacheHit, decode, requestToJpeg, persist e render. Divide us por 1000 para ms. Não somar jpeg com eventos que já abrange. Para arranque frio encerra somente após guardar, abre pelo ícone. Para quente usa Home e regressa. Para morno sai com Voltar e reabre enquanto o processo existe. TotalTime não mede a transição visual completa.

## Cobertura individual

D conforme pedido. I indica o caminho de código existente para ensaio, parcial onde indicado. T Android não executado. V pendente em todas as linhas. WorkDocumentTest cobre estrutura, WorkStoreTest cobre a fonte PDF.

| ID | Requisito | I · símbolo | Ensaio |
|---|---|---|---|
| F09-01 | Importação de uma ou várias imagens. | WorkActivity.picker  | P01 |
| F09-02 | JPEG, PNG, WebP e HEIC, quando suportado. | WorkStore.inspect  | P01 |
| F09-03 | Importação de vários PDFs. | WorkStore.pdf  | P02 |
| F09-04 | Importação de PDFs protegidos. | WorkActivity.unlock (parcial) | P03 |
| F09-05 | Pedido de palavra-passe. | WorkActivity.unlock (parcial) | P03 |
| F09-06 | Tratamento de restrições e mecanismos de recuperação autorizados. | WorkStore.pdf (parcial) | P03 |
| F09-07 | Importação através do menu Partilhar do Android. | ShareActivity.receive (parcial) | P04 |
| F09-08 | Abertura de PDFs provenientes de outras aplicações. | ShareActivity.receive (parcial) | P04 |
| F09-09 | Combinação de imagens, PDFs e capturas da câmara. | WorkActivity.source  | P05 |
| F09-10 | Detecção automática de margens em imagens importadas. | WorkStore.inspect  | P01 |
| F09-11 | Gestão de erros de importação. | WorkActivity.importFiles (parcial) | P06 |
| F09-12 | Importação de ficheiros grandes. | WorkStore.copy (parcial) | P06 |
| F09-13 | Importação parcialmente concluída. | WorkActivity.importFiles (parcial) | P06 |
| F09-14 | Preservar texto nativo, formulários, hiperligações, marcadores e gráficos vectoriais sempre que a operação tecnicamente o permitir. | WorkStore.raw (parcial) | P19 |
| F09-15 | Investigar como informar o utilizador quando determinada edição exigir rasterização ou afectar elementos existentes. | WorkActivity.launchScan (parcial) | P19 |
| F10-01 | Visualização de páginas. | WorkActivity.draw (parcial) | P08 |
| F10-02 | Miniaturas. | WorkActivity.tile (parcial) | P08 |
| F10-03 | Navegação horizontal. | ReviewStrip (parcial) | P08 |
| F10-04 | Visualização contínua. | WorkActivity.draw (parcial) | P08 |
| F10-05 | Selecção múltipla. | WorkActivity.toggle  | P09 |
| F10-06 | Reordenação por arrastamento. | WorkActivity.arrange  | P10 |
| F10-07 | Eliminação de páginas. | Spread.remove  | P09 |
| F10-08 | Duplicação. | Leaf.duplicate  | P11 |
| F10-09 | Substituição. | Spread.insert  | P11 |
| F10-10 | Inserção. | Spread.insert  | P12 |
| F10-11 | Adição de páginas em branco. | WorkActivity.blank  | P07 |
| F10-12 | Inversão da ordem. | WorkActivity.options  | P12 |
| F10-13 | Divisão de documentos. | WorkActivity.split (parcial) | P14 |
| F10-14 | Extracção de páginas seleccionadas. | WorkDocument.extract  | P15 |
| F10-15 | Junção de documentos. | WorkActivity.saved  | P13 |
| F10-16 | Mistura de páginas de diferentes dimensões. | WorkStore.raw  | P07 |
| F10-17 | Desfazer e refazer através de um histórico unificado. | WorkDocument.undo  | P16 |
| F10-18 | Guardar como novo documento. | WorkActivity.persist (parcial) | P17 |
| F10-19 | Substituir documento existente. | WorkActivity.saved (parcial) | P17 |
| F10-20 | Recuperação de alterações não guardadas. | WorkStore.read (parcial) | P18 |
| F10-21 | Movimentação por posição. | WorkActivity.arrange  | P10 |

## Actividades do roteiro

1. Importação de imagens. P01
2. Importação de múltiplas imagens. P01
3. Importação de documentos PDF. P02
4. Importação de múltiplos documentos PDF. P02
5. Integração com a partilha do Android. P04
6. Tratamento de documentos protegidos por palavra-passe. P03
7. Criação de documentos vazios. P07
8. Criação de páginas vazias. P07
9. Combinação de páginas digitalizadas e importadas. P05
10. Adição de páginas. P05
11. Substituição de páginas. P11
12. Duplicação de páginas. P11
13. Eliminação individual e múltipla. P09
14. Reordenação por arrastamento. P10
15. Movimentação para uma posição específica. P10
16. Inversão da ordem das páginas. P12
17. Junção de documentos. P13
18. Divisão de documentos. P14
19. Extracção de páginas. P15
20. Selecção múltipla. P09
21. Sistema unificado de desfazer e refazer. P16
22. Integração com o armazenamento de rascunhos. P18
