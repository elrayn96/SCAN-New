# Fase 02-H — validação manual no Galaxy A06

O titular confirmou a aprovação de todos os testes automatizados que executou após a correcção e autorizou o encerramento e a integração. Não comunicou contagem, duração, hash do ensaio final ou resultados manuais individuais. Não generalizar esta confirmação. O primeiro ensaio com falha continua registado no CHECKLIST. Estes casos são regressões manuais pendentes da interface demonstrativa.

## Preparação no Windows

PowerShell, na raiz do projecto com árvore limpa. Internet para obter o código. O commit 318d55e contém a última alteração antes do encerramento documental. Usar a branch da fase para reproduzir exactamente o conteúdo, mesmo após alterações futuras na main.

```powershell
git status --short --branch
if (git status --porcelain) { throw 'Preservar as alterações locais antes de continuar' }
git fetch origin
if ($LASTEXITCODE) { throw 'Falha no fetch' }
git switch feat/phase-02h
if ($LASTEXITCODE) { throw 'Verificar a branch local' }
git pull --ff-only origin feat/phase-02h
if ($LASTEXITCODE) { throw 'Não foi possível actualizar por fast-forward' }
git log -1 --format="%H %s"
git diff --exit-code 318d55efb982429ce7192146a2a16369ca67ae6d HEAD -- app gradle gradlew gradlew.bat build.gradle.kts settings.gradle.kts
if ($LASTEXITCODE) { throw 'A revisão da aplicação mudou' }
```

Offline com SDK, NDK, CMake, Gradle e dependências em cache, depuração USB autorizada e apenas o A06 ligado. Se faltar algum pacote, registar BLOQUEADO. Não desinstalar nem apagar dados para contornar erros de assinatura.

```powershell
adb devices
.\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest --offline --no-configuration-cache
if ($LASTEXITCODE) { throw 'Falha de compilação' }
.\gradlew.bat :app:installDebug --offline --no-configuration-cache
if ($LASTEXITCODE) { throw 'Falha de instalação' }
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:connectedDebugAndroidTest --offline --no-configuration-cache
if ($LASTEXITCODE) { throw 'Guardar o relatório de falha' }
adb shell am start -W -n com.intellectus.scwn/.MainActivity
```

Em caso de reprodução, iniciar a recolha antes do gesto e terminar com Ctrl+C. Se a aplicação reiniciar, voltar a obter o PID. Partilhar somente o excerto relevante, sem dados pessoais.

```powershell
$appPid = adb shell pidof -s com.intellectus.scwn
if (!$appPid) { throw 'Abrir a aplicação' }
adb logcat --pid=$appPid -v threadtime | Tee-Object -FilePath "$env:TEMP\SCAN-02H-$(Get-Date -Format yyyyMMdd-HHmmss).log"
```

## Condições de todos os casos

Usar exclusivamente exemplos da aplicação, sem documentos reais. Não há permissões novas a testar. Começar em retrato, fonte normal e rotação automática activa. Na barra inferior, da esquerda para a direita, casa «Início», pasta «Ficheiros», mais central «Criar», onda «Actividade» e engrenagem «Definições». Os nomes entre aspas identificam também os controlos quando os rótulos não cabem. «Voltar» é o gesto ou botão do Android. Os três pontos à direita de um documento anunciam «Opções de» seguido do nome completo.

Em cada caso, aprovar apenas se todos os resultados se verificarem. Reprovar perante qualquer divergência, encerramento inesperado, sobreposição ou controlo inacessível. Se o ambiente impedir o ensaio, registar BLOQUEADO. Anotar ID, hash, passo e comportamento observado, com captura ou vídeo do gesto e log se houver falha. Para recuperar de uma interrupção, retirar a aplicação da lista de aplicações recentes do Android, reabri-la e repetir apenas a preparação necessária. Isso pode repor os exemplos. Não limpar dados. Cada linha da tabela é o campo de resultado do titular.

### MAN-02H-001 — Arranque e limites · F01-03, F01-12

Objectivo e início — validar a navegação offline com a aplicação fechada e dados de exemplo.

