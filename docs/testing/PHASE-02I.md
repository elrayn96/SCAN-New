# Fase 02-I — Refinamento integrado

Base ca8065f da main, após o PR #8. Branch `feat/phase-02i-ux-refinement`. A avaliação do titular e a integração estão pendentes.

Foram inspeccionadas as dez imagens OneDrive e as seis SCAN - New do arquivo fornecido. As marcações são comentários. Os menus ancorados de ordenação e visualização, a pega e as acções compactas orientaram a interacção. Mantiveram-se os recursos locais e a identidade da SCAN. As referências 221110, 221117, 221122, 221126 e 221142 do arquivo original ficam para estudo futuro de captura, limites, páginas, filtros e revisão. Não se incluíram fotografias no APK ou no Git.

Os atalhos passam para duas colunas com menos de 380 dp ou fontes ampliadas. O botão central do painel replica o botão do fundo porque o diálogo modal intercepta os toques. O painel abre expandido e permite arrastar para fechar, sem paragem intermédia artificial. O arranque usa uma saída curta sem espera. A marca textual pode não ser perceptível com animações desactivadas. A Actividade conserva filtros, grupos, contagens, detalhes, acções e ensaios isolados. Uma linha de quatro ícones com contagens pouparia altura, mas precisa de uma decisão sobre a distinção entre fila e tarefas activas. Só aparece «Em desenvolvimento».

## Verificações

No Linux, a compilação de referência e a final pararam no Wrapper ao tentar descarregar gradle-9.3.1-bin.zip (Network is unreachable). Sem SDK, adb, emulador ou dispositivo. Não houve execução de tarefas Android, Lint, JUnit ou Espresso, medições de APK ou capturas. O inventário de fontes passou de 45 para 49 testes JVM e de 33 para 39 instrumentados. A verificação estática conferiu 98 XML, referências de recursos locais, preservação dos nomes de testes, dos 449 IDs da matriz e da configuração técnica. git diff --check sem erros.

## Preparação no Windows

No repositório, com árvore limpa e acesso à Internet para fetch e pull.

```powershell
git status --short --branch
git fetch origin
git switch feat/phase-02i-ux-refinement
git pull --ff-only origin feat/phase-02i-ux-refinement
git rev-parse HEAD origin/feat/phase-02i-ux-refinement
```

Confirmar os dois hashes iguais. Com Gradle, SDK, NDK e dependências em cache, PowerShell com adb no PATH e Galaxy A06 autorizado por USB, executar offline.

```powershell
adb devices
.\gradlew.bat clean :app:assembleDebug :app:assembleRelease :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug --offline --no-configuration-cache
.\gradlew.bat :app:installDebug :app:connectedDebugAndroidTest --offline --no-configuration-cache
Get-ChildItem app\build\outputs\apk -Recurse -Filter *.apk | Select-Object Name, @{Name='MiB';Expression={[math]::Round($_.Length / 1MB, 3)}}
adb shell am start -n com.intellectus.scwn/.MainActivity
```

Para diagnóstico opcional com a aplicação aberta, executar `adb logcat --pid=$(adb shell pidof -s com.intellectus.scwn) -d > scan-02i.log`. Rever os dados antes de partilhar.

## O que deves experimentar na aplicação

- Abre a aplicação pelo ícone após a fechar. Observa se o nome e Intellectus são legíveis na saída do logótipo e se a entrada no Início parece contínua.
- Desliza entre as abas e compara os ícones preenchidos com os contornos. Avalia se reconheces cada destino sem legendas, incluindo o relógio da Actividade.
- No Início, compara os quatro atalhos com os do botão central Criar. Experimenta Scanear e Importar → Imagens ou PDF. Observa a altura ocupada sem o cartão grande, a rotação da cruz e o arrasto pela pega.
- Pesquisa recibo no Início. Abre Filtros, experimenta Hoje, Limpar e Aplicar. Avalia a leitura com o teclado, o espaço para resultados e o painel em vez da página inteira. Toca no sino para avaliar o aviso local.
- Em Ficheiros alterna PDF, Imagem e Todos. Experimenta o sentido da ordenação, Ver como → Grelha e Detalhes, a lupa dentro de Documentos e a pasta com sinal de adição. Avalia o sublinhado, as miniaturas e a facilidade de encontrar os comandos.
- Na raiz de Ficheiros usa Simular pouco espaço e Repor espaço normal. Avalia se a legenda e o aviso explicam os valores fictícios.
- Na engrenagem pesquisa tema, entra em Aparência e regressa. Compara o contraste dos cartões e a visibilidade do fundo nos temas do sistema.

Envia comentários livres, imagens ou vídeos. Não é necessário repetir os testes automáticos manualmente.
