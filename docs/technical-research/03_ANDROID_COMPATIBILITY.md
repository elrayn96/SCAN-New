# Compatibilidade Android

Proposta de build mínimo API 26, compilação e ensaio API 36, com revisão de targetSdk e comportamento por atribuição de permissões. Seleccionar um conjunto fixo AGP/Gradle/JDK/Kotlin pelas tabelas do fornecedor e gravá-lo no wrapper e no catálogo de versões antes do POC. AGP 8.5.1 e NDK r28 são referências mínimas para empacotamento e alinhamento de 16 KiB conforme o guia citado, condicionadas à combinação requerida por SDK 36. JNI com CMake, API C estável, uma política coerente para libc++, builds reproducíveis e símbolos de depuração separados.

| Versão / ABI | Ensaio obrigatório |
|---|---|
| API 26–28 | Permissão de câmara, SAF, credenciais biométricas do dispositivo disponíveis conforme API e hardware, notificações, instalação sideload |
| API 29–32 | Scoped Storage, permissões URI, regras de serviços em primeiro plano, integridade de bibliotecas e contratos de biometria por API |
| API 33–36 | Notificações runtime quando aplicável, idioma por aplicação, importação autorizada, timeout e tipos de FGS, escrita URI e instalação autorizada |
| armeabi-v7a e arm64-v8a | Mesma cobertura e modelos, teste real ARM32, alinhamento ELF e APK, testes em dispositivo de páginas 16 KiB |
| x86/x86_64 | Perfil de desenvolvimento e emulador quando a cadeia e os SDKs tiverem binários correspondentes |

Debug usa assinatura de desenvolvimento e instrumentação. Release usa chave protegida fora do repositório, R8, recursos reduzidos e pipeline de verificação. Medir universal ARM32+ARM64 e splits como informação de contingência. Verificar `zipalign -c -P 16 -v 4 app.apk`, `apksigner verify --verbose --print-certs app.apk`, segmentos ELF e `adb shell getconf PAGE_SIZE`. A verificação do ZIP e a dos ELF cobrem riscos distintos.

```sh
adb devices -l
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
adb shell getprop ro.product.cpu.abilist
adb shell getprop ro.soc.model
adb shell cat /proc/cpuinfo
adb shell head -n 5 /proc/meminfo
adb shell wm size
adb shell wm density
adb shell dumpsys media.camera
adb shell df -h /data /sdcard
adb shell getconf PAGE_SIZE
```

Registar RAM e ABI reportadas no aparelho. Android 16 no Galaxy A06 foi indicado pelo proprietário e precisa de confirmação por ADB. Consultar [fontes Android](39_SOURCES.md#android).
