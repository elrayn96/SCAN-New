# SCAN - New — Development Checklist

## 26 de Dezembro de 2026 · candidato correctivo

- [ ] Bloqueadores N12, G02/G04/G06 e PDF misto. T01–T36 pendentes. [Matriz](docs/testing/CORRECCAO.md) · [Guia](docs/testing/VALIDAR-SCAN.md)

## Fase 05 em ensaio · 25 de Dezembro de 2026

- [ ] F09 e F10 com implementação parcial. Testes Android e validação física pendentes. Não encerrar 04 ou 05. [Matriz e roteiro](docs/testing/PHASE-05.md).

## 25 de Dezembro — digitalização

- [ ] [Revisão consolidada](docs/testing/SCAN-25.md). I parcial, T nativo parcial, V pendente. Confirmar JPEG, F18-05, modal, contraste e desempenho no A06.

Estado inicial: Phase 01 — Project Foundation.

## 22 de Dezembro de 2026 — 03 e 04

- [ ] Fase 03 integrada localmente. Confirmar detecção real, gestos, arranque, memória e recuperação no A06.
- [ ] Fase 04, F08-01 a F08-22 implementados para ensaio. Testes nativos parciais. Compilação, instrumentação, fidelidade e validação física pendentes. F08-23 em investigação.
- [ ] [Evidência e roteiro](docs/testing/PHASE-04.md). Nenhuma aprovação inferida.

## Regras de acompanhamento

D = especificação aprovada; I = implementação; T = testes executados com resultados registados; V = validação dos critérios de aceitação. Marcar a caixa apenas após validação aplicável. `—` significa estado ainda não registado, não aprovação. Registar bloqueios, adiamentos aprovados e evidências na documentação correspondente. A investigação de concorrentes não equivale a validação da SCAN - New.

Os IDs F01–F22 e os textos abaixo são preservados da matriz A.2. São inventário de investigação, não aprovação automática de todas as propostas. Resolver conflitos com decisões do titular antes de implementar. IDs P são controlos complementares de projecto.

## Fundação e controlos transversais

| ID | Actividade | Estado |
|---|---|---|
| P001 | Criar repositório privado | Concluído |
| P002 | README.md | Concluído |
| P003 | LICENSE | Concluído — rascunho jurídico |
| P004 | NOTICE | Concluído |
| P005 | ROADMAP.md | Concluído |
| P006 | CHECKLIST.md | Concluído |
| P007 | AGENTS.md | Concluído |
| P008 | CHANGELOG.md | Concluído |
| P009 | Importar investigações A.1, A.2 e B | Concluído |
| P010 | Configurar Android SDK, Gradle Wrapper, Kotlin, NDK, CMake e JNI | Concluído |
| P011 | Compilar APK mínimo e documentar configuração Windows/Linux | Parcialmente concluído |
| P012 | Definir contratos modulares e persistência incremental | Pendente |
| P013 | Auditar dependências, modelos, fontes e licenças transitivas | Pendente |
| P014 | Proteger segredos e chaves; personalizar .gitignore | Pendente |
| P015 | Validar Android 8+, ARM32/ARM64 e páginas de 16 KB | Parcialmente concluído |
| P016 | Testar Galaxy A06 e dispositivo de 2 GB | Parcialmente concluído |
| P017 | Medir RAM, CPU, energia, temperatura e tempos | Pendente |
| P018 | Avaliar APK universal: preferência 10 MB, objectivo máximo 20 MB | Parcialmente concluído |
| P019 | Validar OCR impresso e manuscrito nos oito idiomas, offline desde instalação | Pendente |
| P020 | Validar preservação PDF e redacção irreversível | Pendente |
| P021 | Definir Firebase, regras, custos e retenção transparente | Pendente |
| P022 | Finalizar EULA bilingue, privacidade, termos e avisos de terceiros | Pendente |
| P023 | Criar repositório público e configurar protecções e CI | Adiado para etapa posterior |
| P024 | Criar chave de produção local e cópias protegidas | Pendente |
| P025 | Preparar release manual, verificar assinatura, package e SHA-256 | Pendente |
| P026 | Publicar somente mediante autorização expressa | Pendente |
| P027 | Registar testes de instalação, actualização e recuperação | Parcialmente concluído |
| P028 | Criar estrutura inicial de directórios do repositório | Concluído |
| P029 | Verificar integridade das investigações através de SHA-256 | Concluído |
| P030 | Identificar duplicações e preservar versões revistas das investigações | Concluído |
| P031 | Preservar arquivos ZIP originais fora do repositório | Concluído |
| P032 | Auditar, corrigir e validar referências internas das investigações | Concluído |
| P033 | Incorporar logótipo oficial no repositório | Concluído |
| P034 | Documentar identidade visual inicial | Parcialmente concluído |

### Evidências da fundação técnica

Resultados do titular em Windows, antes da substituição do ícone, para `com.intellectus.scwn` 0.0.1-alpha (1).

- **P010** — Oracle JDK 25.0.5.1 LTS, Gradle 9.3.1, AGP 9.1.1, Kotlin/JVM 17, SDK 36 (mínimo 26), Build Tools 36.0.0, NDK 30.0.16248370, CMake 4.1.2, Clang 21.0.0, Ninja 1.12.1 e JNI/C++17. O Kotlin 2.2.21 interno do Gradle não identifica o compilador efectivo da aplicação.
- **P011** — Compilação híbrida em 68 s (70 tarefas) e integral offline em 61 s (137 executadas e uma actualizada), incluindo os três APKs, teste unitário de soma e Lint. Faltam o guia de reprodução e a validação Linux.
- **P015** — Release inclui `libscan_native.so` em armeabi-v7a e arm64-v8a. Faltam execução ARM32, Android 8 e páginas de 16 KB.
- **P016 e P027** — Instalação inicial no Galaxy A06 SM-A065F, Android 16/API 36, páginas de 4096 bytes. Três testes instrumentados aprovados em 56 s verificaram o pacote, a versão nativa 0.0.1-alpha e a soma JNI de 20 e 22 igual a 42. Faltam dispositivo de 2 GB, actualização e recuperação.
- **P017** — MemTotal 3720704, MemFree 220912 e MemAvailable 697736 kB são uma leitura pontual do sistema. O desempenho da aplicação continua por medir.
- **P018** — Debug 5,917 MiB, Release sem assinatura e sem minificação 4,739 MiB e AndroidTest 0,590 MiB. Repetir após a troca do ícone e avaliar o APK final.
- **P013** — Resolução individual das 21 dependências previstas com transitivas, 21/21 online em 159 s e offline em 6 s. A cache não comprova integração conjunta nem auditoria de licenças.
- **P033 e P034** — O README apresenta `assets/branding/logo.png`. O ícone adapta o documento branco inclinado, os quatro pontos e a moldura ao fundo azul, com máscara monocromática para temas. Faltam regras visuais completas e validação de contraste em dispositivo.

Verificação posterior em Linux pelo Codex — referências XML e recursos verificados localmente. A distribuição Gradle 9.3.1 estava ausente da cache e a rede impediu o download pelo Wrapper antes da execução das tarefas.

### Fase 02 — Etapa A em validação visual

- O titular aprovou os seis conjuntos visuais em 13/12/2026. O âmbito desta etapa cobre a base visual de F01 e F20 e os acessos provisórios a F02, F03, F15, F17 e F20. A matriz funcional mantém os estados anteriores.
- Implementados recursos claros e escuros conforme o sistema, arranque nativo com o ícone oficial, quatro abas flutuantes e painel provisório Criar. Início é a entrada inicial. Voltar fecha o painel ou regressa ao Início a partir de outra aba.
- Verificação local em Linux sobre a base `0795216` — 30 XML analisados, referências locais resolvidas estaticamente, Gradle, JNI, ícones oficiais e ABIs preservados. Sem novas permissões. Esta verificação não substitui a compilação Android.
- Três testes instrumentados preparados em `NavigationShellTest`. A distribuição Gradle 9.3.1 não estava em cache e o Wrapper não conseguiu descarregá-la. Compilação, testes, Lint, capturas e medições dos APKs pendentes. Medir também a base após o ícone.
- [ ] No Galaxy A06, comparar arranque e barra com as referências, em modo avião, nos dois temas, com gestos e três botões. Testar rotação, recriação, texto ampliado, TalkBack, contraste, animações desactivadas e fecho de Criar em cada aba.
- [ ] Obter validação visual do titular antes de avançar. A personalização interactiva pertence à etapa F.

