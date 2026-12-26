# SCAN - New — Changelog

## 26 de Dezembro de 2026 · candidato correctivo

Importação directa na sessão de recorte, grelha, gestor SAF, job de PDF, índice e controlos de ensaio. Sem build Android. [Matriz](docs/testing/CORRECCAO.md) · [Guia](docs/testing/VALIDAR-SCAN.md)

## Fase 05 em ensaio · 25 de Dezembro de 2026

Adicionados documentos locais, importação, partilha e operações de páginas. Ajustados detector, filtros, câmara, diálogo de pasta e revisão. Sem APK validado. [Matriz e roteiro](docs/testing/PHASE-05.md).

Todas as alterações relevantes ao projecto SCAN - New serão documentadas neste ficheiro.

A organização deste documento é baseada no Keep a Changelog e a estratégia de versionamento do projecto é baseada no Semantic Versioning, complementada pelos identificadores de versão exigidos pelo Android.

- Keep a Changelog: https://keepachangelog.com/en/1.1.0/
- Semantic Versioning: https://semver.org/

## [Unreleased]
- Candidato 0.1.0-alpha com escrita PDF para páginas de imagem, destino SAF e grelha de ordem. [Verificação e limites](docs/testing/PDF-CANDIDATE.md).

- Corrigida a criação de CreationDock sem XML. [Primeiro ensaio no A06](docs/testing/PRIMEIRO-ENSAIO.md). Compilação e validação pendentes.

### 25 de Dezembro — consolidação de digitalização

- [Resolução, recuperação, filtros e ensaios](docs/testing/SCAN-25.md). Compilação e validação física pendentes.

### 03 e 04 — 22 de Dezembro, candidato local

- Correcções de detecção, lupa, exposição, revisão, rotação, histórico, convite, saída, arranque e avisos.
- Processamento não destrutivo, oito perfis, ajustes, comparação, âmbito por páginas, preferências e divisão de livro. [Relatório e testes pendentes](docs/testing/PHASE-04.md).


### 03-B — 21 de Dezembro, revisão local

- Famílias de captura, detecção multiescala, exposição, cache de revisão, miniaturas, saída, gesto Criar, arranque e avisos internos. [Bancadas, fontes e pendências](docs/testing/03B-REVISAO-21.md).

### 03-B — Correcção local pendente de validação

- Detector por bordas e regiões, estabilização e exposição junto do foco.
- Régua circular, revisão em carrossel, miniaturas editadas e cores de sessão.
- Ajustes de arranque e notificações. [Medições e limitações](docs/testing/03B-CORRECCAO.md).

### 03-B — Revisão de 17 de Dezembro

- Rotação sobre a selecção rectificada, lupa, enquadramento alternativo CameraX, exposição contextual e contador separado.
- Novos símbolos, diálogo com página e quantidade e recuperação do modo do rascunho. Regressões com marcadores assimétricos. Validação Android pendente.

### 03-B — Refinamento do visor e recorte

- Revistos disparador, flash, miniaturas, vectores de edição e diálogo de saída.
- Corrigidos deslocamento de arestas inclinadas, correspondência dos gestos com a imagem rodada, orientações EXIF reflectidas e confirmação de gravação de lote e rascunho.
- Adicionados painel de rotação provisória, espelho vertical e testes de regressão. Compilação e avaliação no A06 pendentes. Sem exportação nesta revisão.

### Correcções da 03-B em avaliação
- A barra da câmara reserva espaço horizontal sem ocupar a altura do visor. Mantidos os controlos, a análise e o recorte. O botão Criar roda apenas o símbolo. Reforçada a sincronização de testes dos diálogos e adicionada uma regressão de medição do visor.
- Espresso verifica o conteúdo actual de Ficheiros e aguarda a abertura do painel Criar. O teste do visor identifica a tentativa, o estado da transmissão e o disparador em caso de falha.
- Direcção do enquadramento do CameraX limitada às constantes LTR e RTL para corrigir WrongConstant, sem suprimir o Lint.
- Substituição explícita do índice e dos recortes guardados, com isolamento das coordenadas no histórico.
- Medição da pré-visualização antes da ligação à câmara traseira, mensagens locais de recuperação e diagnóstico técnico em debug.
- Composição de arranque na primeira superfície da aplicação e destaque das notificações por ler nos dois temas. Validação no Galaxy A06 pendente.

