# SCAN - New — Development Roadmap

## 26 de Dezembro de 2026 · candidato correctivo

Fases 05 e 06 abertas. Correcção parcial, sujeita aos critérios de aceitação e à decisão sobre composição PDF. [Matriz](docs/testing/CORRECCAO.md) · [Guia](docs/testing/VALIDAR-SCAN.md)

## 1. Objectivo

O presente documento estabelece o plano geral de desenvolvimento da SCAN - New, identificando as fases do projecto, os respectivos objectivos, as principais actividades, as dependências e os critérios de conclusão.

O roadmap constitui um documento evolutivo e deverá ser actualizado sempre que forem aprovadas alterações ao planeamento.

A ordem das fases não impede a preparação antecipada de componentes necessários a outras funcionalidades.

## 2. Metodologia de desenvolvimento

O projecto segue uma metodologia incremental.

Cada funcionalidade deverá passar pelas seguintes etapas:

1. Identificação dos requisitos.
2. Discussão do comportamento pretendido.
3. Análise das dependências.
4. Aprovação das decisões funcionais e técnicas.
5. Elaboração ou actualização da documentação.
6. Implementação.
7. Execução dos testes aplicáveis.
8. Correcção dos problemas identificados.
9. Actualização da documentação.
10. Actualização do checklist.
11. Validação e integração.

Não é necessário concluir antecipadamente a documentação detalhada de todas as funcionalidades.

A documentação de cada funcionalidade deverá ser elaborada antes da respectiva implementação e actualizada durante o desenvolvimento.

## 3. Estados de desenvolvimento

| Estado | Significado |
|---|---|
| PLANNED | Actividade prevista |
| RESEARCHING | Em investigação |
| SPECIFYING | Em especificação |
| APPROVED | Especificação aprovada |
| IN_PROGRESS | Em implementação |
| IMPLEMENTED | Implementada, mas ainda não completamente validada |
| TESTING | Em testes |
| VALIDATED | Critérios de aceitação aplicáveis satisfeitos |
| BLOCKED | Dependente da resolução de um impedimento |
| DEFERRED | Adiada mediante aprovação |
| COMPLETED | Actividade concluída |

A existência de código funcional não implica automaticamente a conclusão de uma actividade.

Os testes realizados em ambientes cloud deverão ser distinguidos dos testes realizados em dispositivos Android físicos.

## 4. Phase 00 — Research and Feasibility

**Estado:** investigação preliminar realizada, com validações pendentes.

### Objectivos

- Investigar aplicações de digitalização e gestão de documentos.
- Analisar interfaces, gestos e percursos de utilização.
- Identificar requisitos funcionais.
- Investigar tecnologias e bibliotecas.
- Avaliar a viabilidade técnica.
- Identificar riscos, limitações e alternativas.

### Subfases

- Phase 00-A.1 — Investigação funcional e inventário inicial.
- Phase 00-A.2 — Investigação aprofundada de UX e auditoria de evidências.
- Phase 00-B — Investigação técnica e análise de arquitectura.

### Resultados

- Inventário de requisitos.
- Relatórios de investigação.
- Referências visuais.
- Comparações de tecnologias.
- Diagramas e percursos de utilização.
- Identificação de riscos técnicos.
- Planos de testes e validação.

### Continuidade

As lacunas identificadas serão aprofundadas durante a especificação e implementação das respectivas funcionalidades.

A investigação preliminar não constitui uma validação definitiva da viabilidade de todos os requisitos.

## 5. Phase 01 — Project Foundation

**Estado:** em curso.

### Objectivos

Preparar a infraestrutura fundamental do projecto e estabelecer as regras de desenvolvimento.

### Actividades

- Criar o repositório privado SCAN-New.
- Elaborar o README.
- Definir a licença proprietária.
- Elaborar os avisos legais.
- Criar o roadmap.
- Criar o checklist geral.
- Elaborar as instruções para agentes de desenvolvimento.
- Criar o histórico de alterações.
- Incorporar os resultados das investigações existentes.
- Organizar a estrutura inicial de directórios.
- Configurar o ambiente Android.
- Configurar Kotlin e Gradle.
- Configurar C++, NDK, CMake e JNI.
- Preparar a gestão de dependências.
- Configurar exclusões de ficheiros sensíveis.
- Preparar instruções de compilação local.
- Compilar uma versão mínima de desenvolvimento.

### Critérios de conclusão

