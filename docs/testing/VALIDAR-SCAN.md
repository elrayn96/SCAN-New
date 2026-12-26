# SCAN-New · Guia local de ensaio

Candidato parcial. Não usar em documentos pessoais. Não exige checkout, pull ou aplicar.ps1. Branch de origem feat/phase-05-editor-import. Guarda ZIP e manifesto em Downloads com os nomes originais. Usa uma pasta de projecto sem ligações simbólicas. Se houver alterações locais incompatíveis, pára e conserva a cópia. O manifesto cobre os ficheiros entregues. A equivalência dos restantes depende de teres a base indicada. Não há ficheiros para apagar ou renomear.

## 1. Conferir antes de copiar

PowerShell. O bloco valida o ZIP e os ficheiros, prepara a cópia de segurança e mostra o destino. Guarda também uma cópia privada das tuas outras alterações locais.

```powershell
$ErrorActionPreference='Stop'
Set-Location 'C:\WORK\Projectos\Personal\SCAN-New'
$root=(Get-Location).Path
if ((Resolve-Path (git rev-parse --show-toplevel)).Path -ne $root) { throw 'Raiz incorrecta' }
git status --short --branch
git rev-parse HEAD
$dl=Join-Path $HOME 'Downloads'
$zip=Join-Path $dl 'SCAN-New-Correccao.zip'
$m=Get-Content (Join-Path $dl 'SCAN-New-Manifesto.json') -Raw | ConvertFrom-Json
if ((Get-FileHash $zip).Hash -ne $m.sha256) { throw 'ZIP diferente' }
$dir=Join-Path $env:TEMP ([guid]::NewGuid().ToString())
$bak=Join-Path $HOME ("SCAN-backup-"+[guid]::NewGuid())
Add-Type -AssemblyName System.IO.Compression.FileSystem
$z=[IO.Compression.ZipFile]::OpenRead($zip)
try {
 if ($z.Entries.Count -ne $m.files.Count) { throw 'Contagem' }
 foreach($entry in $z.Entries){
  $n=$entry.FullName
  if ($n -cnotin $m.files.path -or $n -match '(^/|:|\\|(^|/)\.\.(/|$)|^\.git/)') { throw $n }
 }
} finally { $z.Dispose() }
Expand-Archive -LiteralPath $zip -DestinationPath $dir
foreach($f in $m.files){
 $n=$f.path
 if((Get-FileHash -LiteralPath (Join-Path $dir $n)).Hash -ne $f.sha256){ throw $n }
 if(Test-Path -LiteralPath $n){
  $hash=(Get-FileHash -LiteralPath $n).Hash
  if($hash -notin $f.allowed){ throw "Alteração local em $n" }
  $dst=Join-Path $bak $n
  New-Item -ItemType Directory -Force -Path (Split-Path $dst) | Out-Null
  Copy-Item -LiteralPath $n -Destination $dst
 } elseif($f.status -eq 'M'){ throw "Falta $n" }
}
$verified=$dir
Write-Output "Base conferida nos caminhos do pacote. Backup em $bak"
```

## 2. Aplicar na mesma janela somente após sucesso

```powershell
if (!$verified -or $verified -ne $dir) { throw 'Verificação pendente' }
foreach($f in $m.files){
 $dst=Join-Path $root $f.path
 New-Item -ItemType Directory -Force -Path (Split-Path $dst) | Out-Null
 Copy-Item -LiteralPath (Join-Path $dir $f.path) -Destination $dst -Force
 if((Get-FileHash -LiteralPath $dst).Hash -ne $f.sha256){ throw $dst }
}
git diff --check
git status --short
```

## 3. Compilar e instalar

Usa as versões do projecto já em cache, incluindo distribuição do wrapper, SDK, NDK, CMake e plugins. Sem novas dependências. Se o Gradle falhar, pára antes da instalação. Não uses um APK antigo. Confirma um único dispositivo autorizado e assinatura compatível. Não desinstales a aplicação.

