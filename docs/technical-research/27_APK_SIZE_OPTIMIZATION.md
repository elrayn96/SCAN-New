# Orçamento do APK

Valores em MB decimais de APK distribuído, hipótese de planeamento para universal ARM32+ARM64, sem x86 no release inicial. As fatias são incrementais e excluem dupla contagem intencional. Só o perfil de OCR impresso tem referência parcial de artefactos externos. Alvos 10/20 MB equivalem a 10 000 000/20 000 000 bytes para o gate de ensaio.

| Fatia | Baixo | Alto | Conteúdo |
|---|---:|---:|---|
| Kotlin/Java | 1,0 | 2,0 | aplicação, interface, persistência e câmara |
| Recursos | 0,3 | 0,8 | oito locales e recursos, fontes de UI do sistema |
| Nativo base v7a | 0,4 | 1,0 | kernels CV e JNI |
| Nativo base arm64 | 0,4 | 1,2 | kernels CV e JNI |
| PDF, duas ABI | 1,7 | 3,5 | render/edição e escrita conforme variante |
| Firebase | 1,2 | 3,0 | SDKs essenciais e módulos opcionais, a medir |
| Auxiliares | 0,5 | 1,0 | formatos, protecção e empacotamento |
| Subtotal sem OCR e modelos CV | 5,5 | 12,5 | margem inicial de 7,5–14,5 MB até 20 MB |
| Visão modelos/segmentação/dewarp | 0 | 3,0 | zero se toda visão ficar clássica |
| OCR impresso alternativo compacto | 5,0 | 12,0 | hipótese para runtime e pesos com cobertura a demonstrar |
| Manuscrito, Changana, tabelas e fontes adicionais | em aberto | em aberto | dependem do corpus, modelo, nível de cobertura e licenças |

Cenário compacto conhecido parcialmente: 10,5–27,5 MB antes da última linha. Valores de cada fatia são reservas e não benchmark. Medir build cumulativo e delta isolado para dependências partilhadas. Cenário de ML Kit em [11](11_OCR_ENGINE.md). Trabalho de recursos e ABI prioritário após integrar funcionalidade, sem remover requisitos unilateralmente.

R8 e resource shrinking com keep rules auditadas para JNI/reflexão, recursos vectoriais quando apropriados e layouts partilhados. C/C++ com footprint selectivo, -Oz ou -Os medidos, LTO, -ffunction-sections/-fdata-sections e --gc-sections, visibilidade mínima e stripping de release. Comparar ligação estática e dinâmica, duplicação de libc++/código por ABI e tamanhos comprimido e descomprimido. APK bytes, tamanho instalado (DEX optimizado, libs/activos extraídos), ficheiros do utilizador e espaço de staging/runtime são métricas independentes. [Fontes](39_SOURCES.md#android).