### Fase 02 — Etapa B em validação visual

O titular aceitou a etapa A com ressalvas visuais e autorizou o avanço. O PR #2 integrou a etapa A em `46023fa`. A validação técnica do dispositivo permanece por documentar.

- Referência 01 — Início com lista e grelha de exemplos, pesquisa por nome, filtros por tipo e período, intervalo de datas, ordenação e estado vazio. O menu de três pontos permite consultar detalhes, retirar um exemplo dos recentes ou visualizar o estado vazio. Repor exemplos recupera os sete registos fictícios.
- Apenas demonstração de F02. Sem leitura, alteração ou eliminação de ficheiros do dispositivo. Ver todos abre o destino provisório Ficheiros. As acções de criação e as notificações indicam indisponibilidade.
- Linux — cinco testes de pesquisa e filtros e o teste de soma passaram directamente na JVM com Kotlin 2.2.21, alvo 17 e JUnit 4.13.2. Verificação estática de 47 XML e referências locais. O Wrapper não conseguiu descarregar o Gradle 9.3.1. Sem compilação Android, Lint, medição dos APKs ou execução dos testes instrumentados nesta sessão.
- [ ] Galaxy A06 em modo avião — comparar os cinco estados com a referência 01, pesquisar «recibo», cancelar e aplicar filtros, testar intervalo inválido, grelha, rotação, Voltar, remoção e reposição. Rever contraste, fontes ampliadas, teclado, TalkBack e modo nocturno.
- [ ] Aguardar validação visual do titular antes da etapa C.

#### Revisão no Galaxy A06 — Etapa B

- O titular instalou o Debug de referência da etapa B no SM-A065F, Android 16, em 16 s. Passaram 8 dos 9 testes instrumentados. Em `recreateWithSheetAndDismissToPreviousTab`, o Espresso tentou verificar a janela da actividade sem foco após a recriação. A execução conjunta falhou. O excerto não confirma isoladamente o resultado do Lint.
- As capturas mostram sombras truncadas nos cantos e pouco espaço antes de Recentes. Foram ajustados o recorte, a elevação e os intervalos. A fonte do sistema foi mantida. O teste procura agora o diálogo antes e depois da recriação.
- Revisão local — seis testes JVM aprovados e 47 XML analisados. A distribuição Gradle continua indisponível no ambiente Linux.
- [ ] Repetir os nove testes no telefone e inspeccionar os cantos dos atalhos, lista, grelha e barra inferior com a fonte Samsung.

#### Segunda revisão no Galaxy A06 — Etapa B

- O titular reportou 7/9 testes instrumentados aprovados. O Espresso encontrou os detalhes de Recibo.pdf ao procurar a pesquisa e o painel Criar ao procurar as abas. O registo não determina a causa dos dois desvios. Os testes passaram a visar o controlo de pesquisa e a janela do painel explicitamente.
- F01-12 — gesto horizontal no conteúdo das quatro abas, sem ciclo, com Criar reservado ao botão. Pesquisa e filtros excluídos. As abas continuam acessíveis por toque. O fundo usa curvas azul-lilás e os ícones têm realce arredondado.
- Dez testes JVM aprovados, incluindo quatro de gestos. Análise local de 48 XML. O Wrapper continua sem acesso à distribuição Gradle.
- [ ] No telefone, executar os dez testes instrumentados, confirmar a pesquisa, Voltar após recriação, os limites do gesto, a deslocação vertical, o fundo nos dois temas e o realce sem rectângulos.

#### Transição interactiva — revisão de F01-12

- O titular instalou o Debug anterior em 36 s no SM-A065F. Passaram 7/10 testes. Duas verificações do Início não encontraram uma actividade retomada. No teste de deslize, o Início permaneceu seleccionado. A causa exacta continua por confirmar. O aviso CXX5304 persiste.
- O arrasto agora revela a aba adjacente em tempo real. O gesto normal requer 28% da largura, com mínimo de 56 dp. Um movimento rápido a partir de 800 dp/s pode completar ou cancelar a troca. Nos extremos, a deslocação fica abaixo de 6% e regressa sem mudar de aba. Estes parâmetros são escolhas de implementação sujeitas à avaliação no telefone.
- Linux — 13 testes JVM aprovados e 49 XML analisados. Sem compilação Android, Lint ou testes instrumentados por indisponibilidade da distribuição Gradle.
- [x] Executar os 11 testes instrumentados no Galaxy A06.
- [ ] Confirmar meio deslize, inversão, cancelamento, limites, deslocação vertical independente, retorno à pesquisa e ausência de activação acidental de cartões. Repetir com animações desactivadas.

### Etapa B — evidência do titular em 6f10dfd

No Galaxy A06 SM-A065F com Android 16, o APK Debug foi instalado offline em 27 s. A execução conjunta de testes unitários, Lint e testes instrumentados terminou com sucesso em 43 s, com 11/11 testes instrumentados aprovados. O Lint produziu relatório HTML. Não se presume ausência de avisos. O titular autorizou a etapa C.

### Fase 02 — Etapa C em validação visual

- Referência 02 e F15 — explorador demonstrativo com pastas, caminho navegável, pesquisa por nome, categorias, ordenação, favoritos, lista, grelha, detalhes, propriedades, selecção e acções em lote. A partilha indica indisponibilidade. Sem acesso ao armazenamento do telefone.
- As operações afectam exclusivamente exemplos em memória e estado guardado da actividade, até 128 registos. Os dados de capacidade são ilustrativos. Os exemplos do Início são independentes. Não há sincronização nem persistência de ficheiros.
- Linux — 20 testes JVM aprovados, incluindo sete da árvore de exemplos. Análise estática de 59 XML. Distribuição Gradle 9.3.1 ausente da cache e rede indisponível. Compilação Android, Lint, tamanhos, comparação visual e 14 testes instrumentados desta etapa pendentes.
- [ ] Testar Documentos → Recibos → Arquivo, regressar pelo caminho, comparar modos e testar selecção prolongada, rotação, cancelamento, cópia, movimentação e eliminação de exemplos. Confirmar Voltar e os gestos em ambas as direcções.
- [ ] Repetir com modo avião, texto ampliado, tema nocturno, TalkBack e ecrã horizontal. Solicitar validação visual antes de avançar para Criar.

#### Etapa C — revisão da altura dos cartões

- Em `568317a`, o titular instalou o Debug no Galaxy A06 em 33 s. Passaram 13/14 testes instrumentados. Em `gridAndListKeepTheFolder`, o título Contratos foi medido com 292 × 0 px na grelha. O aviso CXX5304 voltou a surgir.
- A linha mede primeiro os cartões pelo conteúdo e só depois iguala as alturas. O teste original mantém a verificação de visibilidade e abrange também a segunda coluna, a última linha e o regresso à lista. Novo teste de medição de cartões com textos de alturas distintas.
- Revisão Linux — 20 testes JVM aprovados e 59 XML analisados. Gradle sem distribuição local e sem acesso à rede para a obter.
- [x] Repetir os 15 testes instrumentados no Galaxy A06.
- [ ] Confirmar títulos, metadados e alinhamento na grelha de Ficheiros e nos Recentes do Início.

### Etapa C — evidência do titular em 9ac14b2

O titular confirmou a instalação Debug em 43 s e a aprovação de 15/15 testes instrumentados no SM-A065F com Android 16. A execução conjunta de testes unitários, Lint e testes instrumentados terminou com sucesso em 57 s. O relatório HTML do Lint foi gerado. Não se presume ausência de avisos. Integração no PR #4 com o commit de merge `dce171a`.

### Fase 02 — Etapa D integrada pelo PR #5

