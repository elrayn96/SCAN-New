# Primeiro ensaio no Galaxy A06

O teste DockGestureTest cria a barra sem XML. O construtor agora aceita atributos nulos e continua a encaminhá-los para FrameLayout. O teste original mantém os três gestos e exige exactamente uma abertura. A compilação local do agente parou ao obter Gradle 9.3.1. Não há aprovação física.

## Instalar

Na raiz do projecto, com o telemóvel desbloqueado, depuração USB autorizada e cache preenchida, executar em PowerShell.

```powershell
adb devices -l
.\gradlew.bat :app:installDebug --offline --no-configuration-cache
if ($LASTEXITCODE -eq 0) { adb shell am start -n com.intellectus.scwn/.MainActivity }
```

Se falhar, parar e enviar as primeiras linhas com e: e a tarefa FAILED. Não desinstalar. Se instalar, verificar se há MP ou Auto no topo de Scanear. Usar folhas sem dados pessoais. Não descartar trabalho real.

## O que deves experimentar na aplicação

1. Em Início arrasta a barra inferior da aplicação para cima, a partir de um espaço entre ícones. Criar deve abrir uma vez. Fecha. Um pequeno toque ou gesto horizontal não deve abrir Criar. Evita a faixa de gestos do sistema.
2. Abre Scanear. Toca em Auto ou MP no topo. Escolhe outra resolução, se houver. Foca uma palavra, arrasta o sol para os dois lados e toca noutra palavra. A imagem deve clarear e escurecer e o sol deve regressar ao centro.
3. Fotografa uma A4 com uma palavra a lápis sobre mesa escura. Compara os quatro limites com o contorno. Ajusta um canto e uma aresta. A lupa deve mostrar a região ajustada. Desfaz e refaz. Toca em adicionar página e consulta o último JPEG no menu MP. Regista o valor pedido e o gravado.
4. Fotografa outra folha sobre fundo claro. Activa contínua no convite. Captura uma terceira página e toca na miniatura. Em Rever e editar, desliza, amplia com dois dedos e arrasta a imagem ampliada. A página não deve mudar durante a exploração.
5. Nos três círculos escolhe Preto e branco. Mantém a imagem premida para comparar a escrita. Aplica só à página actual. Confirma que as outras conservaram a cor. Na régua experimenta 90° e 270°. Verifica que apenas o recorte aparece e cancela.
6. Toca no X. Espera aviso e três acções verticais. Cancela e verifica a mesma página. Volta a sair e guarda o rascunho. Reabre Scanear e confirma ordem, recorte e filtro. Apenas com páginas fictícias, descarta e reabre antes de dez minutos. Escolhe Recuperar e confere as páginas.
7. Se algo falhar, indica o número do passo, acção, resultado e captura sem dados pessoais. Os restantes ensaios estão em SCAN-25.md.

Para verificar separadamente a compilação dos testes sem os executar nem instalar no telefone, usar .\gradlew.bat :app:assembleDebugAndroidTest --offline --no-configuration-cache.
