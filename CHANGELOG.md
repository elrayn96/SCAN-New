# SCAN - New — Changelog

Todas as alterações relevantes ao projecto SCAN - New serão documentadas neste ficheiro.

A organização deste documento é baseada no Keep a Changelog e a estratégia de versionamento do projecto é baseada no Semantic Versioning, complementada pelos identificadores de versão exigidos pelo Android.

- Keep a Changelog: https://keepachangelog.com/en/1.1.0/
- Semantic Versioning: https://semver.org/

## [Unreleased]

### Added

- Criação do repositório privado SCAN-New.
- Definição da identidade e dos objectivos gerais do projecto.
- Criação do ficheiro `README.md`.
- Criação da licença proprietária no ficheiro `LICENSE`.
- Criação dos avisos legais no ficheiro `NOTICE`.
- Criação do plano de desenvolvimento no ficheiro `ROADMAP.md`.
- Criação do inventário de requisitos e acompanhamento do desenvolvimento no ficheiro `CHECKLIST.md`.
- Criação das instruções para agentes de desenvolvimento no ficheiro `AGENTS.md`.
- Criação do histórico de alterações no ficheiro `CHANGELOG.md`.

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

- A viabilidade de todos os requisitos funcionais ainda não foi demonstrada.
- Os motores OCR e PDF ainda não foram seleccionados definitivamente.
- O reconhecimento de texto manuscrito e o suporte OCR a todos os idiomas previstos necessitam de validação.
- O cumprimento dos objectivos de tamanho do APK ainda não foi demonstrado.
- Os objectivos de desempenho e consumo de memória ainda necessitam de validação em dispositivos Android.
- As experiências técnicas preliminares não constituem validação completa em dispositivos físicos.
- A reconciliação integral dos requisitos de investigação com as decisões do projecto encontra-se pendente.
- Os resultados das investigações ainda deverão ser incorporados no repositório.
- Os resultados das investigações ainda deverão ser incorporados no repositório.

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