- Repositório privado organizado.
- Documentos fundamentais disponíveis.
- Investigações preservadas.
- Ambiente de compilação configurado.
- Estrutura inicial Android disponível.
- Compilação mínima validada num ambiente compatível.

A criação do repositório público e a configuração dos workflows de publicação serão realizadas posteriormente.

## 6. Phase 02 — Application Foundation

**02-I** — [Refinamento](docs/testing/PHASE-02I.md) aprovado e integrado pelo PR #9. [02-J](docs/testing/PHASE-02J.md) integrada no PR #10. [03-A](docs/testing/PHASE-03A.md) integrada no PR #11 com pendências transferidas à 03-B. A Actividade continua adiada.

**Histórico:** Etapa 02-H encerrada por decisão do titular, com integração autorizada pelo PR #8. O titular confirmou a aprovação dos testes automatizados executados. A [validação manual](docs/testing/PHASE-02H.md) permanece pendente e as interfaces continuam demonstrativas.

Retoma-se o ciclo incremental de especificação, aprovação, implementação, testes, validação, correcções, nova validação e integração. A experiência MVP permanece isolada. A Fase 03 requer especificação separada.

### Objectivos

Estabelecer a arquitectura inicial e os componentes fundamentais da aplicação.

### Actividades

- Definir a arquitectura modular.
- Definir os contratos entre componentes.
- Preparar a persistência local.
- Preparar a gestão de ficheiros temporários.
- Preparar o modelo de documentos e páginas.
- Preparar a gestão de tarefas.
- Integrar a identidade visual.
- Implementar o sistema de temas.
- Implementar a personalização das cores.
- Preparar os oito idiomas previstos.
- Implementar os componentes visuais reutilizáveis.
- Implementar o sistema de navegação.
- Implementar a barra de navegação flutuante.
- Preparar os ecrãs principais.
- Implementar os estados fundamentais de carregamento, erro e indisponibilidade.

### Critérios de conclusão

- Aplicação inicial navegável.
- Identidade visual integrada.
- Infraestrutura fundamental disponível.
- Componentes preparados para a integração incremental das funcionalidades.

## 7. Phase 03 — Document Capture

**Estado:** planeada.

### Objectivos

Implementar a digitalização de documentos através da câmara.

### Actividades

- Integração da câmara traseira.
- Gestão de permissões.
- Pré-visualização da câmara.
- Captura manual.
- Captura automática.
- Detecção de documentos.
- Classificação automática e manual.
- Controlo do flash.
- Zoom, foco e exposição.
- Captura através dos botões de volume.
- Avisos de qualidade da imagem.
- Detecção de iluminação insuficiente.
- Temporizador de captura automática.
- Orientação dos documentos.
- Captura individual.
- Captura contínua.
- Prevenção de capturas duplicadas.
- Digitalização de documentos de identificação.
- Digitalização de passaportes e cartas de condução.
- Digitalização de livros.
- Digitalização de recibos.
- Digitalização de fotografias.
- Digitalização de cartões de visita.
- Digitalização de quadros.

### Dependências

- Infraestrutura Android.
- Modelo de documentos e páginas.
- Armazenamento temporário.
- Processamento básico de imagens.
- Gestão de sessões de captura.

### Critérios de conclusão

- Captura funcional em condições normais.
- Gestão adequada de permissões e interrupções.
- Integração das imagens capturadas no fluxo de edição.
- Critérios de qualidade documentados.
- Testes físicos registados quando disponíveis.

## 8. Phase 04 — Image Processing

**Estado:** planeada.

### Objectivos

Implementar as operações de transformação e melhoria das imagens digitalizadas.

### Actividades

- Detecção dos limites dos documentos.
- Recorte automático.
- Recorte manual.
- Manipulação dos cantos e das margens.
- Lupa de precisão.
- Correcção de perspectiva.
- Nova detecção dos limites.
- Rotação em ângulos predefinidos.
- Rotação livre.
- Inversão de imagens.
- Separação de páginas de livros.
- Correcção de curvatura.
- Filtros de imagem.
- Remoção de sombras.
- Ajuste de brilho.
- Ajuste de contraste.
- Ajuste de saturação.
- Ajuste de nitidez.
- Ajuste da intensidade dos filtros.
- Comparação com a imagem original.
- Aplicação de filtros a páginas seleccionadas.
- Preferências de filtros por tipo de documento.
- Integração com o sistema de desfazer e refazer.

### Critérios de conclusão

- Transformações funcionais e consistentes.
- Pré-visualizações adequadas.
- Preservação da qualidade dos documentos.
- Gestão eficiente da memória.
- Integração com os fluxos de captura e edição.