- Revisão do titular — o painel Criar cresce a partir da base e apresenta cinco cartões sobre fundo translúcido. Scanear abre directamente um visor ilustrativo. Simular captura conduz à exportação com formato e tamanho (apenas PDF). Sem acesso à câmara ou armazenamento.
- Juntar documentos usa uma cópia dos metadados dos PDFs fictícios do explorador. Recentes apresenta até quatro exemplos. Documentos acompanha a árvore dessa pasta e Outros reúne os restantes. A selecção exige pelo menos dois itens distintos. A grelha de duas colunas apresenta miniaturas ilustrativas. Premir e arrastar um cartão desloca os restantes. As setas usam o identificador do documento. O progresso e o resultado são simulados. Nenhum ficheiro é gravado ou partilhado.
- Galaxy A06 (Android 16), antes da revisão — instalação concluída, 18 de 19 testes passaram. Subir Recibo.pdf permaneceu activo após recriação. Na revisão, verificar o estado das setas antes e depois da recriação.
- Galaxy A06 (3e8709e) — 19 de 20 passaram. A linha 91 falhou antes da recriação. Substituída a rotação dos botões por vectores verticais. Validar Subir e Descer no dispositivo.
- Linux — 29 testes JVM aprovados e 70 XML verificados estaticamente. Gradle 9.3.1 indisponível sem rede. Compilação Android, Lint e testes no dispositivo pendentes.
- [x] Galaxy A06 com Android 16 (50df528) — instalação e 20 testes instrumentados aprovados. Lint indicou um erro de orientação e 19 avisos. Orientação do cabeçalho declarada. Repetir Lint.
- [ ] Em modo avião, testar as cinco entradas a partir de cada aba e do Início, Voltar, rotação, teclado, texto ampliado, TalkBack, temas, orientação e animações desligadas.
- [ ] Testar selecção entre categorias, arrasto, setas, cancelamento e conclusão. Confirmar que a lista de ficheiros se mantém intacta e comparar as capturas com a referência 03.
- [x] O titular confirmou a passagem dos testes e do Lint após a correcção do cabeçalho. PR #5 integrado em 4e0dd3e. O número final de avisos não foi comunicado.

### Fase 02 — Etapas E, F e G reunidas por indicação do titular

- Referência 04 — quatro filtros, grupos recolhíveis, fila, falhas, rascunhos, detalhes e acções em memória. A conclusão é manual para permitir testar cada estado. Os filtros passam para duas linhas em ecrãs estreitos.
- Referências 05 e 06 — oito categorias pesquisáveis, oito idiomas ilustrativos, tamanhos e formatos aprovados, tema claro, escuro ou do sistema e doze cores na pré-visualização. Sem persistência, traduções completas, acesso ao armazenamento, OCR, bloqueio ou notificações reais. Densidade e estilos de ícones aguardam decisão.
- Linux — 36 testes JVM passaram no compilador autónomo. 83 XML verificados estaticamente. Distribuição Gradle 9.3.1 ausente e download bloqueado pela rede. Sem APK, medição de tamanho ou captura nova.
- [ ] Compilar Debug, Release e testes. Repetir Lint e executar os 25 testes instrumentados no Galaxy A06.
- [ ] Em modo avião, comparar as seis referências com capturas reais. Rever alvos de toque, rotação, texto ampliado, TalkBack, contraste, temas, navegação por gestos e três botões, incluindo limites do deslize e regresso do menu Criar.
- [ ] Esvaziar Activas, cancelar e repetir tarefas, experimentar diálogos e pesquisa, sair da escolha de cor sem aplicar e confirmar recuperação das abas após rotação. Validar pré-visualização nos dois temas.
- [x] O titular comunicou que todos os testes passaram e autorizou encerrar E/F/G. PR #6 integrado na main em 03abe9b, preservando os dois ramos. A revisão visual seguinte é independente.

### Fase 02-B — revisão do Início após a integração de E/F/G

- F02-01 a F02-09 — reutilização da fundação Android, cartões de recentes, logo oficial, fundo, navegação, pesquisa e filtros. A grelha adapta-se à largura e à fonte. A pesquisa conserva filtros e apresentação. Ordenação por data, nome e tamanho numérico nos dois sentidos. Intervalo inclusivo com validação.
- Os exemplos de Início e Ficheiros partilham a árvore temporária. Remover dos recentes preserva o resultado pesquisável, eliminar retira o exemplo após confirmação. Toque prolongado ou três pontos abre o menu. Pré-visualização ilustrativa, notificações locais fictícias e diálogos de demonstração. Nenhuma partilha real, permissão, persistência ou processamento.
- [x] Linux — 41 testes JVM passaram com compilador Kotlin autónomo e JUnit. Verificação estática de 84 XML, matriz D/I/T/V e configuração nativa preservadas. Não equivale a uma compilação Android.
- [ ] Gradle, Lint, instalação e 30 testes instrumentados. Wrapper sem bit executável em Linux. Com sh, distribuição Gradle 9.3.1 fora da cache e ligação à rede indisponível. Sem ADB, APKs ou medições desta revisão.
- [ ] Galaxy A06 em modo avião — comparar lista, grelha, pesquisa com e sem resultados, filtros, calendário, estado vazio, menu, renomeação e tema escuro com 01, 02 e 06. Conferir pesquisa de “recibo”, 2 resultados, Hoje sem resultados, intervalo invertido, cancelamento e reposição. Rodar com pesquisa e pré-visualização abertas. Verificar fonte ampliada, teclado, gestos, três botões e TalkBack.
- [ ] Obter validação visual explícita do titular. Funcionalidades reais e respectivos estados de implementação, teste e validação continuam pendentes.

### Fase 03-B — 16 de Dezembro de 2026
- [x] Diagnóstico v2 do titular antes das novas correcções. 71/71 JVM aprovados. No SM-A065F, 39 dos 47 instrumentados passaram, sete falharam e a captura com cameraFixture foi ignorada. O Logcat confirmou Preview 720x0.
- [ ] Revalidar no A06 o visor, a reabertura, o botão Criar e os diálogos após a correcção. Inventário de 48 instrumentados. Ver guia da 03-B.
- [ ] Relatório Android de 16/12 às 18h03. 47 casos, 36 aprovados, 10 falhas e CameraDeviceTest ignorado. Falharam CameraPreviewTest (1), HomeScreenTest (2), NavigationShellTest (4) e RefinementTest (3). Aguardar detalhes por classe, Logcat e nova execução após os ajustes de teste.
- [x] Instalação debug comunicada no SM-A065F com Android 16. Corrigida a passagem da direcção ao CameraX após um erro WrongConstant e 65 avisos no Lint. Pendente nova execução do Lint e confirmação dos testes instrumentados.

- [x] Correcções do PR #12 após o relato de 66 aprovações e 3 falhas JVM em 69 testes no Windows. Substituição de metadados, enquadramento do visor, arranque e fundo de alertas revistos.
- [ ] Confirmar os três casos e a restante suite, Lint, compilação, transmissão e captura reais no A06, transição e contraste. O inventário de 71 testes JVM e 47 instrumentados não é uma execução. Evidência e limitações no guia da fase.

- [x] Integração autorizada da 03-A e implementação de [recorte e lote](docs/testing/PHASE-03B.md).
- [x] Detector C++ em 15 cenários sintéticos e validação estática de recursos.
- [ ] Compilação Android, Lint, execução de 69 testes JVM e 46 instrumentados, avaliação no Galaxy A06 e aprovação.

### Fase 03-A — 16 de Dezembro de 2026

- [x] Implementação de captura manual, revisão, sessão privada e correcções de UX da 02-J. [Pormenores e avaliação](docs/testing/PHASE-03A.md).
- [x] Conferência estática de recursos e integridade da matriz.
- [ ] Compilação, Lint, 62 testes JVM e 44 instrumentados inventariados, avaliação de desempenho e aprovação do titular. Sem promoção automática de D/I/T/V.

### Fase 02-J — 16 de Dezembro de 2026

- [x] Interface demonstrativa, pesquisa local, cartões comuns e painel ancorado. [Âmbito, evidências e avaliação](docs/testing/PHASE-02J.md).
- [x] Verificação estática de XML, referências e preservação da matriz.
- [ ] Compilar, executar Lint, 56 testes JVM e 42 instrumentados inventariados. Wrapper sem distribuição em cache e Galaxy A06 inacessível.
- [x] Integração autorizada no PR #10 com pendências de interface transferidas para 03-A. Estados D/I/T/V funcionais preservados.

### Fase 02-I — 15 de Dezembro de 2026

- [x] Refinamento demonstrativo do arranque, abas, Criar, Início, Ficheiros e Definições. Actividade temporariamente retirada, com componente e testes preservados.
- [x] Conferência estática de recursos e preservação da matriz. [Registo e guia de experiência](docs/testing/PHASE-02I.md).
- [ ] Compilação, Lint e execução dos 49 testes JVM e 39 instrumentados identificados no código. Gradle 9.3.1 indisponível neste ambiente.
- [x] Aprovação explícita do titular e integração pelo PR #9 em 16 de Dezembro de 2026. Sem alteração de estados D/I/T/V dos requisitos funcionais.

### Fase 02-H — revisão integrada de 14 de Dezembro de 2026

