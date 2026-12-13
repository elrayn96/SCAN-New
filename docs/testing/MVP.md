# SCAN - New · Relatório experimental de 14 de Dezembro de 2026

**MVP parcial.** Não existe evidência de compilação Android desta revisão. Não entregar como versão validada. Não usar documentos sensíveis. Os testes indicados pelo titular correspondem ao Início anterior.

## Base e decisões

O [PR 7](https://github.com/elrayn96/SCAN-New/pull/7) propõe o Início demonstrativo de `feat/home-review` (a6bfdb7) sobre `main` (03abe9b). A branch `feat/mvp` parte do Início testado. A publicação da branch segue a orientação directa do titular para trabalhar no GitHub. Sem integração na main, tag ou release. Os [commits](https://github.com/elrayn96/SCAN-New/commits/feat/mvp) e a [comparação completa](https://github.com/elrayn96/SCAN-New/compare/a6bfdb7...feat/mvp) incluem os ficheiros de entrega.

A base tinha navegação e ecrãs demonstrativos. Mantiveram-se logótipo, fundo, cartões, dock, gestos, Kotlin, Views, JNI, C++17, ARM32 e ARM64. Mantêm-se com.intellectus.scwn, 0.0.1-alpha (1), API mínima 26, compile/target 36 e versões de ferramentas. A actividade de demonstração permanece interna, sem entrada no lançador. A bateria antiga dirigida a essa actividade cobre as fixtures e não certifica o novo percurso.

## Cobertura

[Matriz dos 449 requisitos](MVP_COVERAGE.csv) com prioridades técnicas provisórias. Há 172 parciais, 194 pendentes e 83 bloqueados. Parcial inclui código que ainda exige ensaio Android. Os IDs D/I/T/V originais foram preservados.

| Prioridade | Código disponível | Limite de aceitação |
|---|---|---|
| P0 | Câmara traseira manual, importação e edição, PDF, biblioteca privada, cópia SAF, leitor, partilha e recuperação de um rascunho | Falta compilar, instalar, executar de ponta a ponta, reabrir o PDF noutro leitor e validar permissões |
| P1 | Grelha com selecção e arrasto, extracção, imagens e ZIP, árvore SAF, favoritos, reciclagem, marcador, tema e tamanho | Sem gestor completo de pastas, impressão, OCR, pesquisa de texto, assinaturas, anotações, segurança avançada ou fila durável |
| P2 | Mantida a operação local | Sem serviços, contas, avaliações ou actualização. Faltam integrações autorizadas, configuração de serviço, artefactos assinados e testes de integridade |

## Limites e riscos

- A única permissão adicionada é CAMERA, pedida ao capturar. API Camera da plataforma, obsoleta, escolhida para evitar novas dependências. Uma captura por abertura. Testar proporção da pré-visualização, rotação EXIF, flash, foco, volume, exposição e ausência de câmara. Sem detecção automática ou modos especializados.
- A selecção começa em Documents quando suportado. O titular escolhe ou cria SCAN - New. A biblioteca é privada. A desinstalação apaga os dados internos. A cópia externa é independente e é relida para conferir SHA-256. Interrupção ou provider sem releitura podem deixar ficheiro parcial ou não verificado. Inspeccionar o destino antes de repetir. Não há sincronização externa ou movimentação destrutiva na árvore. Renomear e reciclar afectam apenas o exemplar privado.
- Um único rascunho incremental com AtomicFile. Novas entradas acrescentam páginas. Limpar antes de outro documento, depois de confirmar a exportação. Desfazer em memória até 32 estados. Não há versões persistentes nem expiração. Fontes privadas sem referência podem consumir espaço. Uma importação falhada em lote pode conservar PDFs anteriores. Bloquear edições concorrentes e validar falta de espaço antes de uso prolongado.
- O executor serial evita descodificar todas as imagens ao mesmo tempo. Não garante sobrevivência de tarefas à morte do processo. O cancelamento é cooperativo. PdfDocument pode reter memória nativa. A biblioteca constrói vistas por documento. Ensaiar lotes grandes e dispositivos de 2 GB.
- A importação simples conserva os bytes do PDF privado. Juntar ou editar converte páginas em imagens após aviso, perdendo texto, ligações, assinaturas e formulários na cópia. PDFs protegidos são recusados. Os cinco níveis limitam resolução, sem garantia de tamanho distinto ou estimativa. A contagem de páginas não certifica todo o conteúdo. Sem redacção permanente, cofre, autenticação ou encriptação documental.
- Não se adicionaram bibliotecas, modelos, fontes ou serviços. Usaram-se APIs Android e dependências já declaradas (AndroidX e Material sob Apache 2.0, JUnit 4 sob EPL 1.0 para testes). Sem auditoria transitiva nesta máquina. Não há modelos locais de OCR integrados nem motor aprovado para reescrita estrutural ou redacção segura.
- A câmara usa superfície escura e controlos do sistema. Editor e leitor usam comandos horizontais, ícones e diálogos. A biblioteca usa símbolos PDF em vez de miniaturas de todas as capas. Cor configurável limitada à selecção na barra. O explorador SAF apresenta uma lista simples. Sem capturas reais ou comparação visual final. Verificar dimensões, sombras, contraste, temas, teclado, acessibilidade e alinhamento no A06.

## Verificações

- JUnit 4.13.2 com compilador Kotlin independente e alvo JVM 17, 67 testes aprovados, dos quais 26 novos. Incluem geometria, nomes Unicode, ordenação, estado, histórico, checkpoints e tipos MIME. Não exercitam APIs Android.
- 89 XML analisados com validação estática de referências locais e controlo da matriz original. Sem alterações na configuração Gradle, JNI, C++ ou ícones de lançamento. git diff --check sem erros. Estas verificações não substituem AAPT, compilador Android ou Lint.
- Nove casos novos em MvpTest, ainda sem execução. Incluem navegação e recriação, PDF multipágina, partilha por URI, renomear e restaurar, cancelamento, entradas inválidas, cor, rotação e ZIP. Usar apenas equipamento de teste com dados sintéticos.
- As tentativas de compilação inicial, final e de testes ligados pararam no Wrapper antes das tarefas. Gradle 9.3.1 não estava em cache. O acesso a services.gradle.org devolveu java.net.SocketException, Network is unreachable. Sem SDK Android, adb ou dispositivo neste ambiente. Não foi possível verificar build, Lint, JNI em execução, ABIs empacotadas, assinatura, alinhamento de 16 KB, velocidade, PSS, CPU, bateria ou tamanhos. Os cerca de 8 MB referidos pelo titular não foram medidos aqui. Sem APK reutilizado.

## Validação em PowerShell

Na raiz, com as versões e caches do projecto. Interromper ao primeiro erro. Usar dispositivo de teste e salvaguardar documentos antes de substituir a instalação.

```powershell
git fetch origin
git switch feat/mvp
git pull --ff-only origin feat/mvp
git status -sb
git log --oneline --name-status a6bfdb7..HEAD
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --offline --no-configuration-cache
if ($LASTEXITCODE) { throw 'Falha na compilação ou nos testes' }
.\gradlew.bat clean :app:assembleDebug :app:assembleRelease :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug --offline --no-configuration-cache
if ($LASTEXITCODE) { throw 'Build incompleto' }
adb devices
.\gradlew.bat :app:connectedDebugAndroidTest --offline --no-configuration-cache
if ($LASTEXITCODE) { throw 'Verificar relatório Android' }
adb install -r app\build\outputs\apk\debug\app-debug.apk
if ($LASTEXITCODE) { throw 'Instalação falhou' }
adb shell monkey -p com.intellectus.scwn -c android.intent.category.LAUNCHER 1
adb shell dumpsys meminfo com.intellectus.scwn
$dir = Join-Path ([Environment]::GetFolderPath('Desktop')) 'SCAN-New-Exports'
New-Item -ItemType Directory -Force $dir | Out-Null
$apk = Join-Path $dir 'SCAN-New-v0.0.1-alpha-MVP-Partial.apk'
Copy-Item 'app\build\outputs\apk\debug\app-debug.apk' $apk -Force
Get-Item $apk | Select-Object Name,@{Name='MiB';Expression={[math]::Round($_.Length/1MB,3)}}
Get-FileHash $apk -Algorithm SHA256
```

## Ensaio de aceitação no Samsung Galaxy A06

1. Activar modo de avião. Abrir, negar câmara, regressar e autorizar. Capturar folhas sintéticas A e B pelo botão de adicionar página. Importar uma imagem C.
2. Recortar quatro cantos, rodar, aplicar cinzento e desfazer. Arrastar C antes de A. Sair, fechar a aplicação, reabrir o rascunho e conferir C, A, B.
3. Gerar PDF A4. Escolher a pasta e conferir as três páginas num leitor independente. Repetir o nome e verificar que não houve substituição.
4. Reiniciar a aplicação, pesquisar, renomear, marcar favorito, abrir, mudar de página, fechar e verificar posição. Partilhar apenas o PDF sintético. Reciclar e restaurar.
5. Importar PDF com texto, verificar texto no original partilhado. Cancelar a conversão e confirmar original intacto. Repetir com ficheiro truncado, protegido, URI revogada e armazenamento de teste cheio. Interromper exportação e procurar cópias incompletas.
6. Repetir com tema escuro, fonte ampliada, rotação, gestos e botões. Validar também API 26, ARM32, ARM64, 2 GB e páginas de memória de 16 KB. Guardar evidências antes de aprovar.