A remoção automática de dedos não faz parte dos requisitos obrigatórios da primeira versão pública.

## 9. Phase 05 — Document Editor and Import

**Estado:** implementação parcial em ensaio. [Cobertura, riscos e testes](docs/testing/PHASE-05.md).

### Objectivos

Implementar a construção, importação e edição de documentos compostos por múltiplas páginas.

### Actividades

- Importação de imagens.
- Importação de múltiplas imagens.
- Importação de documentos PDF.
- Importação de múltiplos documentos PDF.
- Integração com a partilha do Android.
- Tratamento de documentos protegidos por palavra-passe.
- Criação de documentos vazios.
- Criação de páginas vazias.
- Combinação de páginas digitalizadas e importadas.
- Adição de páginas.
- Substituição de páginas.
- Duplicação de páginas.
- Eliminação individual e múltipla.
- Reordenação por arrastamento.
- Movimentação para uma posição específica.
- Inversão da ordem das páginas.
- Junção de documentos.
- Divisão de documentos.
- Extracção de páginas.
- Selecção múltipla.
- Sistema unificado de desfazer e refazer.
- Integração com o armazenamento de rascunhos.

### Critérios de conclusão

- Edição consistente de documentos com múltiplas páginas.
- Ausência de limites arbitrários de páginas.
- Preservação das operações recuperáveis.
- Tratamento de erros sem perda indevida de informação.

## 10. Phase 06 — PDF Engine and Export

**Estado:** planeada.

### Objectivos

Implementar a geração, transformação, preservação e exportação de documentos.

### Actividades

- Selecção e validação do motor PDF.
- Geração de documentos PDF.
- Preservação das estruturas nativas dos PDFs importados.
- Preservação de texto, ligações, marcadores e formulários.
- Gestão das dimensões das páginas.
- Formatos de papel.
- Orientação das páginas.
- Configuração de margens.
- Preservação de proporções.
- Documentos com dimensões de páginas diferentes.
- Composição de documentos de identificação.
- Níveis de tamanho de ficheiro.
- Estimativa do tamanho final.
- Exportação de imagens.
- Exportação JPEG, PNG e WebP.
- Exportação individual ou agrupada em ZIP.
- Numeração de páginas.
- Marcas de água.
- Protecção de PDFs por palavra-passe.
- Metadados da aplicação.
- Gravação segura dos documentos.
- Integração com a partilha do Android.
- Integração com a impressão.

### Critérios de conclusão

- Documentos exportados válidos.
- Preservação das propriedades aplicáveis dos documentos importados.
- Processamento de documentos extensos.
- Gestão segura de erros e interrupções.
- Verificação da integridade dos ficheiros produzidos.

## 11. Phase 07 — Optical Character Recognition

**Estado:** planeada.

### Objectivos

Implementar o reconhecimento, tratamento e pesquisa de texto.

### Actividades

- Investigação experimental dos motores OCR.
- Reconhecimento de texto impresso.
- Reconhecimento de texto manuscrito.
- Suporte aos idiomas previstos.
- Identificação automática do idioma.
- Selecção manual do idioma.
- Reconhecimento local desde a primeira utilização.
- Processamento automático conforme os recursos disponíveis.
- Processamento manual.
- Reconhecimento por página.
- Reconhecimento de documentos completos.
- Correcção manual dos resultados.
- Cópia de texto.
- Exportação de texto.
- Geração de PDFs pesquisáveis.
- Indexação e pesquisa de texto.
- Gestão de modelos OCR.
- Avaliação de precisão, memória e desempenho.

### Critérios de conclusão

- Funcionamento offline desde a primeira utilização.
- Qualidade de reconhecimento avaliada por idioma.
- Distinção entre reconhecimento impresso e manuscrito.
- Integração com o editor, motor PDF e pesquisa.

As limitações técnicas deverão ser documentadas. Nenhum idioma ou requisito aprovado poderá ser removido unilateralmente.

## 12. Phase 08 — Advanced Document Tools

**Estado:** planeada.

### Objectivos

Implementar ferramentas avançadas de edição, assinatura e protecção de informações.

### Actividades

- Anotações de texto.
- Desenho livre.
- Realce de texto.
- Linhas e setas.
- Formas geométricas.
- Configuração de cores.
- Configuração de espessura, tamanho e opacidade.
- Criação de assinaturas manuscritas.
- Importação de assinaturas.
- Gestão de assinaturas reutilizáveis.
- Assinaturas digitais baseadas em certificados.
- Importação de certificados compatíveis.
- Criação de certificados próprios.
- Validação de assinaturas digitais.
- Tratamento de assinaturas invalidadas por alterações.
- Ocultação visual de informações.
- Redacção permanente.
- Remoção do conteúdo subjacente à redacção.
- Remoção do texto OCR correspondente.
- Verificação da irreversibilidade da redacção.

