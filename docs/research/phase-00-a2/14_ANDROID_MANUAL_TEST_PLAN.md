# Plano de validação Android

Galaxy A06 com Android 16 como dispositivo inicial. Registar modelo exacto, SoC quando disponível, One UI, versão de cada aplicação instalada, região, conta/plano, orientação e rede. Os guias Pixel requerem um Pixel ou equivalentes de laboratório, e o desempenho em 2 GB requer um segundo aparelho compatível. Ambiente actual sem SDK/ADB, emulador, /dev/kvm ou dispositivo disponibilizado. Nenhuma app foi instalada.

Antes da recolha, criar dados fictícios e a estação de captura. Executar o percurso normal uma vez, repetir por grupo de condições e medir toques, gestos, mudanças de ecrã e confirmações em colunas distintas. Guardar a sequência com a versão da aplicação e os timestamps da própria gravação.

## T01 — Drive, Adobe Scan, OneDrive, Genius Scan; Samsung Camera e Pixel Camera em aparelhos compatíveis

- **Preparação e dados.** Documento A4, folha pouco contrastante, modo avião após instalar e cópia fictícia
- **Passos.** Abrir pela primeira vez, negar e depois permitir câmara; comparar Manual e Auto; pinça e foco antes/depois de captura; flash, timer e volume; duas capturas e revisão.
- **Observação e capturas.** Posição dos controlos, contagem, estados e efeitos ao reabrir
- **Requisitos.** F01 F03 F04 F05 F07
- **Aprovação.** Cada percurso tem versão, sequência e controlo documentados; confirmar que recusa e interrupção preservam estado SCAN quando houver protótipo.

## T02 — Adobe Scan, vFlat, CamScanner, Genius Scan, Snapseed

- **Preparação e dados.** BI fictício conhecido, livro curvo e três imagens fictícias
- **Passos.** Digitalizar frente e verso; tentar só frente; dividir livro e alterar ordem; ajustar recorte, rotação, filtro e comparação Original. Variar texto grande e TalkBack.
- **Observação e capturas.** Ecrã de guia, editor, opção de âmbito, resultado A4 e medição de impressão
- **Requisitos.** F06 F07 F08 F14
- **Aprovação.** Preservar proporções, permitir rever lado/par e documentar gestos concorrentes.

## T03 — Foxit, Xodo, PDFelement, PDFgear e Acrobat

- **Preparação e dados.** PDF fictício com seis folhas numeradas, A4/A5, texto, formulário e link; JPEG e PDF protegido com palavra-passe conhecida
- **Passos.** Importar várias origens, recusar uma permissão, inserir folha branca, duplicar, arrastar e extrair. Anotar e guardar cópia. Reabrir no leitor e verificar texto e links.
- **Observação e capturas.** Grelha, controlo de inserção, falha parcial e saída verificada
- **Requisitos.** F09 F10 F12 F14 F16
- **Aprovação.** Manter relação entre operações e campos nativos. Cada falha aponta que ficheiro ou página ficou incompleta.

## T04 — Adobe Scan, Drive, vFlat, Genius Scan

- **Preparação e dados.** Corpus fictício impresso e manuscrito por idioma, incluindo Changana, página vazia e erro de baixa confiança
- **Passos.** Abrir após instalação limpa no modo avião. Reconhecer manual e auto se oferecidos, mudar idioma, pesquisar, corrigir, copiar e exportar. Capturar pausa e resultado parcial.
- **Observação e capturas.** Resultados e estados por página; captura da primeira utilização; TXT e PDF
- **Requisitos.** F11 F17
- **Aprovação.** Para SCAN, demonstrar OCR local base sem enlace. Idiomas e formatos adicionais são declarados com cobertura medida.

## T05 — Files by Google, My Files, X-plore; Windows File Explorer para comparação

- **Preparação e dados.** Pastas e ficheiros fictícios semelhantes, nomes duplicados, duplicatas exactas e pasta removida
- **Passos.** Pesquisar, seleccionar, mover, etiquetar se suportado, reciclar, restaurar. Repetir com alteração externa. Usar Safe Folder e preparar backup de teste.
- **Observação e capturas.** Menu individual, lote, conflito, confirmação e estado recuperado
- **Requisitos.** F02 F15 F18 F19
- **Aprovação.** Distinguir eliminar e remover dos recentes; não perder etiquetas nem versões após movê-las/restaurá-las na SCAN.

## T06 — Telegram, Chrome, Google Play e Obtainium

- **Preparação e dados.** Três ficheiros de teste e APK autorizado separado; ligar/desligar rede sem alterar dados reais
- **Passos.** Iniciar transferências, mudar tarefa, pausar individualmente, retirar rede, reabrir, retomar, cancelar e validar pacote. Observar permissão de instalação e recusa.
- **Observação e capturas.** Lista de tarefas, falha, descarga retomada, instalador e retorno
- **Requisitos.** F17 F22
- **Aprovação.** Actualização obrigatória da SCAN persiste conforme decisão aprovada, com caminho de reparação. O APK inválido fica fora do instalador.

## T07 — Acrobat, Foxit e Files by Google

- **Preparação e dados.** PDF fictício, certificado de teste, texto/dados fictícios na camada OCR e credenciais autorizadas
- **Passos.** Distinguir desenho e certificado; aplicar censura onde disponível; comparar texto extraído e informação oculta. Proteger um item próprio e simular reinstalação controlada.
- **Observação e capturas.** Aviso de irreversibilidade, captura de saída, relatório de verificação independente
- **Requisitos.** F12 F13 F19
- **Aprovação.** Nenhum texto censurado recuperável na cópia; falha de autenticação preserva original.

## T08 — Definições Android, One UI, Play, TikTok e SCAN protótipo posterior

- **Preparação e dados.** Contas de ensaio, texto longo nos oito idiomas, modo avião
- **Passos.** Alterar aparência no meio de tarefa, reduzir movimento, enviar avaliação offline, editar e religar. Forçar encerramento enquanto edita outro rascunho.
- **Observação e capturas.** Idioma, foco, fila de avaliação e estado pós-recuperação
- **Requisitos.** F01 F18 F20 F21
- **Aprovação.** Sem avaliação duplicada, sem perda de rascunho e com leitura sequencial.