### Fase 03-B — Em avaliação

- Detecção de limites, captura automática opcional, recorte com lupa, perspectiva, rotação, espelho e lote.
- Ajustes de arranque, notificações, contraste, controlos e saída com rascunho. [Limitações e avaliação](docs/testing/PHASE-03B.md).

### Fase 03-A — Integrada no PR #11 com pendências

- Scanear passa a abrir a câmara traseira. Capturas manuais privadas, revisão e recuperação da sessão. Sem processamento ou exportação real.
- Corrigidos arranque, contraste de painéis e armazenamento, gestos, notificações demonstrativas e edição do nome com extensão fixa.
- [Âmbito, limitações de compilação e guia de experiência](docs/testing/PHASE-03A.md).

### Fase 02-J — Integrada pelo PR #10 com pendências

- Ajustados arranque, translucidez, contraste do armazenamento, toque, importação e retorno.
- Cartões e modos comuns ao Início e Ficheiros. Pesquisa fixa com sugestões e histórico local também nas Definições.
- Painel Criar acima do botão original, folha A4 ilustrativa e notificação opcional de demonstração em Debug.
- Testes preparados. [Limitações da execução e guia de experiência](docs/testing/PHASE-02J.md). Sem captura ou exportação real.

### Fase 02-I — Refinamento aprovado e integrado pelo PR #9

- Identificação textual no arranque, barra flutuante sem legendas, ícones seleccionados preenchidos e relógio de Actividade.
- Início e Criar partilham quatro atalhos. Importar abre Imagens ou PDF. Painéis com pega, rotação do botão central e filtros compactos.
- Pesquisa na própria aba, aviso junto do sino, cartões translúcidos e cabeçalhos simplificados.
- Ficheiros com miniaturas fictícias, filtros sublinhados, menus ancorados, nova pasta e dois exemplos de armazenamento. Nenhum acesso a ficheiros reais.
- Actividade mostra temporariamente «Em desenvolvimento». Câmara e captura continuam simuladas. Avaliação livre do titular separada da automatização. Compilação e execução pendentes por indisponibilidade do Gradle no ambiente Linux.

### Encerramento da Fase 02-H

- O titular confirmou que todos os testes automatizados que executou após a correcção passaram e autorizou o encerramento e a integração no PR #8. Sem métricas adicionais comunicadas.
- Os sete [casos manuais](docs/testing/PHASE-02H.md) aguardam resultados próprios. O AGENTS.md passa a exigir roteiro detalhado no relatório e no repositório, evidência por ID e integração autónoma após aprovação.
- Mantida a experiência feat/mvp isolada. Sem início da Fase 03 ou publicação de versão.

### Fase 02-H — regressão visual integrada

- Retomado o desenvolvimento incremental a partir do PR #7. A branch experimental permanece isolada.
- As faixas horizontais com conteúdo excedente recebem o arrasto antes da navegação entre abas. Em Ficheiros, Voltar retira o tipo sem perder Recentes ou Favoritos. A raiz distingue biblioteca vazia de pesquisa sem resultados e o fecho da selecção tem descrição própria.
- Partilha demonstrativa por ícone vectorial no resultado da junção. Contraste próprio para mensagens de falha, cancelamento e eliminação nos dois temas.
- Quatro testes JVM e três testes instrumentados acrescentados e um percurso de junção reforçado. Verificações estáticas concluídas. Gradle indisponível antes das tarefas. Compilação, Lint, testes, medição e aceitação visual por confirmar.