```powershell
Set-Location 'C:\WORK\Projectos\Personal\SCAN-New'
.\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug --offline --no-configuration-cache --stacktrace
if ($LASTEXITCODE) { throw 'Falha no build' }
adb devices -l
```

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
if ($LASTEXITCODE) { throw 'Instalação não confirmada' }
adb shell am start -W -n com.intellectus.scwn/.MainActivity
```

Para instrumentação, usa um perfil de ensaio sem dados pessoais. O Gradle pode substituir ou remover pacotes de teste. Confere os relatórios em app/build/reports e os testes ignorados.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest --offline --no-configuration-cache --stacktrace
adb shell dumpsys meminfo com.intellectus.scwn
adb shell dumpsys gfxinfo com.intellectus.scwn framestats
adb logcat -d -b crash -t 80 > "$env:TEMP\scan-crash.txt"
```

Revê os logs em privado e oculta identificadores, caminhos e conteúdo. Para T10 e T11 inicia a gravação antes do toque e termina com Ctrl+C depois de largar. Usa nomes diferentes em cada ensaio.

```powershell
adb shell screenrecord --time-limit 45 /sdcard/Download/SCAN-T10.mp4
adb pull /sdcard/Download/SCAN-T10.mp4 "$env:TEMP"
```

## 4. Ensaios físicos pendentes

Começa com T01–T05 e T12–T18. Se a navegação divergir, anota a primeira etapa incorrecta. T19, T22 e T23 são bloqueios conhecidos. Não aprovar por aparecer uma mensagem de erro.

Prepara três imagens A/B/C com texto fino e cores diferentes, dois PDFs nativos numerados de duas e três páginas, um PDF de 21 páginas e uma folha de teste. Usa pasta SCAN - New em Documents, concedendo acesso apenas a ela. Começa cada importação simples sem uma sessão anterior activa. Para ensaios de revisão entra por Criar → Importar → Imagens → seleccionar → confirmar → Rever e editar. Para destino toca Finalizar. Regista por teste versão, tema, aparelho, resultado de cada passo, tempo e imagem ou vídeo. Qualquer divergência, perda de páginas ou bloqueio é falha. Depois de cada teste volta ao início, confirma que os originais abrem, restaura as preferências e remove apenas cópias de ensaio. Repete T03 e T08 após erros.

### T01

1. No Início toca Criar e Scan.
2. Enquadra a folha, toca no obturador uma vez e verifica o contador 1/1.

**Critério** — Criar→Scan→capturar→Cropping, sem editor intermédio.

### T02

1. No menu Criar toca Importar e Imagens.
2. Marca A, B, C e confirma. Compara os números e a sequência devolvida.

**Critério** — Criar→Importar→Imagens abre Photo Picker imediatamente; seleccionar 3 imagens→Cropping com 3 páginas, sem câmara.

### T03

1. Repete T02 e volta sem confirmar.
2. Repete desde a revisão com três imagens e confere que ainda há três.

**Critério** — Cancelar picker não cria nem altera sessão.

### T04

1. Toca Criar, Importar e PDF.
2. Confere a árvore, toca Outro e cancela o selector Android.

**Critério** — Importar→PDF abre gestor interno imediatamente; origens reais, Outro abre picker externo.

### T05

1. No gestor marca primeiro o PDF de duas páginas e depois o de três.
2. Confirma e percorre as cinco miniaturas.

**Critério** — Seleccionar dois PDFs de 2 e 3 páginas→Cropping com 5 páginas na ordem.

### T06

1. Em T05 toca Rever e editar, Importar e Imagens.
2. Junta A e toca + para capturar B. Confere sete páginas.

**Critério** — Acrescentar imagem e captura à sessão PDF sem perder páginas.

### T07

1. No recorte arrasta um canto e um lado.
2. Toca Rever e editar e confere as ferramentas e a ausência do convite.

**Critério** — Cropping só ferramentas de recorte; Rever e editar só ferramentas de edição.

### T08

