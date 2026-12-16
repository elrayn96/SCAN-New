# 03-A — Câmara manual e correcções da 02-J

Em 16 de Dezembro de 2026 o titular autorizou a integração da 02-J com pendências no PR #10. Base c0656354c9470c7b37951312575907f7daf9187e. Branch feat/phase-03a-camera. A referência experimental feat/mvp mantém-se em afeb22eb6034c5bce4bc17ad533410da5bc2ff6e. A decisão de integração não equivale à aprovação de testes.

## Âmbito e decisões

- Marca e nome num único recurso de arranque. A janela de saída acrescenta o rodapé. A máscara e a duração iniciais continuam dependentes do Android.
- Painéis e notificações com opacidade 246/255, cerca de 96%. Cartões normais mantidos. Segmentar os documentos a castanho, os outros conteúdos a azul e o disponível a verde ou vermelho, com legenda. Arrasto pelo conteúdo quando a deslocação interna chega ao topo.
- Extensão fixa fora da edição e teclado automático. Notificações locais com estados de leitura em memória e exemplo alternável em Debug.
- Câmara traseira através de CameraX 1.4.2 (core, camera2, lifecycle, view), única nova permissão CAMERA. Visor e captura ligados ao ciclo de vida. Análise contínua adiada para a 03-B para evitar trabalho sem consumidor.
- Modos identificam a intenção. Flash e lanterna dependem do equipamento. O som opcional da aplicação não contorna restrições do sistema.
- Fotografias JPEG reais na pasta privada noBackupFilesDir/manual-camera. ID, sequência, orientação EXIF e modo registados no nome e índice pages.tsv. Apenas as páginas concluídas são reabertas. A miniatura direita é uma redução interpolada. Revisão limitada a 1600 píxeis no maior lado. A fotografia original fica intacta. Reserva preventiva de 8 MiB antes da captura, sem garantia de espaço para qualquer tamanho de JPEG.
- A sessão pode sobreviver ao encerramento e permanece privada até descarte confirmado. Não existe exportação, tratamento por modo, recorte ou detecção nesta entrega. O visor anterior de demonstração permanece isolado para testes de regressão do fluxo antigo.

## Verificações

Conferência estática de 103 XML, referências, preservação de 449 IDs funcionais e git diff --check. Inventário de 62 testes JVM e 44 instrumentados. O ensaio físico CameraDeviceTest requer argumento cameraFixture=true, acesso previamente concedido, sessão vazia e uma folha sem dados pessoais em frente à câmara. Não se activa numa instalação normal. Deixa a fotografia de ensaio na sessão para revisão.

As tentativas de assembleDebug, assembleRelease, assembleDebugAndroidTest, testDebugUnitTest, lintDebug e connectedDebugAndroidTest ficaram bloqueadas antes das tarefas. A distribuição Gradle 9.3.1 não está na cache e a rede não permite obtê-la. O ambiente não tem adb nem ligação USB ao Galaxy A06. Sem evidência de compilação, execução, APK, memória ou latência. A confirmação em hardware, incluindo a primeira abertura, o flash e a recuperação após interrupções, continua pendente.

## O que deves experimentar na aplicação

1. Abre a aplicação a frio. Observa a nitidez do primeiro símbolo e do nome. No sino escolhe Alternar exemplo, lê o item Por ler e toca nele. Compara a hierarquia e o contraste.
2. Abre Criar e Filtros. Puxa a partir do conteúdo. Avalia se o gesto distingue bem deslocação, toque e fecho.
3. No Início abre o menu de Recibo.pdf e escolhe Renomear. Escreve Aula e compara com Criar → Documento vazio. Observa foco, selecção e sufixo.
4. Em Ficheiros escolhe Todos e desce a Simular pouco espaço. Compara as legendas e o aviso nos dois temas do telefone.
5. Em Scanear enquadra uma folha A4 impressa, um recibo fictício e um cartão sem dados pessoais. Experimenta a focagem, zoom, volume e luz. Observa a demora até à revisão e a legibilidade das letras pequenas.
6. Usa Adicionar página e a miniatura direita. Compara ordem, orientação, contador e facilidade de retomar a sessão. O X com Descartar elimina as fotografias dessa sessão. Escolhe Continuar para as preservar.

Aguardar avaliação livre antes de integrar. A fase 03-B requer autorização própria.