1. Activar o modo de avião e abrir SCAN - New.
2. No Início, arrastar do centro para a direita. Depois iniciar um arrasto curto para a esquerda e regressar ao ponto inicial antes de largar.
3. Deslizar três vezes para a esquerda no corpo, uma aba por vez. Tentar uma quarta vez.
4. Rodar para paisagem, voltar ao retrato e tocar em Ficheiros.

Esperado — os dois primeiros gestos mantêm Início. A sequência é Ficheiros, Actividade, Definições. Criar não abre. O limite e a rotação conservam Definições. Reprovar se houver ciclo ou activação acidental. Recuperar tocando em Ficheiros. Manter o modo de avião.

### MAN-02H-002 — Caminho deslocável · F01-12, F15-08, F15-09

Objectivo e início — separar o gesto interno do gesto de aba, na raiz de Ficheiros, sem filtros.

1. Abrir Documentos, Recibos e Arquivo, por esta ordem.
2. Se o caminho inteiro couber, aumentar temporariamente a fonte do sistema até parte do caminho ficar fora da faixa. Se ainda couber, registar BLOQUEADO para o gesto.
3. Na linha de caminho abaixo do título, arrastar do centro para a direita, largar e repetir no sentido contrário.
4. Voltar a mostrar Recibos no caminho e tocar no nome. Repor a fonte.

Esperado — só o caminho desliza, sem revelar outra aba. O toque abre Recibos. Reprovar se mudar de aba ou abrir uma pasta durante o arrasto. Gravar o gesto. Para recuperar, abrir Ficheiros, Documentos e Recibos.

### MAN-02H-003 — Nome inválido, cancelamento e sincronização · F15-04, F02-01, F02-04

Objectivo e início — verificar a identidade do exemplo Recibo.pdf em Documentos, Recibos.

1. Abrir «Opções de Recibo.pdf» e tocar em Renomear.
2. Substituir o nome por A/B.pdf e tocar em Renomear. Verificar o erro e tocar em Cancelar.
3. Confirmar o nome original. Repetir com Recibo-Teste.pdf e confirmar em Renomear.
4. Conferir a pasta e tocar em Início. Procurar Recibo-Teste.pdf em Recentes.
5. Tocar em Pesquisar documentos e escrever Recibo-Teste. Fechar o teclado se necessário.
6. Tocar na cruz «Limpar» à direita do campo e procurar Recibo.pdf.
7. Limpar, voltar a procurar Recibo-Teste e, nos três pontos do resultado, escolher Renomear. Repor Recibo.pdf, confirmar e regressar ao Início com Voltar.

Esperado — erro no passo 2 sem mutação, um único exemplar actualizado nos passos 4 e 5 e nenhum resultado para o nome antigo no passo 6. Ao repor, o resultado deixa de corresponder à pesquisa. Reprovar duplicação ou resultado desactualizado. Se interrompido, repor o nome pelo mesmo menu.

### MAN-02H-004 — Recentes e selecção · F01-13, F15-18, F20-19

Objectivo e início — manter o contexto durante o retrocesso. Início com Recibo.pdf reposto.

1. Tocar em Ver todos junto de Recentes. Escolher Imagem na faixa de tipos.
2. Rodar e voltar ao retrato. Tocar na seta «Voltar» no canto superior esquerdo.
3. Confirmar Recentes com Todos e manter Recibo.pdf premido.
4. Confirmar com TalkBack que a cruz superior esquerda anuncia «Cancelar selecção». Activá-la. Com TalkBack, usar duplo toque após seleccionar o controlo.
5. Repetir a pressão prolongada, tocar em Eliminar na barra inferior e em Cancelar no diálogo. Usar Voltar para sair da selecção e novamente para regressar à raiz de Ficheiros.

Esperado — Imagem resiste à rotação, o primeiro retrocesso limpa só o tipo e o PDF continua disponível. Reprovar saída prematura de Recentes, descrição errada ou perda do exemplo. Repor TalkBack ao estado inicial.