1. Aplica Cinzento, roda 30°, confirma e move B para a primeira posição.
2. Volta, altera só um canto de A e regressa. Testa Desfazer.

**Critério** — Review→Back→alterar recorte→Review preserva filtro/rotação/ordem/histórico; só uma página recalculada.

### T09

1. Alterna A e C dez vezes, roda o aparelho e selecciona B.
2. Verifica cor, número inferior e posição na faixa.

**Critério** — Miniaturas claras, números, selecção, scroll, sem preto ou flashes ao mudar rapidamente.

### T10

1. Com seis páginas toca Reordenar.
2. Mantém A premida, arrasta até D e pára sem largar. Confere B C D A E F no vídeo. Larga e confirma.

**Critério** — Reorder 6 páginas: gravar vídeo do movimento antes de largar; página segue dedo, outras deslizam.

### T11

1. Com 21 páginas arrasta a primeira até à margem inferior.
2. Inverte o percurso, cancela, repete e usa Desfazer e Refazer. Confirma e reabre.

**Critério** — Reorder 20+ páginas, autoscroll, cancelar, undo/redo animados, ordem final correcta.

### T12

1. Na revisão toca Finalizar.
2. Conta os ecrãs até ao campo do nome.

**Critério** — Finalizar abre directamente gestor interno, sem formulário/diálogo/editor adicional.

### T13

1. Com teclado fechado confere as duas linhas superiores.
2. Abre o teclado e roda o telefone.

**Critério** — Confirmar posições exactas Back/Guardar, segunda linha criar pasta/pesquisar, campo inferior.

### T14

1. Toca no nome, escreve X, move o cursor e acrescenta .pdf.pdf.
2. Confirma uma única extensão no ficheiro.

**Critério** — Tocar nome default abre teclado e selecciona nome inteiro; escrever X substitui, extensão protegida.

### T15

1. Escreve Y, cria Teste, pesquisa Tes e abre Teste.
2. Fecha a pesquisa e volta à revisão. Reabre Finalizar e confere Y.

**Critério** — Criar pasta, pesquisar, navegar, manter nome; Back volta Review intacto mesmo em subpasta.

### T16

1. Na raiz escreve A16 e toca Guardar.
2. Espera confirmação e abre Documents/SCAN - New/A16.pdf em Os Meus Ficheiros.

**Critério** — Guardar na raiz Documents/SCAN - New e abrir em gestor externo.

### T17

1. Entra em Teste e grava A17 duas vezes.
2. Compara o primeiro ficheiro e o novo nome sugerido antes de confirmar.

**Critério** — Guardar em subpasta escolhida, conflito de nome sem sobrescrever.

### T18

1. Reordena C A B, roda B e filtra C.
2. Grava. Abre o resultado noutra app e compara também Recentes, Ficheiros e Actividade.

**Critério** — PDF multipágina com recorte/filtro/rotação e ordem correcta, leitor externo e indexação.

### T19

1. Importa PDF e A.
2. Tenta gravar, seleccionar e copiar uma frase no leitor. Repete com filtro numa página e procura aviso prévio.

**Critério** — PDF misto nativo+imagem, texto seleccionável nas páginas intactas, aviso em rasterização necessária.

### T20

1. Em Definições abre PDF, muda os três selectores, reinicia e volta ao mesmo menu.
2. Confere Finalizar.

**Critério** — Preferências só em Definições, persistem após reinício, sem opções no Finalizar.

### T21

1. Exporta A em cada formato nas duas orientações.
2. Verifica MediaBox em pontos 595×842, 420×595, 612×792 ou inversos.

**Critério** — A4/A5/Letter e orientações, verificar dimensões reais e proporções.

### T22

1. Escolhe A5 horizontal, captura frente e verso do mesmo BI fictício e tenta guardar.
2. Mede as duas faces e a folha no leitor.

**Critério** — Cartão frente/verso com A5+horizontal configurados: A4 vertical, duas faces na mesma folha, escala física.