- Após o primeiro ensaio no A06, corrigida a largura do conteúdo sintético no teste de arrasto horizontal. Mantida a exigência de deslocamento zero da aba. Nova execução pendente.

### Revisão do Início — fase 02-B

- Após a integração do PR #6, o Início reutiliza os dados de demonstração e o menu de Ficheiros. Renomear, copiar, mover, marcar como favorito e eliminar actuam em memória. Remover dos recentes permite reposição pela pesquisa.
- Pré-visualização ilustrativa, notificações de demonstração e regresso ao estado anterior. Grelha adaptável nos resultados, ordenação numérica por tamanho, duas direcções para o nome e selecção de datas guiada.
- Os 41 testes JVM passaram no ambiente Linux. A execução Android e a validação visual desta revisão aguardam o dispositivo. Sem novas permissões, versões, dependências ou operações reais.

### Interfaces de demonstração — E, F e revisão integrada

- Actividade com filtros, fila, rascunhos, detalhes e acções simuladas. Definições com pesquisa e oito categorias. Pré-visualização de temas e cores em memória.
- Sete testes JVM e cinco instrumentados adicionais. A etapa D passou na validação comunicada pelo titular e foi integrada pelo PR #5.


### Added

- Etapa D — orientação horizontal explícita do cabeçalho de criação para corrigir o erro Orientation do Lint.
- Etapa D — setas verticais de ordenação com áreas de toque sem rotação e teste dos dois sentidos.
- Etapa D — painel Criar translúcido com expansão e cinco cartões. Scanear abre o visor simulado. Formato e cinco tamanhos de PDF na exportação demonstrativa.
- Selecção de PDFs fictícios, grelha com miniaturas ilustrativas, arrasto animado e setas por identificador, progresso cancelável e resultado demonstrativo. Nove testes JVM e cinco testes instrumentados adicionais.

- Etapa C — explorador de exemplos em memória, com caminhos navegáveis, vistas de lista, grelha e detalhes, pesquisa por nome, ordenação, favoritos e propriedades.
- Selecção múltipla e simulações de criação de pasta, renomeação, cópia, movimentação e eliminação com confirmação. Sete testes JVM e três testes instrumentados adicionais.

- Navegação horizontal limitada às quatro abas principais com transição direccional, testes de gestos e fundo vectorial com curvas nos temas claro e escuro.

- Etapa B — Início demonstrativo com atalhos, recentes em lista ou grelha, menu por documento, ilustração de estado vazio e reposição de exemplos.
- Pesquisa local nos exemplos com filtros por tipo, datas e ordenação. As alterações de filtros ficam em edição até serem aplicadas.
- Cinco testes unitários de pesquisa e filtros e três testes instrumentados do Início.

- Fase 02, etapa A — paletas diurna e nocturna, tipografia nativa, superfícies reutilizáveis e ícones vectoriais.
- Janela de arranque nativa com o ícone oficial, sem espera artificial.
- Barra flutuante com Início, Ficheiros, Actividade e Definições e botão central para o painel Criar. A navegação conserva a aba e posições de leitura no estado da actividade.
- Testes instrumentados de selecção, regresso, fecho do painel e recriação, ainda por executar.

- Criação do repositório privado SCAN-New.
- Definição da identidade e dos objectivos gerais do projecto.
- Criação do ficheiro `README.md`.
- Criação da licença proprietária no ficheiro `LICENSE`.
- Criação dos avisos legais no ficheiro `NOTICE`.
- Criação do plano de desenvolvimento no ficheiro `ROADMAP.md`.
- Criação do inventário de requisitos e acompanhamento do desenvolvimento no ficheiro `CHECKLIST.md`.
- Criação das instruções para agentes de desenvolvimento no ficheiro `AGENTS.md`.
- Criação do histórico de alterações no ficheiro `CHANGELOG.md`.
- Estrutura Android inicial, Gradle Wrapper, catálogo de versões e configuração do módulo `app`.
- Biblioteca `scan_native` em C++17 com CMake, ligação Kotlin–JNI, compilação ARM32/ARM64 e testes de pacote, versão e cálculo nativo.
- Logótipo oficial no README e recursos adaptativos normal, circular e monocromático em cinco densidades.