- **D** — Retoma do processo incremental. Base `main` em `be6b5555b1fb64d42e6bb2611aded4699f0b0c7a`, merge do PR #7. Trabalho em `feat/phase-02h`. A referência remota experimental `feat/mvp` permanece em `8d803e969d3db790b685460ec895a08641947ee5`. Nesta cópia nova não havia branch local MVP. Sem consulta do conteúdo experimental ou integração.
- **I** — Ajustes exclusivamente demonstrativos em F01, F02, F03, F15 e F17. Gestos locais, regresso por níveis de filtro, estado vazio, descrição do cancelamento, partilha ilustrativa e contraste. Sem permissões, motores ou persistência novos.
- **T** — Conferidos os seis SHA-256 das referências, 84 XML e referências locais, contraste em oito combinações de cores, matriz original e diferenças Git. Inventário inicial de 41 testes JVM e 30 instrumentados. Agora 45 e 33, respectivamente, com verificação adicional de partilha no teste de junção. Nenhum teste JVM ou Android executado no ambiente Linux do agente nesta revisão.
- **V** — Validação manual pendente no Galaxy A06. A aprovação das imagens e os resultados anteriores não encerram a Fase 02.

#### Encerramento autorizado da 02-H

O titular confirmou que todos os testes automatizados executados no seu ambiente após a correcção passaram e autorizou o encerramento e a integração pelo [PR #8](https://github.com/elrayn96/SCAN-New/pull/8). A contagem, duração, resultados por tarefa e hash da repetição não foram fornecidos. O inventário de testes preparados e o primeiro ensaio abaixo são históricos. As limitações Linux referem-se ao agente.

**T** — Aprovados pelo titular os testes automatizados que executou. **V** — Encerramento da etapa autorizado. Os [casos manuais MAN-02H-001 a 007](docs/testing/PHASE-02H.md) continuam PENDENTES, sem confirmação individual. Não se atribui validação funcional à demonstração. A Fase 03 exige especificação e autorização próprias.

#### Primeiro ensaio físico da 02-H

O titular reportou 32 de 33 testes instrumentados aprovados no SM-A065F com Android 16. Em IntegratedUiTest.overflowingStripConsumesDragBeforePager, a aba deslocou-se 432,00003 px em vez de zero. A faixa sintética passou a ter largura mínima explícita e a verificar o deslocamento possível nos dois sentidos antes do gesto. A aplicação permanece inalterada. Repetir o teste isolado e a bateria completa e experimentar filtros e caminhos longos no aparelho. V pendente.

APKs locais reportados antes da correcção do teste, em MiB — Debug 6,219, Release sem assinatura 4,991 e AndroidTest 0,609. O aviso CXX5304 é independente da asserção. O registo não confirma o hash nem os resultados de Lint e JVM. As limitações Linux abaixo referem-se ao ambiente do agente.

#### Auditoria estática e ensaios pendentes

| Área | Constatação no código e verificação no aparelho |
|---|---|
| Arranque e navegação | Logótipo, gradiente, barra flutuante e Criar preservados. Ensaiar arrasto, cancelamento, extremos sem ciclo, Voltar, deslocação e recriação. Uma faixa com conteúdo excedente deve deslocar-se sem mudar de aba. |
| Início | Início e Ficheiros usam a mesma árvore DemoFiles. Testar grelha, pesquisa combinada, limites das datas, ordenação numérica, remoção e reposição individual, renomeação, eliminação, pré-visualização e notificações. |
| Ficheiros | Regressar por selecção, pesquisa, tipo e contexto. Conferir pasta vazia, hierarquia, títulos na grelha, detalhes, menus e cancelamento de cópia, movimento e eliminação. |
| Criar | Confirmar expansão e transparência, cinco entradas, visor simulado, setas e arrasto, formato e cinco tamanhos na exportação, progresso e conclusão. A partilha deve explicar a simulação. |
| Actividade | Ensaiar fila, filtros, rascunhos, histórico, grupos vazios, detalhes, pausa, retoma, cancelamento e repetição. |
| Definições | Verificar pesquisa, categorias, selectores, cancelamento e informação da aplicação. Segurança, notificações e armazenamento são ilustrativos. A escolha de idioma não traduz os ecrãs. |
| Aparência | A amostra de tema e cor permanece localizada, conforme o aviso existente. Confirmar claro, escuro, sistema, aplicar, cancelar e recriar. As abas seguem os recursos do sistema. Não se activou um tema global novo. |

As referências mostram também opções de densidade e estilo de ícones que continuam propostas. Mantêm-se as decisões sobre «Scanear», grelha de ordenação e tamanho na exportação. O resultado da junção coloca a partilha ao lado da localização. O vermelho para texto deixou de depender da cor do símbolo PDF. Contraste calculado entre 4,94 e 6,01 no tema claro e entre 6,81 e 8,70 no escuro sobre as cores base, superfície, luz e brilho. Falta comparar capturas reais com as seis referências, incluindo sombras, nomes longos, fonte ampliada, TalkBack, teclado, rotação, modo de avião, animações desligadas, gestos e três botões.

#### Compilação e medição

Linux com OpenJDK 21. O Wrapper sem bit executável foi chamado por `sh gradlew` sem alterar ficheiros. Gradle 9.3.1 ausente da cache. A descarga terminou com `Network is unreachable` antes de configurar o projecto. Tempos das tentativas pelo interpretador de 2,186 s na base e 1,484 s na revisão. Sem diagnóstico de avisos do compilador ou Lint.

| Tarefa | Base | Revisão |
|---|---|---|
| clean | Não solicitada | Não iniciada |
| assembleDebug | Não iniciada | Não iniciada |
| assembleRelease | Não iniciada | Não iniciada |
| assembleDebugAndroidTest | Não iniciada | Não iniciada |
| testDebugUnitTest | Não iniciada | Não iniciada |
| lintDebug | Não iniciada | Não iniciada |
| connectedDebugAndroidTest | Sem dispositivo | Sem dispositivo |

Sem SDK, adb, dispositivo, compilador Kotlin autónomo ou APK disponível para medição. Debug, Release e AndroidTest sem tamanho antes ou depois. Os 5,917, 4,739 e 0,590 MiB da fundação e os cerca de 8 MB indicados pelo titular são históricos. Manter os objectivos de 10 MB preferenciais e 20 MB máximos. A condição de integração foi posteriormente satisfeita pela autorização de encerramento acima.

## Revisão 03-B do visor e recorte

Em 17 de Dezembro foram revistas nove capturas. Ver auditoria em [03-B](docs/testing/PHASE-03B.md). Inventário actualizado para 77 JVM e 52 instrumentados. Execução Android e aprovação pendentes.

Ver [evidências e avaliação](docs/testing/PHASE-03B.md). Arestas solidárias, lupa, rotação, lote, saída e iconografia revistos. 15 verificações nativas aprovadas. Inventário de 75 testes JVM e 50 instrumentados, execução Gradle pendente. Câmara física e avaliação pessoal pendentes. Mantidos os estados D/I/T/V.

Correcção 03-B em avaliação. [Evidência e VM-01 a VM-11](docs/testing/03B-CORRECCAO.md). Bancada nativa executada. Android e validação do titular pendentes.

- [ ] [Revisão de 21 de Dezembro](docs/testing/03B-REVISAO-21.md) — bancada C++ executada. Compilação, regressões Android e avaliação visual pendentes.

## Requisitos funcionais — matriz A.2

Todos os estados D/I/T/V começam sem registo de validação neste checklist. Consultar as fichas originais para evidências e propostas.

### F01 — Inicialização e navegação (21)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F01-01 | Primeira abertura. | — | — | — | — |
| F01-02 | Splash screen. | — | — | — | — |
| F01-03 | Inicialização offline. | — | — | — | — |
| F01-04 | Pedido contextual de permissões. | — | — | — | — |
| F01-05 | Tutorial inicial interactivo. | — | — | — | — |
| F01-06 | Tutorial ignorado ou interrompido. | — | — | — | — |
| F01-07 | Repetição de tutoriais. | — | — | — | — |
| F01-08 | Navegação inferior flutuante. | — | — | — | — |
| F01-09 | Preservação do estado de cada aba. | — | — | — | — |
| F01-10 | Botão central expansível. | — | — | — | — |
| F01-11 | Configuração do ecrã inicial. | — | — | — | — |
| F01-12 | Navegação por gestos. | — | — | — | — |
| F01-13 | Botão Voltar do Android. | — | — | — | — |
| F01-14 | Alteração da orientação. | — | — | — | — |
| F01-15 | Recuperação após encerramento inesperado. | — | — | — | — |
| F01-16 | Início. | — | — | — | — |
| F01-17 | Ficheiros. | — | — | — | — |
| F01-18 | Criar (+). | — | — | — | — |
| F01-19 | Actividade. | — | — | — | — |
| F01-20 | Definições. | — | — | — | — |
| F01-21 | Investigar como melhorar esta estrutura sem aumentar desnecessariamente a complexidade. | — | — | — | — |

### F02 — Início e documentos recentes (13)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F02-01 | Apresentação de documentos recentes. | — | — | — | — |
| F02-02 | Lista e grelha. | — | — | — | — |
| F02-03 | Miniaturas. | — | — | — | — |
| F02-04 | Pesquisa. | — | — | — | — |
| F02-05 | Filtros. | — | — | — | — |
| F02-06 | Ordenação. | — | — | — | — |
| F02-07 | Favoritos. | — | — | — | — |
| F02-08 | Menus de três pontos. | — | — | — | — |
| F02-09 | Pressão prolongada. | — | — | — | — |
| F02-10 | Selecção múltipla. | — | — | — | — |
| F02-11 | Remoção do histórico sem eliminar o documento. | — | — | — | — |
| F02-12 | Estados sem documentos. | — | — | — | — |
| F02-13 | Acesso rápido a rascunhos e operações pendentes. | — | — | — | — |

### F03 — Menu de criação (12)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F03-01 | Digitalizar. | — | — | — | — |
| F03-02 | Importar imagens. | — | — | — | — |
| F03-03 | Importar PDFs. | — | — | — | — |
| F03-04 | Criar documento vazio. | — | — | — | — |
| F03-05 | Juntar documentos. | — | — | — | — |
| F03-06 | Bottom sheets. | — | — | — | — |
| F03-07 | Menus flutuantes. | — | — | — | — |
| F03-08 | Botões expansíveis. | — | — | — | — |
| F03-09 | Menus radiais. | — | — | — | — |
| F03-10 | Grelhas de acções. | — | — | — | — |
| F03-11 | Menus de ecrã inteiro. | — | — | — | — |
| F03-12 | Determinar o padrão mais adequado para utilização com uma mão. | — | — | — | — |

### F04 — Câmara e digitalização (36)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F04-01 | Captura manual. | — | — | — | — |
| F04-02 | Captura automática. | — | — | — | — |
| F04-03 | Contagem decrescente configurável. | — | — | — | — |
| F04-04 | Detecção automática de margens. | — | — | — | — |
| F04-05 | Detecção do tipo de documento. | — | — | — | — |
| F04-06 | Alteração manual do tipo. | — | — | — | — |
| F04-07 | Flash desligado, ligado, automático e iluminação contínua. | — | — | — | — |
| F04-08 | Zoom por pinça. | — | — | — | — |
| F04-09 | Foco por toque. | — | — | — | — |
| F04-10 | Ajuste de exposição. | — | — | — | — |
| F04-11 | Captura pelos botões de volume. | — | — | — | — |
| F04-12 | Vibração. | — | — | — | — |
| F04-13 | Som de captura. | — | — | — | — |
| F04-14 | Detecção de imagens desfocadas. | — | — | — | — |
| F04-15 | Avisos de pouca iluminação. | — | — | — | — |
| F04-16 | Instruções contextuais. | — | — | — | — |
| F04-17 | Detecção de capturas duplicadas. | — | — | — | — |
| F04-18 | Detecção de orientação. | — | — | — | — |
| F04-19 | Captura de documentos sobre superfícies da mesma cor. | — | — | — | — |
| F04-20 | Importação de imagens directamente durante a digitalização. | — | — | — | — |
| F04-21 | Pré-visualização das páginas capturadas. | — | — | — | — |
| F04-22 | Repetição de uma captura. | — | — | — | — |
| F04-23 | Eliminação de uma captura. | — | — | — | — |
| F04-24 | Encerramento da câmara. | — | — | — | — |
| F04-25 | Recuperação de uma sessão interrompida. | — | — | — | — |
| F04-26 | Documento geral. | — | — | — | — |
| F04-27 | Bilhete de identidade. | — | — | — | — |
| F04-28 | Carta de condução. | — | — | — | — |
| F04-29 | Passaporte. | — | — | — | — |
| F04-30 | Recibo. | — | — | — | — |
| F04-31 | Quadro branco. | — | — | — | — |
| F04-32 | Fotografia. | — | — | — | — |
| F04-33 | Cartão de visita. | — | — | — | — |
| F04-34 | Livro. | — | — | — | — |
| F04-35 | Investigar a localização ideal dos selectores de modo, controlos de flash, botão de captura, contador de páginas e opções secundárias. | — | — | — | — |
| F04-36 | A câmara frontal não faz parte dos requisitos iniciais. | — | — | — | — |

### F05 — Digitalização contínua (10)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F05-01 | A SCAN - New deverá apresentar a confirmação do recorte nas duas primeiras capturas. | — | — | — | — |
| F05-02 | Após a segunda captura, deverá oferecer a possibilidade de continuar com confirmação individual ou activar digitalização contínua. | — | — | — | — |
| F05-03 | Como apresentar esta escolha. | — | — | — | — |
| F05-04 | Como indicar que a digitalização contínua está activa. | — | — | — | — |
| F05-05 | Como regressar ao modo individual. | — | — | — | — |
| F05-06 | Como terminar a sessão. | — | — | — | — |
| F05-07 | Como adicionar páginas posteriormente. | — | — | — | — |
| F05-08 | Como impedir capturas repetidas. | — | — | — | — |
| F05-09 | Como tratar erros de detecção durante uma sessão contínua. | — | — | — | — |
| F05-10 | Não impor um limite arbitrário de páginas. | — | — | — | — |

### F06 — Documentos de identificação e livros (12)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F06-01 | Guias de enquadramento. | — | — | — | — |
| F06-02 | Captura da frente e verso. | — | — | — | — |
| F06-03 | Possibilidade de digitalizar apenas um lado. | — | — | — | — |
| F06-04 | Organização de ambos os lados numa única folha A4. | — | — | — | — |
| F06-05 | Preservação das dimensões físicas reais. | — | — | — | — |
| F06-06 | Pré-visualização da composição. | — | — | — | — |
| F06-07 | Captura de livros abertos. | — | — | — | — |
| F06-08 | Separação de duas páginas. | — | — | — | — |
| F06-09 | Correcção de curvatura. | — | — | — | — |
| F06-10 | Correcção de perspectiva. | — | — | — | — |
| F06-11 | Alteração da ordem das páginas. | — | — | — | — |
| F06-12 | A remoção automática de dedos deverá ser investigada como funcionalidade futura, não como requisito obrigatório da primeira versão. | — | — | — | — |

### F07 — Editor de recorte (18)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F07-01 | Quatro pontos de controlo nos cantos. | — | — | — | — |
| F07-02 | Ajuste independente das margens. | — | — | — | — |
| F07-03 | Movimentação de uma margem completa. | — | — | — | — |
| F07-04 | Ampliação localizada durante o ajuste. | — | — | — | — |
| F07-05 | Zoom e deslocamento da imagem. | — | — | — | — |
| F07-06 | Detecção automática novamente. | — | — | — | — |
| F07-07 | Reposição da imagem completa. | — | — | — | — |
| F07-08 | Correcção de perspectiva. | — | — | — | — |
| F07-09 | Rotação de 90, 180 e 270 graus. | — | — | — | — |
| F07-10 | Rotação livre. | — | — | — | — |
| F07-11 | Slider de ajuste angular. | — | — | — | — |
| F07-12 | Pré-visualização em tempo real. | — | — | — | — |
| F07-13 | Espelhamento horizontal e vertical. | — | — | — | — |
| F07-14 | Confirmação. | — | — | — | — |
| F07-15 | Cancelamento. | — | — | — | — |
| F07-16 | Repetição da captura. | — | — | — | — |
| F07-17 | Desfazer e refazer. | — | — | — | — |
| F07-18 | Determinar como evitar conflitos entre os gestos de recorte, zoom e movimentação da imagem. | — | — | — | — |

### F08 — Filtros e ajustes (23)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F08-01 | Original. | — | — | — | — |
| F08-02 | Melhoria automática. | — | — | — | — |
| F08-03 | Escala de cinzentos. | — | — | — | — |
| F08-04 | Preto e branco. | — | — | — | — |
| F08-05 | Cor melhorada. | — | — | — | — |
| F08-06 | Remoção de sombras. | — | — | — | — |
| F08-07 | Quadro branco. | — | — | — | — |
| F08-08 | Fotografia. | — | — | — | — |
| F08-09 | Brilho. | — | — | — | — |
| F08-10 | Contraste. | — | — | — | — |
| F08-11 | Saturação. | — | — | — | — |
| F08-12 | Nitidez. | — | — | — | — |
| F08-13 | Intensidade do filtro. | — | — | — | — |
| F08-14 | Miniaturas de pré-visualização. | — | — | — | — |
| F08-15 | Animação durante aplicação. | — | — | — | — |
| F08-16 | Pressionar a imagem para visualizar o original. | — | — | — | — |
| F08-17 | Aplicar à página actual. | — | — | — | — |
| F08-18 | Aplicar a páginas seleccionadas. | — | — | — | — |
| F08-19 | Aplicar a todas as páginas. | — | — | — | — |
| F08-20 | Repor ajustes. | — | — | — | — |
| F08-21 | Desfazer e refazer. | — | — | — | — |
| F08-22 | Definir filtros predefinidos por tipo de documento. | — | — | — | — |
| F08-23 | Quando o utilizador utilizar um filtro diferente do predefinido, investigar como apresentar, após a conclusão do documento, a opção de o tornar predefinido para aquele tipo de documento. | — | — | — | — |

### F09 — Importação (15)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F09-01 | Importação de uma ou várias imagens. | — | — | — | — |
| F09-02 | JPEG, PNG, WebP e HEIC, quando suportado. | — | — | — | — |
| F09-03 | Importação de vários PDFs. | — | — | — | — |
| F09-04 | Importação de PDFs protegidos. | — | — | — | — |
| F09-05 | Pedido de palavra-passe. | — | — | — | — |
| F09-06 | Tratamento de restrições e mecanismos de recuperação autorizados. | — | — | — | — |
| F09-07 | Importação através do menu Partilhar do Android. | — | — | — | — |
| F09-08 | Abertura de PDFs provenientes de outras aplicações. | — | — | — | — |
| F09-09 | Combinação de imagens, PDFs e capturas da câmara. | — | — | — | — |
| F09-10 | Detecção automática de margens em imagens importadas. | — | — | — | — |
| F09-11 | Gestão de erros de importação. | — | — | — | — |
| F09-12 | Importação de ficheiros grandes. | — | — | — | — |
| F09-13 | Importação parcialmente concluída. | — | — | — | — |
| F09-14 | Preservar texto nativo, formulários, hiperligações, marcadores e gráficos vectoriais sempre que a operação tecnicamente o permitir. | — | — | — | — |
| F09-15 | Investigar como informar o utilizador quando determinada edição exigir rasterização ou afectar elementos existentes. | — | — | — | — |

### F10 — Editor de documentos (21)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F10-01 | Visualização de páginas. | — | — | — | — |
| F10-02 | Miniaturas. | — | — | — | — |
| F10-03 | Navegação horizontal. | — | — | — | — |
| F10-04 | Visualização contínua. | — | — | — | — |
| F10-05 | Selecção múltipla. | — | — | — | — |
| F10-06 | Reordenação por arrastamento. | — | — | — | — |
| F10-07 | Eliminação de páginas. | — | — | — | — |
| F10-08 | Duplicação. | — | — | — | — |
| F10-09 | Substituição. | — | — | — | — |
| F10-10 | Inserção. | — | — | — | — |
| F10-11 | Adição de páginas em branco. | — | — | — | — |
| F10-12 | Inversão da ordem. | — | — | — | — |
| F10-13 | Divisão de documentos. | — | — | — | — |
| F10-14 | Extracção de páginas seleccionadas. | — | — | — | — |
| F10-15 | Junção de documentos. | — | — | — | — |
| F10-16 | Mistura de páginas de diferentes dimensões. | — | — | — | — |
| F10-17 | Desfazer e refazer através de um histórico unificado. | — | — | — | — |
| F10-18 | Guardar como novo documento. | — | — | — | — |
| F10-19 | Substituir documento existente. | — | — | — | — |
| F10-20 | Recuperação de alterações não guardadas. | — | — | — | — |
| F10-21 | Movimentação por posição. | — | — | — | — |

### F11 — OCR (26)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F11-01 | OCR automático em dispositivos com pelo menos 4 GB de RAM. | — | — | — | — |
| F11-02 | OCR manual em dispositivos com menos memória. | — | — | — | — |
| F11-03 | Reconhecimento de texto impresso. | — | — | — | — |
| F11-04 | Reconhecimento de texto manuscrito. | — | — | — | — |
| F11-05 | Detecção automática do idioma. | — | — | — | — |
| F11-06 | Selecção manual do idioma. | — | — | — | — |
| F11-07 | Visualização do texto reconhecido. | — | — | — | — |
| F11-08 | Correcção manual. | — | — | — | — |
| F11-09 | Cópia parcial ou integral. | — | — | — | — |
| F11-10 | Exportação para TXT. | — | — | — | — |
| F11-11 | Pesquisa pelo conteúdo. | — | — | — | — |
| F11-12 | Criação de camada de texto seleccionável no PDF. | — | — | — | — |
| F11-13 | Indicadores de progresso. | — | — | — | — |
| F11-14 | Pausa e cancelamento. | — | — | — | — |
| F11-15 | Tratamento de resultados de baixa confiança. | — | — | — | — |
| F11-16 | Português de Moçambique. | — | — | — | — |
| F11-17 | Português de Portugal. | — | — | — | — |
| F11-18 | Inglês. | — | — | — | — |
| F11-19 | Francês. | — | — | — | — |
| F11-20 | Changana. | — | — | — | — |
| F11-21 | Alemão. | — | — | — | — |
| F11-22 | Mandarim. | — | — | — | — |
| F11-23 | Espanhol. | — | — | — | — |
| F11-24 | Não confundir disponibilidade de traduções da interface com suporte efectivo de OCR. | — | — | — | — |
| F11-25 | Investigar separadamente a viabilidade de reconhecimento manuscrito offline para cada idioma. | — | — | — | — |
| F11-26 | OCR offline desde a primeira instalação. | — | — | — | — |

### F12 — Anotações e assinaturas (24)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F12-01 | Inserção de texto. | — | — | — | — |
| F12-02 | Desenho livre. | — | — | — | — |
| F12-03 | Realce. | — | — | — | — |
| F12-04 | Linhas. | — | — | — | — |
| F12-05 | Setas. | — | — | — | — |
| F12-06 | Rectângulos. | — | — | — | — |
| F12-07 | Círculos. | — | — | — | — |
| F12-08 | Alteração de cor. | — | — | — | — |
| F12-09 | Espessura. | — | — | — | — |
| F12-10 | Opacidade. | — | — | — | — |
| F12-11 | Tamanho. | — | — | — | — |
| F12-12 | Movimentação. | — | — | — | — |
| F12-13 | Redimensionamento. | — | — | — | — |
| F12-14 | Rotação. | — | — | — | — |
| F12-15 | Eliminação. | — | — | — | — |
| F12-16 | Criação de assinatura manuscrita. | — | — | — | — |
| F12-17 | Importação de assinatura a partir de imagem. | — | — | — | — |
| F12-18 | Remoção do fundo da assinatura. | — | — | — | — |
| F12-19 | Conservação de assinaturas reutilizáveis. | — | — | — | — |
| F12-20 | Importação de certificados P12/PFX. | — | — | — | — |
| F12-21 | Criação de certificados próprios. | — | — | — | — |
| F12-22 | Assinatura digital criptográfica. | — | — | — | — |
| F12-23 | Validação de assinaturas. | — | — | — | — |
| F12-24 | Avisos sobre invalidação de assinaturas existentes. | — | — | — | — |

### F13 — Desfoque e censura permanente (10)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F13-01 | Desfoque visual. | — | — | — | — |
| F13-02 | Ajuste da intensidade. | — | — | — | — |
| F13-03 | Selecção da área. | — | — | — | — |
| F13-04 | Censura permanente. | — | — | — | — |
| F13-05 | Escolha da cor da censura. | — | — | — | — |
| F13-06 | Confirmação de operações irreversíveis. | — | — | — | — |
| F13-07 | Remoção efectiva de informação subjacente. | — | — | — | — |
| F13-08 | Remoção de texto OCR nas áreas censuradas. | — | — | — | — |
| F13-09 | Verificação do resultado final. | — | — | — | — |
| F13-10 | A interface deverá explicar claramente que desfoque visual não equivale necessariamente à eliminação segura da informação. | — | — | — | — |

### F14 — Configuração e exportação de documentos (35)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F14-01 | Nome automático. | — | — | — | — |
| F14-02 | Renomeação. | — | — | — | — |
| F14-03 | Validação do nome. | — | — | — | — |
| F14-04 | Tratamento de nomes duplicados. | — | — | — | — |
| F14-05 | PDF. | — | — | — | — |
| F14-06 | JPEG. | — | — | — | — |
| F14-07 | PNG. | — | — | — | — |
| F14-08 | WebP. | — | — | — | — |
| F14-09 | Exportação individual de imagens. | — | — | — | — |
| F14-10 | Exportação de imagens num ZIP. | — | — | — | — |
| F14-11 | Dimensão automática. | — | — | — | — |
| F14-12 | A4. | — | — | — | — |
| F14-13 | A5. | — | — | — | — |
| F14-14 | Letter. | — | — | — | — |
| F14-15 | Dimensões físicas de documentos de identificação. | — | — | — | — |
| F14-16 | Orientação automática, vertical e horizontal. | — | — | — | — |
| F14-17 | Margens. | — | — | — | — |
| F14-18 | Preservação de proporções. | — | — | — | — |
| F14-19 | Pré-visualização das dimensões finais. | — | — | — | — |
| F14-20 | Páginas com dimensões diferentes. | — | — | — | — |
| F14-21 | Palavra-passe. | — | — | — | — |
| F14-22 | Marca de água. | — | — | — | — |
| F14-23 | Paginação. | — | — | — | — |
| F14-24 | Partilha. | — | — | — | — |
| F14-25 | Impressão. | — | — | — | — |
| F14-26 | A interface deverá utilizar o termo Tamanho, em vez de Compressão. | — | — | — | — |
| F14-27 | Muito pequeno. | — | — | — | — |
| F14-28 | Pequeno. | — | — | — | — |
| F14-29 | Médio. | — | — | — | — |
| F14-30 | Grande. | — | — | — | — |
| F14-31 | Muito grande. | — | — | — | — |
| F14-32 | Cada nível deverá apresentar uma estimativa do tamanho final. | — | — | — | — |
| F14-33 | Investigar como apresentar estimativas sem transmitir uma falsa garantia de precisão. | — | — | — | — |
| F14-34 | A marca de água deverá suportar texto ou imagem, posição, rotação, dimensão, cor, transparência e selecção de páginas. | — | — | — | — |
| F14-35 | A paginação deverá suportar diferentes formatos, posições, número inicial personalizado e exclusão de páginas específicas. | — | — | — | — |

### F15 — Biblioteca e gestão de ficheiros (26)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F15-01 | Investigar padrões do Windows Explorer, Files by Google e outros gestores. | — | — | — | — |
| F15-02 | Pastas reais. | — | — | — | — |
| F15-03 | Criação de pastas. | — | — | — | — |
| F15-04 | Renomeação. | — | — | — | — |
| F15-05 | Movimentação. | — | — | — | — |
| F15-06 | Cópia. | — | — | — | — |
| F15-07 | Eliminação. | — | — | — | — |
| F15-08 | Navegação hierárquica. | — | — | — | — |
| F15-09 | Breadcrumbs. | — | — | — | — |
| F15-10 | Lista e grelha. | — | — | — | — |
| F15-11 | Miniaturas. | — | — | — | — |
| F15-12 | Favoritos. | — | — | — | — |
| F15-13 | Etiquetas. | — | — | — | — |
| F15-14 | Categorias. | — | — | — | — |
| F15-15 | Pesquisa por nome. | — | — | — | — |
| F15-16 | Pesquisa por conteúdo OCR. | — | — | — | — |
| F15-17 | Ordenação. | — | — | — | — |
| F15-18 | Selecção múltipla. | — | — | — | — |
| F15-19 | Operações em lote. | — | — | — | — |
| F15-20 | Propriedades dos documentos. | — | — | — | — |
| F15-21 | Espaço ocupado. | — | — | — | — |
| F15-22 | Detecção de ficheiros exactamente iguais. | — | — | — | — |
| F15-23 | Detecção de documentos visualmente semelhantes. | — | — | — | — |
| F15-24 | Sincronização com alterações efectuadas por gestores de ficheiros externos. | — | — | — | — |
| F15-25 | Partilha de documentos. | — | — | — | — |
| F15-26 | Abertura com aplicações externas. | — | — | — | — |

### F16 — Leitor de documentos (17)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F16-01 | Leitura vertical contínua. | — | — | — | — |
| F16-02 | Leitura horizontal. | — | — | — | — |
| F16-03 | Zoom. | — | — | — | — |
| F16-04 | Pesquisa de texto. | — | — | — | — |
| F16-05 | Selecção e cópia. | — | — | — | — |
| F16-06 | Marcadores. | — | — | — | — |
| F16-07 | Navegação directa para uma página. | — | — | — | — |
| F16-08 | Miniaturas. | — | — | — | — |
| F16-09 | Recuperação da última página consultada. | — | — | — | — |
| F16-10 | Ecrã inteiro. | — | — | — | — |
| F16-11 | Ocultação automática das ferramentas. | — | — | — | — |
| F16-12 | Rotação. | — | — | — | — |
| F16-13 | Impressão. | — | — | — | — |
| F16-14 | Partilha. | — | — | — | — |
| F16-15 | Entrada no modo de edição. | — | — | — | — |
| F16-16 | Reconfiguração do tamanho do documento. | — | — | — | — |
| F16-17 | Abertura de documentos protegidos. | — | — | — | — |

### F17 — Actividade e tarefas (21)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F17-01 | Geração de PDFs em segundo plano. | — | — | — | — |
| F17-02 | OCR. | — | — | — | — |
| F17-03 | Exportação. | — | — | — | — |
| F17-04 | Importação. | — | — | — | — |
| F17-05 | Download de actualizações. | — | — | — | — |
| F17-06 | Progresso real. | — | — | — | — |
| F17-07 | Progresso indeterminado. | — | — | — | — |
| F17-08 | Pausa. | — | — | — | — |
| F17-09 | Retomada. | — | — | — | — |
| F17-10 | Cancelamento. | — | — | — | — |
| F17-11 | Repetição de operações falhadas. | — | — | — | — |
| F17-12 | Notificações. | — | — | — | — |
| F17-13 | Continuação de outras operações enquanto existem tarefas em execução. | — | — | — | — |
| F17-14 | Recuperação após encerramento da aplicação. | — | — | — | — |
| F17-15 | Falta de armazenamento. | — | — | — | — |
| F17-16 | Gestão de memória. | — | — | — | — |
| F17-17 | Processamento incremental. | — | — | — | — |
| F17-18 | Libertação segura de recursos. | — | — | — | — |
| F17-19 | Investigar como o Telegram e gestores de downloads apresentam operações concorrentes. | — | — | — | — |
| F17-20 | Não eliminar partes essenciais de um rascunho antes de existir um resultado intermédio validado e recuperável. | — | — | — | — |
| F17-21 | Alteração explícita da prioridade de tarefa. | — | — | — | — |

### F18 — Rascunhos, reciclagem e versões (15)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F18-01 | Gravação automática. | — | — | — | — |
| F18-02 | Vários rascunhos simultâneos. | — | — | — | — |
| F18-03 | Recuperação de sessões. | — | — | — | — |
| F18-04 | Descarte voluntário. | — | — | — | — |
| F18-05 | Recuperação de rascunhos descartados durante 10 minutos. | — | — | — | — |
| F18-06 | Expiração de rascunhos abandonados após 30 dias. | — | — | — | — |
| F18-07 | Reciclagem de documentos durante 30 dias. | — | — | — | — |
| F18-08 | Restauro. | — | — | — | — |
| F18-09 | Eliminação definitiva. | — | — | — | — |
| F18-10 | Histórico de versões. | — | — | — | — |
| F18-11 | Até três versões anteriores por defeito. | — | — | — | — |
| F18-12 | Conservação de versões durante cinco dias. | — | — | — | — |
| F18-13 | Comparação de versões. | — | — | — | — |
| F18-14 | Restauro de uma versão. | — | — | — | — |
| F18-15 | Eliminação das versões quando o documento é definitivamente eliminado. | — | — | — | — |

### F19 — Segurança (16)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F19-01 | Protecção da aplicação. | — | — | — | — |
| F19-02 | Protecção individual de documentos. | — | — | — | — |
| F19-03 | Protecção de pastas. | — | — | — | — |
| F19-04 | Autenticação biométrica nativa. | — | — | — | — |
| F19-05 | Credenciais do dispositivo. | — | — | — | — |
| F19-06 | Palavra-passe de recuperação independente. | — | — | — | — |
| F19-07 | Redefinição de palavras-passe de documentos próprios. | — | — | — | — |
| F19-08 | Encriptação efectiva. | — | — | — | — |
| F19-09 | Protecção contra capturas de ecrã em documentos marcados. | — | — | — | — |
| F19-10 | Recuperação autorizada. | — | — | — | — |
| F19-11 | Avisos de perda de credenciais. | — | — | — | — |
| F19-12 | Preparação para desinstalação. | — | — | — | — |
| F19-13 | Preservação de documentos, etiquetas, favoritos, categorias, definições e versões. | — | — | — | — |
| F19-14 | Não implementar bloqueio automático por inactividade como requisito inicial. | — | — | — | — |
| F19-15 | Distinguir protecção visual, controlo de acesso e encriptação criptográfica. | — | — | — | — |
| F19-16 | Não assumir que a autenticação do Android permite desencriptar PDFs externos cuja palavra-passe seja desconhecida. | — | — | — | — |

### F20 — Definições e personalização (28)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F20-01 | Tema claro. | — | — | — | — |
| F20-02 | Tema escuro. | — | — | — | — |
| F20-03 | Seguir o sistema. | — | — | — | — |
| F20-04 | Alteração da cor de destaque. | — | — | — | — |
| F20-05 | Pré-visualização imediata. | — | — | — | — |
| F20-06 | Cores personalizadas. | — | — | — | — |
| F20-07 | Idioma. | — | — | — | — |
| F20-08 | Ecrã inicial predefinido. | — | — | — | — |
| F20-09 | Configuração da câmara. | — | — | — | — |
| F20-10 | Modo de digitalização predefinido. | — | — | — | — |
| F20-11 | Contagem decrescente. | — | — | — | — |
| F20-12 | Vibração. | — | — | — | — |
| F20-13 | Filtros predefinidos. | — | — | — | — |
| F20-14 | Tamanho predefinido dos documentos. | — | — | — | — |
| F20-15 | Configuração de OCR. | — | — | — | — |
| F20-16 | Segurança. | — | — | — | — |
| F20-17 | Armazenamento. | — | — | — | — |
| F20-18 | Notificações. | — | — | — | — |
| F20-19 | Acessibilidade. | — | — | — | — |
| F20-20 | Privacidade. | — | — | — | — |
| F20-21 | Ajuda offline. | — | — | — | — |
| F20-22 | Tutoriais. | — | — | — | — |
| F20-23 | Comunidade. | — | — | — | — |
| F20-24 | Conta. | — | — | — | — |
| F20-25 | Avaliação. | — | — | — | — |
| F20-26 | Actualizações. | — | — | — | — |
| F20-27 | Informações sobre a aplicação. | — | — | — | — |
| F20-28 | Investigar como organizar esta quantidade de opções sem criar uma interface excessivamente extensa. | — | — | — | — |

### F21 — Comunidade e avaliações (23)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F21-01 | Consulta pública sem autenticação. | — | — | — | — |
| F21-02 | Criação de conta. | — | — | — | — |
| F21-03 | Login com Google. | — | — | — | — |
| F21-04 | Login com e-mail. | — | — | — | — |
| F21-05 | Publicação de perguntas. | — | — | — | — |
| F21-06 | Respostas. | — | — | — | — |
| F21-07 | Votos. | — | — | — | — |
| F21-08 | Denúncias. | — | — | — | — |
| F21-09 | Publicação anónima perante outros utilizadores. | — | — | — | — |
| F21-10 | Edição e eliminação de publicações. | — | — | — | — |
| F21-11 | Notificações de respostas. | — | — | — | — |
| F21-12 | Pesquisa. | — | — | — | — |
| F21-13 | Avaliação de uma a cinco estrelas. | — | — | — | — |
| F21-14 | Nome opcional. | — | — | — | — |
| F21-15 | Comentário opcional. | — | — | — | — |
| F21-16 | Sugestões. | — | — | — | — |
| F21-17 | Avaliação offline. | — | — | — | — |
| F21-18 | Sincronização posterior. | — | — | — | — |
| F21-19 | Edição de avaliação existente. | — | — | — | — |
| F21-20 | Pedido de avaliação até duas vezes por semana enquanto não existir uma avaliação. | — | — | — | — |
| F21-21 | Não interromper operações importantes com pedidos de avaliação. | — | — | — | — |
| F21-22 | Investigar também desactivação, recuperação e eliminação de contas, com informação transparente sobre a conservação dos dados. | — | — | — | — |
| F21-23 | As estatísticas e os diagnósticos técnicos destinam-se à equipa de desenvolvimento, não a um painel público. | — | — | — | — |

### F22 — Actualizações (27)

| ID | Requisito | D | I | T | V |
|---|---|:---:|:---:|:---:|:---:|
| F22-01 | Verificação ao iniciar a aplicação. | — | — | — | — |
| F22-02 | Verificação periódica a cada 24 horas, quando permitida pelo Android. | — | — | — | — |
| F22-03 | Actualizações opcionais. | — | — | — | — |
| F22-04 | Actualizações obrigatórias definidas remotamente. | — | — | — | — |
| F22-05 | Bloqueio da aplicação após detectar uma actualização obrigatória. | — | — | — | — |
| F22-06 | Persistência do bloqueio quando a ligação é perdida. | — | — | — | — |
| F22-07 | Apresentação da versão instalada. | — | — | — | — |
| F22-08 | Apresentação da versão disponível. | — | — | — | — |
| F22-09 | Notas de lançamento. | — | — | — | — |
| F22-10 | Tamanho do APK. | — | — | — | — |
| F22-11 | Download paralelo por segmentos. | — | — | — | — |
| F22-12 | Progresso global. | — | — | — | — |
| F22-13 | Velocidade de transferência. | — | — | — | — |
| F22-14 | Tempo restante estimado. | — | — | — | — |
| F22-15 | Pausa. | — | — | — | — |
| F22-16 | Retomada. | — | — | — | — |
| F22-17 | Reconstrução do ficheiro. | — | — | — | — |
| F22-18 | Verificação de integridade. | — | — | — | — |
| F22-19 | Verificação da assinatura. | — | — | — | — |
| F22-20 | Permissão de instalação. | — | — | — | — |
| F22-21 | Instalação através dos mecanismos oficiais do Android. | — | — | — | — |
| F22-22 | Tratamento de falhas. | — | — | — | — |
| F22-23 | Reabertura após instalação. | — | — | — | — |
| F22-24 | Investigar gestores de downloads e aplicações Android que implementem mecanismos próprios de actualização. | — | — | — | — |
| F22-25 | Repositório privado de desenvolvimento. | — | — | — | — |
| F22-26 | Repositório público de distribuição. | — | — | — | — |
| F22-27 | Documentar os riscos do bloqueio obrigatório, especialmente quando o utilizador perde a ligação ou a actualização apresenta problemas. | — | — | — | — |

## Decisões e verificações pendentes

- [ ] Rever cobertura de cada módulo contra decisões aprovadas antes da implementação.
- [ ] Resolver persistência do zoom e falhas de recorte contínuo.
- [ ] Confirmar recuperação em actualizações obrigatórias sem alterar unilateralmente a política de bloqueio.
- [ ] Definir protecção de pastas, versões e preparação para desinstalação.
- [ ] Definir avaliações, comunidade, anonimato e retenção.
- [ ] Validar logótipo aprovado e contraste.
- [ ] Registar remoção de dedos como funcionalidade futura, não requisito obrigatório da primeira publicação.

## Actualização

Após cada módulo, actualizar os estados, registar testes e decisões e rever o ROADMAP.md e CHANGELOG.md. Não remover IDs; adicionar novos IDs estáveis para requisitos adicionais.

Fonte funcional: `docs/research/phase-00-a2/revised-a1/FUNCTIONAL_COVERAGE.csv` do pacote Phase 00-A.2 (449 entradas).

Matriz original: `docs/research/phase-00-a1/FUNCTIONAL_COVERAGE.csv` do pacote Phase 00-A.1.

Copyright © 2026 Armando Alberto Massingue. All rights reserved.

### Ensaio de finalização PDF

Rastreabilidade do pedido de finalização e verificação por ID no [candidato PDF](docs/testing/PDF-CANDIDATE.md). A validação pelo titular continua pendente.