### Critérios de conclusão

- Ferramentas integradas no editor.
- Operações consistentes com os formatos suportados.
- Distinção clara entre ocultação visual e redacção permanente.
- Segurança e integridade verificadas.

## 13. Phase 09 — File Library and PDF Reader

**Estado:** planeada.

### Objectivos

Implementar a gestão, organização e visualização dos documentos.

### Actividades

- Biblioteca de documentos.
- Armazenamento na localização pública prevista.
- Criação e gestão de pastas.
- Renomeação de ficheiros.
- Movimentação de documentos.
- Selecção múltipla.
- Ordenação e pesquisa.
- Favoritos.
- Etiquetas e categorias.
- Detecção de documentos duplicados.
- Sugestões de documentos visualmente semelhantes.
- Sincronização com alterações externas.
- Informação de armazenamento.
- Avisos de espaço insuficiente.
- Leitor PDF integrado.
- Abertura de documentos externos.
- Navegação vertical e horizontal.
- Memorização da última página.
- Marcadores.
- Selecção e cópia de texto.
- Pesquisa dentro dos documentos.
- Abertura em leitores externos.
- Edição de documentos existentes.
- Substituição ou criação de uma nova versão.
- Redução do tamanho de documentos existentes.

### Critérios de conclusão

- Documentos acessíveis e organizados.
- Consistência entre a biblioteca e os ficheiros reais.
- Leitura funcional dos documentos suportados.
- Gestão adequada das alterações externas.

## 14. Phase 10 — Persistence and Recovery

**Estado:** planeada.

### Objectivos

Consolidar a persistência, recuperação de documentos e continuidade das operações.

### Actividades

- Consolidação da base de dados local.
- Migrações da base de dados.
- Gravação automática.
- Gestão de múltiplos rascunhos.
- Recuperação de sessões interrompidas.
- Gestão de rascunhos abandonados.
- Recuperação de documentos descartados.
- Histórico de versões.
- Limites e políticas de retenção.
- Reciclagem.
- Eliminação permanente.
- Limpeza de ficheiros temporários.
- Gestão de tarefas em segundo plano.
- Progresso das operações.
- Cancelamento, pausa e retoma quando aplicáveis.
- Prioridade das tarefas.
- Notificações.
- Recuperação após encerramento da aplicação.
- Tratamento de armazenamento insuficiente.
- Preparação para desinstalação.
- Exportação e recuperação de informações locais.

### Critérios de conclusão

- Recuperação consistente das operações suportadas.
- Ausência de perda indevida de documentos.
- Aplicação correcta das políticas de retenção.
- Gestão segura dos recursos temporários.

A infraestrutura de persistência e tarefas necessária às fases anteriores deverá ser implementada antecipadamente.

## 15. Phase 11 — Security and Privacy

**Estado:** planeada.

### Objectivos

Consolidar os mecanismos de segurança e privacidade da aplicação.

### Actividades

- Protecção da aplicação por PIN.
- Autenticação biométrica.
- Integração com credenciais do dispositivo.
- Protecção individual de documentos.
- Protecção de pastas.
- Encriptação de documentos protegidos.
- Gestão segura de chaves.
- Protecção contra capturas de ecrã.
- Configuração de mecanismos de recuperação.
- Recuperação autorizada de documentos próprios.
- Protecção de rascunhos e versões.
- Tratamento de perda de credenciais.
- Gestão segura de certificados.
- Auditoria das permissões Android.
- Revisão da exposição de dados.
- Testes de segurança.

### Critérios de conclusão

- Protecção efectiva dos documentos abrangidos.
- Ausência de dependência de uma simples ocultação visual.
- Recuperação limitada aos mecanismos autorizados.
- Ausência de chaves privadas globais incorporadas no APK.
- Limitações de recuperação devidamente documentadas.

A segurança deverá ser considerada desde o início do desenvolvimento, não apenas nesta fase.

## 16. Phase 12 — Settings and User Assistance

**Estado:** planeada.

### Objectivos

Consolidar as definições, personalização, acessibilidade e assistência ao utilizador.

### Actividades