### Changed

- Os atalhos do Início abrem os mesmos percursos de Criar. O selector reflecte os exemplos disponíveis no explorador ao iniciar a junção.
- Etapa C integrada pelo PR #4 após aprovação dos 15 testes instrumentados no Galaxy A06.

- Ver todos abre os Recentes do explorador demonstrativo. Voltar sai primeiro da selecção e permite subir na hierarquia antes do regresso ao Início.
- O titular confirmou 11/11 testes instrumentados da etapa B no Galaxy A06, com compilação Debug e execução conjunta de Lint e testes unitários bem-sucedidas.

- Durante o arrasto horizontal, o conteúdo da aba vizinha acompanha o dedo e cada aba mantém a posição de leitura. A distância e a velocidade determinam a conclusão ou o regresso. Nos extremos existe resistência sem passagem cíclica. A barra e o fundo permanecem fixos.
- Testes de navegação com início do gesto afastado das margens, verificação das duas páginas a meio do arrasto e confirmação do regresso após cancelamento.

- O Início substitui o destino provisório da etapa A. Actividade e Definições receberam interfaces demonstrativas nas etapas E e F.

- Substituição do ecrã inicial de exemplo por destinos provisórios sem acesso a documentos ou serviços.

- Separação das camadas de cor e monocromática, com fundo azul comum e máscaras aplicadas pelo launcher.

### Fixed

- Medição dos cartões de Ficheiros e Início pelo conteúdo antes de igualar alturas, para evitar títulos com altura nula na grelha.

- Realce de toque e foco restrito ao ícone arredondado na barra inferior. Testes de pesquisa e de regresso do painel Criar ajustados após a segunda execução no Galaxy A06.

- Ajuste do espaço antes de Recentes, alinhamento dos cartões da grelha e correcção do recorte das sombras dos cartões e da barra inferior.
- O teste de recriação identifica explicitamente a janela do painel Criar. Repetição aprovada na suite de 11 testes.

- Substituição dos ícones predefinidos e remoção de pixels residuais fora da área segura da variante temática.

### Research

- Realização da Phase 00-A.1 — Investigação funcional e inventário inicial.
- Realização da Phase 00-A.2 — Investigação aprofundada de UX e auditoria de evidências.
- Realização da Phase 00-B — Investigação técnica e análise de arquitectura.
- Identificação de requisitos funcionais e técnicos.
- Identificação de alternativas tecnológicas.
- Identificação de riscos, limitações e questões pendentes.
- Realização de experiências técnicas preliminares em ambiente não Android.
- Incorporação dos resultados das investigações Phase 00-A.1, Phase 00-A.2 e Phase 00-B no repositório.
- Processamento de 646 ficheiros provenientes dos três arquivos originais.
- Preservação de 604 ficheiros distintos, incluindo uma versão revista da matriz de cobertura funcional.
- Identificação e exclusão de 42 duplicações exactas.
- Verificação da integridade dos ficheiros através de SHA-256.
- Preservação dos três arquivos ZIP originais numa localização externa ao repositório.
- Organização dos relatórios funcionais, técnicos e experimentais.
- Auditoria preliminar de 1.164 referências Markdown locais.
- Correcção de cinco referências internas afectadas pela reorganização dos directórios.

### Decisions