### MAN-02H-005 — Favoritos vazios e repetição · F15-12, F15-15

Objectivo e início — distinguir filtro sem resultados de pasta vazia. Ficheiros sem favoritos e sem selecção.

1. Abrir Documentos e Recibos. Em «Opções de Recibo.pdf», escolher Adicionar aos favoritos.
2. Nos três pontos «Opções de ficheiros» no topo direito, tocar em Favoritos.
3. Tocar em Imagem. Conferir «Sem resultados. Altera a pesquisa ou os filtros.»
4. Usar Voltar. Repetir Imagem e Voltar.
5. Em «Opções de Recibo.pdf», escolher Remover dos favoritos. Voltar à raiz e tocar em Início.

Esperado — cada retrocesso do passo 4 mantém Favoritos e repõe o PDF. Reprovar se mostrar pasta vazia, abrir a raiz ou duplicar o item. Se necessário, retirar a estrela pelo mesmo menu.

### MAN-02H-006 — Partilha simulada · F03-05, F15-25, F20-19

Objectivo e início — validar o botão sem criar ficheiros. Início com os exemplos originais.

1. Premir o mais «Criar», escolher Juntar documentos e tocar em Escolher documentos.
2. Em Recentes, seleccionar Documento 01.pdf. Confirmar Seguinte desactivado. Seleccionar Recibo.pdf e tocar em Seguinte.
3. Tocar na seta para cima «Subir Recibo.pdf» no cartão de Recibo.pdf. Confirmar a primeira posição.
4. Tocar em Juntar documentos e aguardar Simulação concluída.
5. À direita de Ver localização, tocar no símbolo de nós ligados «Partilhar». Ler o aviso, tocar em Fechar e repetir.
6. Tocar em Concluir.

Esperado — ordem alterada e aviso explícito de resultado fictício nas duas tentativas. Reprovar se abrir a partilha do Android, criar um ficheiro ou perder o resultado ao fechar o aviso. Para recuperar, fechar o diálogo e sair por Concluir.

### MAN-02H-007 — Contraste e recuperação · F17-08, F17-09, F20-01 a F20-03, F20-19

Objectivo e início — conferir textos de falha e cancelamento nos dois temas reais do sistema, com exemplos de Actividade.

1. Em modo claro do Android, abrir Actividade e Todas. Localizar Falhadas e verificar a legibilidade.
2. Abrir Activas, Conversão para PDF e Pausar. Rodar o aparelho e confirmar Em pausa.
3. Tocar em Retomar e depois Cancelar. No diálogo «Cancelar esta tarefa de demonstração?», escolher Cancelar. Confirmar que Pausar reaparece.
4. Voltar, activar o modo escuro do Android e repetir os passos 1 a 3 mantendo o tema escuro.
5. Retirar a aplicação das recentes do Android e reabrir offline. Confirmar que abre e que as abas respondem. Repor tema, rotação, fonte e modo de avião.

Esperado — Falhadas e Cancelar legíveis sem cortes, pausa mantida na rotação, tarefa activa após desistência e arranque sem rede. Reprovar texto indistinto, cancelamento involuntário ou falha ao reabrir. Recolher uma captura por tema. A amostra em Definições, Aparência não substitui o tema do sistema. Não exigir persistência de exemplos após encerramento.

## Registo do titular

| ID | Teste | Resultado | Observações |
|---|---|---|---|
| MAN-02H-001 | Arranque e limites | PENDENTE | |
| MAN-02H-002 | Caminho deslocável | PENDENTE | |
| MAN-02H-003 | Renomeação e pesquisa | PENDENTE | |
| MAN-02H-004 | Recentes e selecção | PENDENTE | |
| MAN-02H-005 | Favoritos | PENDENTE | |
| MAN-02H-006 | Partilha simulada | PENDENTE | |
| MAN-02H-007 | Contraste e recuperação | PENDENTE | |

Responder por ID com PENDENTE, APROVADO, REPROVADO, BLOQUEADO ou NÃO APLICÁVEL. Em caso de falha, indicar passo e sintoma para orientar a correcção e a regressão.