- Definições gerais.
- Definições de digitalização.
- Definições de filtros.
- Definições de exportação.
- Definições de OCR.
- Definições de armazenamento.
- Definições de segurança.
- Definições de tarefas.
- Definições de actualizações.
- Pesquisa nas definições.
- Personalização de temas e cores.
- Selecção de idioma.
- Revisão das traduções.
- Tutoriais interactivos.
- Possibilidade de ignorar e repetir tutoriais.
- Ajuda disponível offline.
- Revisão de acessibilidade.
- Informações sobre a aplicação.
- Apresentação das licenças aplicáveis.

### Critérios de conclusão

- Preferências persistentes.
- Alterações aplicadas correctamente.
- Tutoriais integrados nos fluxos reais.
- Funcionalidades essenciais de assistência disponíveis offline.

## 17. Phase 13 — Online Services

**Estado:** planeada.

### Objectivos

Implementar os serviços online sem comprometer o funcionamento offline das funcionalidades essenciais.

### Actividades

- Planeamento do Firebase.
- Definição da estrutura dos dados remotos.
- Configuração do projecto Firebase.
- Autenticação.
- Gestão de perfis.
- Comunidade.
- Publicação de perguntas e respostas.
- Participação anónima perante outros utilizadores.
- Edição e eliminação de publicações.
- Votação.
- Denúncias.
- Notificações de respostas.
- Avaliações da aplicação.
- Sugestões.
- Fila offline de operações compatíveis.
- Diagnósticos técnicos.
- Preferências de recolha de dados.
- Regras de segurança.
- Moderação.
- Políticas de conservação e eliminação de dados.
- Monitorização dos custos.

### Critérios de conclusão

- Funcionalidades essenciais independentes do Firebase.
- Operações online com controlo de acesso.
- Tratamento de indisponibilidade da rede.
- Políticas de privacidade transparentes.
- Ausência de transferência não autorizada dos documentos dos utilizadores.

A eventual aplicação administrativa independente será planeada separadamente.

## 18. Phase 14 — Application Updates

**Estado:** planeada.

### Objectivos

Implementar um sistema integrado de actualizações da aplicação.

### Actividades

- Consulta de versões disponíveis.
- Verificação no arranque.
- Verificação periódica conforme as limitações Android.
- Actualizações opcionais.
- Actualizações obrigatórias.
- Persistência do estado de actualização obrigatória.
- Bloqueio da utilização conforme a política aprovada.
- Download integrado de APKs.
- Download paralelo por segmentos.
- Adaptação do número de transferências simultâneas.
- Pausa e retoma.
- Recuperação de transferências interrompidas.
- Alternativa quando HTTP Range não estiver disponível.
- Reconstrução e validação do ficheiro.
- Verificação SHA-256.
- Verificação do Application ID.
- Verificação da assinatura digital.
- Integração com o instalador Android.
- Tratamento de erros de download e instalação.

### Critérios de conclusão

- Actualizações provenientes de fontes autorizadas.
- APKs validados antes da instalação.
- Continuidade das transferências quando tecnicamente possível.
- Instalação mediante os mecanismos de autorização do Android.
- Nenhuma instalação silenciosa não autorizada.

## 19. Phase 15 — Integration, Testing and Optimization

**Estado:** planeada.

### Objectivos

Validar a aplicação integrada e optimizar a sua utilização de recursos.

### Actividades

- Testes unitários.
- Testes de integração.
- Testes de interface.
- Testes de regressão.
- Testes de segurança.
- Testes de recuperação.
- Testes de compatibilidade Android.
- Testes em ARM32 e ARM64.
- Testes de compatibilidade com páginas de memória de 16 KB.
- Testes em dispositivos com 2 GB de RAM.
- Testes no Samsung Galaxy A06.
- Testes de documentos extensos.
- Medição de consumo de memória.
- Medição de utilização de CPU.
- Avaliação do consumo energético.
- Avaliação do desempenho térmico.
- Medição dos tempos de processamento.
- Avaliação da precisão dos algoritmos.
- Análise do tamanho do APK.
- Optimização de dependências.
- Optimização de recursos.
- Optimização de código Kotlin e C++.
- Auditoria de licenças.
- Revisão da documentação.

### Objectivos técnicos

- Android 8 ou superior.
- Compatibilidade pretendida com dispositivos de 2 GB de RAM.
- Distribuição universal ARM32 e ARM64.
- Tamanho preferencial do APK até 10 MB.
- Tamanho máximo pretendido de 20 MB.
- Funcionamento offline das funcionalidades essenciais.
- Qualidade e precisão adequadas às funcionalidades.