- Manter a configuração validada em Windows com Gradle 9.3.1, AGP 9.1.1, SDK 36, Kotlin/JVM 17, NDK 30.0.16248370, CMake 4.1.2 e C++17 para armeabi-v7a e arm64-v8a.
- Manter temporariamente a minificação Release desactivada.
- Pré-carregar 21 dependências futuras na cache do titular sem as adicionar ao APK.
- Adopção de uma metodologia de desenvolvimento incremental.
- Elaboração da documentação detalhada antes da implementação de cada funcionalidade.
- Adopção do princípio offline-first.
- Definição do Android como plataforma inicial.
- Definição de Kotlin e C++ como linguagens principais.
- Definição do Application ID `com.intellectus.scwn`.
- Definição do Android 8, API 26, como versão mínima pretendida.
- Definição de 2 GB de RAM como objectivo mínimo de compatibilidade.
- Definição dos objectivos de tamanho do APK.
- Adopção de licenciamento proprietário.
- Separação entre o repositório privado de desenvolvimento e o futuro repositório público de distribuição.
- Exigência de autorização expressa para a publicação de versões oficiais.
- Adopção de um sistema de acompanhamento de documentação, implementação, testes e validação.

### Known Issues

- As etapas D e E/F/G foram integradas após confirmação do titular. O estado dos exemplos é temporário.

- A validação da etapa A no telefone foi parcial. O Wrapper encontrou a rede indisponível ao tentar obter o Gradle 9.3.1 ausente da cache Linux. A fidelidade visual e o impacto no APK continuam por medir.

- A viabilidade de todos os requisitos funcionais ainda não foi demonstrada.
- Os motores OCR e PDF ainda não foram seleccionados definitivamente.
- O reconhecimento de texto manuscrito e o suporte OCR a todos os idiomas previstos necessitam de validação.
- O cumprimento dos objectivos de tamanho do APK ainda não foi demonstrado.
- Os objectivos de desempenho e consumo de memória ainda necessitam de validação em dispositivos Android.
- As experiências técnicas preliminares não constituem validação completa em dispositivos físicos.
- A reconciliação integral dos requisitos de investigação com as decisões do projecto encontra-se pendente.
- Aviso CXX5304 sobre versões XML dos metadados do Android SDK. Instalação das Command-line Tools por confirmar.
- Faltam testes em Android 8, ARM32, páginas de 16 KB e dispositivo de 2 GB de RAM.
- Release sem assinatura de produção. Preparação do KSP e validação conjunta das dependências futuras pendentes.
- Faltam recompilação, medição dos APKs e verificação visual do ícone e do contraste em dispositivo após a substituição.

---

## Convenções

As alterações deverão ser organizadas, quando aplicável, nas seguintes categorias:

| Categoria | Finalidade |
|---|---|
| Added | Novas funcionalidades ou componentes |
| Changed | Alterações a funcionalidades existentes |
| Deprecated | Funcionalidades cuja descontinuação está prevista |
| Removed | Funcionalidades ou componentes removidos |
| Fixed | Correcções de problemas |
| Security | Alterações relacionadas com segurança |
| Performance | Melhorias de desempenho |
| Research | Actividades e resultados de investigação |
| Decisions | Decisões relevantes para o projecto |
| Known Issues | Problemas e limitações conhecidos |

Apenas deverão ser utilizadas as categorias relevantes para cada versão.

## Regras de actualização

- Registar alterações relevantes durante o desenvolvimento.
- Manter as alterações ainda não associadas a uma versão na secção `Unreleased`.
- Não declarar funcionalidades como implementadas quando apenas foram planeadas.
- Não declarar problemas como corrigidos sem evidências suficientes.
- Identificar alterações incompatíveis.
- Registar alterações relevantes à arquitectura.
- Registar alterações de segurança.
- Registar limitações conhecidas.
- Não eliminar silenciosamente o histórico de versões.
- Não incluir credenciais, segredos ou dados pessoais.
- Não confundir versões internas com versões publicadas.

Quando uma versão for oficialmente identificada, as alterações correspondentes deverão ser transferidas para uma secção própria, contendo o número da versão e a respectiva data.

As versões públicas deverão possuir notas de lançamento adequadas aos utilizadores finais.

---

Copyright © 2026 Armando Alberto Massingue.

SCAN - New. All rights reserved.