### T23

1. Escolhe Letter, usa uma face e depois dois cartões de teste distintos.
2. Confere escala contra régua e emparelhamento.

**Critério** — Cartão uma face, Letter configurado; A4 vertical; vários cartões sem emparelhamento errado.

### T24

1. Em Auto captura talão curto, longo, fotografia e A4.
2. Exporta separadamente. Compara também um PDF original intacto.

**Critério** — Auto: recibo curto/longo, fotografia, documento, PDF nativo; dimensões coerentes.

### T25

1. Com a mesma foto de alta resolução exporta cinco nomes distintos.
2. Anota bytes, detalhes finos a 100% e tamanho físico.

**Critério** — Cinco níveis de tamanho: bytes e legibilidade comparados com mesma fonte.

### T26

1. Gera 20 imagens, volta ao Início e abre Actividade.
2. Cancela antes da escrita. Repete e envia para segundo plano. Em perfil de ensaio usa adb shell am kill com.intellectus.scwn e reabre. Conta ficheiros.

**Critério** — Geração em segundo plano, progresso, cancelamento, morte de processo, retry sem duplicação.

### T27

1. Usa cópias inválida e protegida, revoga acesso à pasta de ensaio e simula espaço insuficiente só em emulador.
2. Repete e reabre o rascunho.

**Critério** — URI revogado, PDF inválido/protegido, falta de espaço, falha SAF; rascunho preservado.

### T28

1. Em Scan compara Auto e 12 MP com a câmara nativa.
2. Toca para focar, arrasta o sol e toca de novo. Dispara duas vezes rapidamente. Regista dimensões JPEG e tempo até à miniatura.

**Critério** — Câmara Auto/12 MP, capacidades reais 50 MP, foco/exposição, shutter e latência.

### T29

1. Inclina a folha clara sobre mesa clara.
2. Introduz sombra e reflexo, ajusta manualmente um canto e toca Auto-detectar com pouca evidência.

**Critério** — Auto-recorte claro/branco sobre branco, reflexos, editor redetecta, manual preservado.

### T30

1. Em revisão percorre oito filtros.
2. Mantém a foto premida e larga. Compara o mesmo texto e traço fino no PDF a 100%.

**Critério** — Filtros e comparação original, letras pequenas, sombras, cores, saída final.

### T31

1. Abre e fecha Pesquisa nos três contextos.
2. Escreve A, toca Filtros quando disponível e Limpar. Filma a entrada e saída.

**Critério** — Pesquisa animada Home/Ficheiros/destino, Limpar sem fundo, ripple.

### T32

1. Sem eventos abre o sino.
2. Guarda um PDF, volta ao Início, observa o número e abre o sino duas vezes.

**Critério** — Notificações vazias sem exemplos, badge real quando houver evento.

### T33

1. Abre Ficheiros e depois Definições, Armazenamento.
2. Compara com o volume Android. Confere ausência de simulação e presença de A16.

**Critério** — Armazenamento real em ambos ecrãs, remoção seed sem apagar ficheiros reais.

### T34

1. Captura várias páginas, activa contínua, roda pela passagem 359°/0° e testa histórico.
2. Fecha, cancela, guarda rascunho e retoma. Descarta só uma cópia e procura recuperação antes de dez minutos.

**Critério** — Rascunho, modal de saída, modo contínuo, rotação/régua, undo/redo, regressões existentes.

### T35

1. Repete T07 e T13 com TalkBack, texto grande, ambos temas e animações desligadas.
2. Anota API e ABI.

**Critério** — Acessibilidade, tema claro/escuro, redução de movimento, Android 8+ e ABI quando disponíveis.

### T36

1. Com 21 páginas percorre a grelha e a revisão três vezes.
2. Recolhe meminfo e gfxinfo antes e após. Sem aparelho de 2 GB assinala não medido.

**Critério** — 2 GB RAM/20+ páginas, cache, tempo, memória, sem ANR/OOM; marcar não medido se sem hardware.