### Critérios de conclusão

- Requisitos obrigatórios implementados e validados.
- Problemas críticos resolvidos.
- Resultados experimentais documentados.
- Limitações conhecidas identificadas.
- Objectivos técnicos avaliados.
- Aprovação expressa do responsável pelo projecto.

A optimização não deverá resultar na eliminação unilateral de funcionalidades.

Os testes deverão ocorrer também durante todas as fases anteriores.

## 20. Phase 16 — Release and Distribution

**Estado:** planeada.

### Objectivos

Preparar e efectuar a primeira publicação oficial da SCAN - New.

### Actividades

- Criar o repositório público SCAN-New-Releases.
- Configurar os repositórios.
- Configurar as regras de protecção aplicáveis.
- Configurar os workflows de compilação e validação.
- Configurar os workflows de preparação de releases.
- Configurar a publicação mediante autorização manual.
- Criar localmente a chave de assinatura de produção.
- Preparar cópias de segurança protegidas da chave.
- Finalizar a licença de utilizador final.
- Finalizar a política de privacidade.
- Finalizar os termos de utilização.
- Finalizar as regras da comunidade.
- Consolidar as licenças de terceiros.
- Preparar instruções de instalação.
- Preparar a documentação pública.
- Compilar a versão candidata.
- Assinar o APK.
- Validar a assinatura.
- Gerar o checksum SHA-256.
- Testar a instalação.
- Testar a actualização.
- Preparar as notas de lançamento.
- Obter autorização expressa para publicação.
- Publicar a versão oficial.
- Validar o sistema de distribuição.

### Critérios de conclusão

- APK oficial assinado e validado.
- Documentação legal disponível.
- Repositório público sem código-fonte proprietário.
- Distribuição funcional.
- Aprovação expressa do responsável pelo projecto.

Nenhum commit, push, merge, tag ou compilação deverá, isoladamente, originar uma publicação pública automática.

## 21. Versionamento

O projecto deverá utilizar uma estratégia de versionamento baseada em Semantic Versioning, complementada pelos identificadores de versão exigidos pelo Android.

| Etapa | Identificador indicativo |
|---|---|
| Fundação | 0.0.1-alpha |
| Desenvolvimento incremental | 0.x.x-alpha |
| Integração e validação | 0.x.x-beta |
| Candidata à publicação | 1.0.0-rc.1 |
| Primeira versão pública | 1.0.0 |

As versões intermédias não constituem necessariamente versões públicas.

O versionCode do Android deverá aumentar de forma adequada entre versões distribuídas.

## 22. Regras transversais

As seguintes regras aplicam-se a todas as fases:

- Preservar o funcionamento offline das funcionalidades essenciais.
- Respeitar os requisitos aprovados.
- Documentar antes de implementar.
- Actualizar a documentação durante o desenvolvimento.
- Não eliminar requisitos sem aprovação.
- Não introduzir dependências sem avaliação técnica e legal.
- Não incorporar credenciais ou chaves privadas no código-fonte.
- Não inventar resultados de testes.
- Distinguir estimativas de medições reais.
- Distinguir testes cloud de testes em dispositivos físicos.
- Preservar os dados dos utilizadores.
- Considerar acessibilidade e internacionalização.
- Considerar segurança desde o início.
- Monitorizar progressivamente o tamanho do APK e o consumo de recursos.
- Não publicar versões sem autorização expressa.

## 23. Gestão de alterações ao roadmap

Qualquer alteração relevante deverá identificar:

- A fase afectada.
- A alteração proposta.
- A respectiva justificação.
- As dependências afectadas.
- Os requisitos afectados.
- Os riscos introduzidos.
- A decisão do responsável pelo projecto.

As alterações aprovadas deverão ser reflectidas no roadmap, no checklist e na documentação correspondente.

## 24. Estado actual

**Fase actual:** [Fase 03-B — Detecção, recorte e lote](docs/testing/PHASE-03B.md).

**Próxima actividade:** compilação no Galaxy A06, avaliação do titular e correcções antes da integração.

**Responsável pelo projecto:** Armando Alberto Massingue.

---

Copyright © 2026 Armando Alberto Massingue.

SCAN - New. All rights reserved.
### Candidato de finalização

A escrita PDF para páginas de imagem foi antecipada para a branch de ensaio da Fase 05. Composição de páginas PDF nativas, integração completa da biblioteca e validação permanecem por concluir. [Matriz de execução](docs/testing/PDF-CANDIDATE.md).
