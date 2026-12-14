# SCAN - New — Agent Instructions

## 1. Identificação do projecto

- **Projecto:** SCAN - New
- **Responsável:** Armando Alberto Massingue
- **Repositório privado:** SCAN-New
- **Repositório público previsto:** SCAN-New-Releases
- **Application ID:** `com.intellectus.scwn`
- **Plataforma:** Android
- **Licenciamento:** Proprietário
- **Linguagens principais:** Kotlin e C++

O presente documento estabelece as instruções que deverão ser respeitadas pelos agentes de inteligência artificial e demais colaboradores envolvidos no desenvolvimento do projecto.

## 2. Autoridade e aprovação

O responsável pelo projecto possui a autoridade final sobre as decisões funcionais, técnicas, arquitecturais, visuais e legais.

Os agentes poderão investigar, analisar, recomendar e implementar soluções dentro do âmbito autorizado.

Sem autorização expressa, os agentes não deverão:

- Eliminar requisitos.
- Adicionar funcionalidades fora do âmbito solicitado.
- Alterar comportamentos previamente aprovados.
- Alterar significativamente a arquitectura.
- Substituir tecnologias ou bibliotecas aprovadas.
- Alterar a identidade visual.
- Alterar as condições de licenciamento.
- Introduzir serviços pagos.
- Publicar versões da aplicação.
- Tornar público o código-fonte.
- Criar ou modificar recursos externos.
- Executar operações destrutivas ou irreversíveis.

Quando existirem dúvidas relevantes, contradições ou decisões pendentes, estas deverão ser apresentadas ao responsável pelo projecto.

## 3. Documentos de referência

Antes de iniciar qualquer actividade, o agente deverá consultar os documentos relevantes existentes no repositório.

Os principais documentos incluem:

- `README.md`
- `LICENSE`
- `NOTICE`
- `ROADMAP.md`
- `CHECKLIST.md`
- `CHANGELOG.md`
- `AGENTS.md`

Quando disponíveis, deverão também ser consultados:

- `docs/project/`
- `docs/research/`
- `docs/technical-research/`
- `docs/specifications/`
- `docs/architecture/`
- `docs/design/`
- `docs/decisions/`
- `docs/testing/`
- `docs/legal/`

Os relatórios de investigação constituem fontes de referência e não representam automaticamente decisões aprovadas.

Em caso de contradição entre documentos, o agente deverá identificar o conflito e solicitar esclarecimento, em vez de escolher silenciosamente uma interpretação.

## 4. Metodologia de desenvolvimento

O desenvolvimento deverá seguir uma abordagem incremental.

Para cada actividade:

1. Analisar o estado actual do projecto.
2. Identificar os requisitos afectados.
3. Consultar a documentação existente.
4. Identificar dependências e riscos.
5. Apresentar questões e decisões pendentes.
6. Obter as aprovações necessárias.
7. Elaborar ou actualizar a documentação correspondente.
8. Implementar a funcionalidade autorizada.
9. Executar os testes aplicáveis.
10. Corrigir os problemas identificados.
11. Actualizar a documentação.
12. Actualizar o checklist.
13. Actualizar o changelog quando aplicável.
14. Apresentar os resultados.

Não deverá ser elaborada antecipadamente toda a documentação detalhada da aplicação quando apenas uma funcionalidade específica estiver a ser preparada.

## 5. Âmbito das actividades

Cada actividade deverá permanecer dentro do âmbito definido pelo responsável pelo projecto.

Os agentes não deverão:

- Implementar funcionalidades de fases futuras sem necessidade ou autorização.
- Realizar refactorizações não relacionadas com a actividade.
- Alterar ficheiros desnecessariamente.
- Substituir código funcional sem justificação.
- Introduzir alterações meramente cosméticas fora do âmbito.
- Eliminar funcionalidades existentes para simplificar a implementação.

Quando uma alteração adicional for tecnicamente necessária, a sua necessidade deverá ser explicada e documentada.

## 6. Princípio offline-first

A SCAN - New deverá funcionar segundo uma arquitectura offline-first.

As funcionalidades essenciais deverão estar disponíveis sem ligação à Internet e sem obrigatoriedade de criação de conta.

O funcionamento offline deverá abranger, conforme as respectivas especificações:

- Digitalização.
- Processamento de imagens.
- Recorte e filtros.
- Importação.
- Edição de documentos.
- Reconhecimento óptico de caracteres.
- Anotações e assinaturas locais.
- Exportação.
- Gestão de ficheiros.
- Leitura de documentos.
- Pesquisa local.
- Definições.
- Tutoriais e assistência essenciais.

O Firebase e outros serviços remotos não deverão constituir dependências obrigatórias para estas funcionalidades.

As políticas de actualizações obrigatórias constituem uma excepção específica, sujeita à respectiva documentação aprovada.

Os agentes não deverão introduzir dependências remotas em funcionalidades essenciais sem autorização.

## 7. Arquitectura e tecnologias

O desenvolvimento deverá considerar:

- Kotlin para os componentes Android e a lógica aplicacional.
- C++ para componentes nativos cuja utilização seja tecnicamente justificada.
- Android SDK.
- Android NDK.
- JNI.
- CMake.
- Gradle.
- Persistência local.
- Firebase para serviços online autorizados.

A utilização de C++ deverá considerar os benefícios reais de desempenho, precisão, memória e reutilização.

A escolha definitiva de bibliotecas, motores PDF, motores OCR e componentes especializados deverá respeitar as decisões aprovadas durante o desenvolvimento.

Os agentes deverão evitar complexidade arquitectural desnecessária e dependências excessivas.

## 8. Compatibilidade e desempenho

Os seguintes objectivos deverão ser considerados durante o desenvolvimento:

- Android 8 ou superior.
- API mínima 26.
- Compatibilidade pretendida com dispositivos de 2 GB de RAM.
- Suporte ARM32 e ARM64.
- Distribuição inicial através de APK universal.
- Tamanho preferencial do APK até 10 MB.
- Tamanho máximo pretendido de 20 MB.
- Qualidade e precisão no processamento de documentos.

Os objectivos de desempenho e tamanho deverão ser avaliados progressivamente.

A optimização não deverá resultar na eliminação unilateral de funcionalidades.

Os agentes deverão considerar:

- Consumo de memória.
- Utilização de CPU.
- Consumo energético.
- Desempenho térmico.
- Tempos de processamento.
- Tamanho das dependências.
- Tamanho do APK.
- Processamento de documentos extensos.
- Libertação adequada de recursos.
- Gestão eficiente de imagens e ficheiros temporários.

As estimativas deverão ser claramente distinguidas das medições reais.

## 9. Qualidade do código

O código deverá ser:

- Legível.
- Organizado.
- Consistente.
- Modular quando adequado.
- Testável.
- Seguro.
- Documentado.
- Fácil de manter.

Os agentes deverão utilizar nomes descritivos para classes, funções, variáveis e componentes.

Os comentários deverão explicar principalmente:

- Algoritmos complexos.
- Decisões técnicas.
- Comportamentos não evidentes.
- Restrições de compatibilidade.
- Gestão de memória.
- Considerações de segurança.
- Limitações conhecidas.
- Contratos entre componentes.

Os comentários não deverão limitar-se a repetir aquilo que o código já expressa claramente.

Código temporário, experimental ou incompleto deverá ser devidamente identificado.

## 10. Idiomas e convenções

A documentação interna deverá ser elaborada preferencialmente em português de Moçambique.

Os seguintes elementos deverão utilizar inglês:

- Nomes de ficheiros técnicos.
- Nomes de classes.
- Nomes de funções.
- Nomes de variáveis.
- Nomes de módulos.
- Identificadores técnicos.
- Mensagens de commit.

Os comentários explicativos poderão ser escritos em português de Moçambique, mantendo a consistência com o código existente.

Os documentos legais deverão possuir versões em português de Moçambique e inglês, conforme as decisões do projecto.

A aplicação deverá considerar os seguintes idiomas:

- Português de Moçambique.
- Português de Portugal.
- Inglês.
- Francês.
- Changana.
- Alemão.
- Mandarim.
- Espanhol.

Os textos apresentados aos utilizadores deverão utilizar recursos de internacionalização, evitando textos fixos directamente no código.

Os idiomas não deverão ser removidos devido a dificuldades de implementação sem autorização expressa.

## 11. Interface e experiência do utilizador

Os agentes deverão respeitar as especificações visuais e funcionais aprovadas.

Deverão considerar:

- Consistência visual.
- Acessibilidade.
- Temas claro e escuro.
- Tema definido pelo sistema.
- Personalização.
- Diferentes dimensões de ecrã.
- Orientação do dispositivo.
- Gestos.
- Estados de carregamento.
- Estados de erro.
- Estados vazios.
- Interrupções de operações.
- Feedback visual.
- Animações.
- Navegação intuitiva.

Os ícones da interface deverão utilizar recursos gráficos apropriados, preferencialmente vectoriais.

Emojis não deverão substituir os ícones funcionais da aplicação.

As referências de outras aplicações deverão servir como fontes de investigação e inspiração, sem reprodução indevida de elementos protegidos.

## 12. Segurança

A segurança deverá ser considerada desde o início do desenvolvimento.

É proibido incorporar no código-fonte ou nos repositórios:

- Palavras-passe reais.
- Chaves privadas.
- Credenciais administrativas.
- Tokens secretos.
- Certificados privados de produção.
- Chaves privadas de assinatura de APK.
- Credenciais de contas de serviço Firebase.
- Informações pessoais utilizadas indevidamente como dados de teste.

Os ficheiros sensíveis deverão ser excluídos do controlo de versões quando aplicável.

Os mecanismos de segurança não deverão depender exclusivamente da ocultação de elementos da interface.

Os agentes deverão considerar:

- Permissões Android.
- Validação de entradas.
- Integridade dos ficheiros.
- Encriptação.
- Gestão segura de chaves.
- Protecção de documentos.
- Autenticação.
- Recuperação autorizada.
- Segurança dos serviços remotos.
- Protecção contra acesso não autorizado.

Não deverão ser implementados mecanismos destinados a contornar protecções de documentos de terceiros.

## 13. Privacidade e dados dos utilizadores

Os documentos dos utilizadores deverão permanecer sob o seu controlo.

Sem autorização expressa e uma especificação de privacidade aprovada, os agentes não deverão implementar a transferência de:

- Documentos.
- Imagens digitalizadas.
- Conteúdo OCR.
- Assinaturas.
- Nomes de ficheiros.
- Informações de localização.
- Credenciais.
- Outros dados pessoais sensíveis.

A recolha de dados técnicos deverá respeitar as políticas aprovadas.

Os agentes não deverão introduzir mecanismos ocultos de monitorização, identificação ou recolha de dados.

As políticas de conservação e eliminação de dados deverão corresponder ao comportamento real do sistema.

## 14. Integridade dos documentos

Os agentes deverão priorizar a preservação dos documentos e dos dados dos utilizadores.

Deverão considerar:

- Gravação segura.
- Recuperação após interrupções.
- Falhas de armazenamento.
- Encerramento inesperado da aplicação.
- Cancelamento de operações.
- Corrupção de ficheiros.
- Gestão de rascunhos.
- Histórico de versões.
- Eliminação segura.
- Consistência entre a base de dados e os ficheiros reais.

A substituição de documentos existentes deverá utilizar mecanismos que reduzam o risco de perda de informação.

As operações de redacção permanente deverão remover efectivamente o conteúdo abrangido, e não apenas ocultá-lo visualmente.

A importação e edição de PDFs deverão preservar as estruturas nativas aplicáveis, conforme os requisitos aprovados.

## 15. Dependências e licenciamento

Antes de introduzir uma dependência, o agente deverá analisar:

- Finalidade.
- Licença.
- Versão.
- Compatibilidade Android.
- Compatibilidade com o projecto proprietário.
- Estado de manutenção.
- Segurança.
- Tamanho.
- Dependências transitivas.
- Funcionamento offline.
- Impacto no desempenho.
- Alternativas disponíveis.

Bibliotecas com licenças permissivas poderão ser consideradas, mediante cumprimento das respectivas condições.

Componentes sujeitos a LGPL, MPL ou outras licenças com obrigações específicas deverão ser analisados individualmente.

Componentes sujeitos a GPL ou AGPL não deverão ser incorporados sem análise de compatibilidade e autorização expressa.

Componentes comerciais ou pagos exigem autorização prévia.

Componentes cuja licença não possa ser identificada não deverão ser incorporados.

Os agentes deverão preservar os avisos legais, atribuições e textos de licenciamento exigidos.

As dependências incorporadas deverão ser registadas na documentação correspondente.

## 16. Testes e validação

Os agentes deverão executar os testes aplicáveis às funcionalidades implementadas.

Os testes poderão incluir:

- Testes unitários.
- Testes de integração.
- Testes de interface.
- Testes de regressão.
- Testes de segurança.
- Testes de recuperação.
- Testes de desempenho.
- Testes de compatibilidade.
- Testes de integridade documental.

Os resultados deverão identificar:

- Ambiente de execução.
- Versões relevantes.
- Configuração utilizada.
- Dados de teste.
- Procedimento.
- Resultado esperado.
- Resultado observado.
- Limitações.
- Problemas identificados.

Os agentes não deverão inventar resultados de testes nem declarar como executados testes que não foram realizados.

Os testes em ambientes cloud, computadores, emuladores e dispositivos Android físicos deverão ser claramente distinguidos.

A indisponibilidade de um dispositivo físico deverá ser registada como limitação, e não como validação bem-sucedida.

## 17. Checklist de desenvolvimento

O ficheiro `CHECKLIST.md` deverá ser mantido actualizado.

Os identificadores existentes deverão ser preservados.

Os estados utilizados incluem:

- D — Documentado e aprovado.
- I — Implementado.
- T — Testado.
- V — Validado.

O agente deverá actualizar apenas os estados efectivamente alcançados.

A execução de testes não implica necessariamente a sua aprovação.

A validação deverá depender do cumprimento dos critérios de aceitação aplicáveis.

Novos requisitos deverão receber identificadores únicos.

Requisitos existentes não deverão ser eliminados silenciosamente.

Requisitos adiados, bloqueados ou alterados deverão possuir uma justificação documentada.

## 18. Documentação

A documentação deverá evoluir juntamente com o código.

Sempre que uma implementação alterar o comportamento aprovado, a alteração deverá ser autorizada e reflectida nos documentos correspondentes.

Os agentes deverão:

- Preservar o histórico das decisões.
- Evitar documentação contraditória.
- Identificar informações desactualizadas.
- Registar limitações conhecidas.
- Documentar interfaces e contratos relevantes.
- Registar alterações arquitecturais.
- Preservar os relatórios originais de investigação.
- Identificar claramente propostas ainda não aprovadas.

Não deverão ser criados documentos vazios apenas para preencher uma estrutura de directórios.

## 19. Git e controlo de versões

Antes de modificar o repositório, o agente deverá analisar o estado actual do Git e identificar alterações existentes.

Os agentes não deverão eliminar, substituir ou reverter alterações do responsável pelo projecto sem autorização.

Os commits deverão ser organizados, descritivos e relacionados com actividades específicas.

As mensagens deverão seguir preferencialmente a convenção Conventional Commits.

Exemplos:

- `feat: implement manual document capture`
- `fix: resolve image rotation issue`
- `docs: update camera specification`
- `test: add document export tests`
- `refactor: improve image processing pipeline`
- `perf: reduce image processing memory usage`
- `build: configure native compilation`
- `ci: add automated build validation`
- `chore: update project dependencies`

Os agentes não deverão executar commits, pushes, merges, criação de tags ou alterações de branches sem autorização aplicável.

Operações destrutivas, incluindo force push, eliminação de branches e reescrita do histórico, exigem autorização expressa.

### 19.1. Validação manual e integração incremental obrigatórias

Em cada implementação, incluir o roteiro manual completo directamente no relatório final e guardá-lo na documentação da fase. Um link ou uma lista de áreas não basta. Identificar a revisão testada. Antes dos ensaios, fornecer comandos PowerShell exactos para obter a branch, verificar o commit, compilar, instalar, executar os testes automatizados, abrir a aplicação e recolher logs. Distinguir Internet de execução offline e indicar os pré-requisitos da cache e do dispositivo. Excluir comandos destrutivos sem justificação e autorização.

Cada caso terá ID único MAN-<fase>-<número>, título, requisito, objectivo, pré-condições, dados, estado inicial, passos concretos numerados, resultado esperado, critérios explícitos de aprovação e reprovação, recuperação quando necessária, campo de resultado do titular e evidências a recolher. Usar os nomes exactos dos controlos, menus e ecrãs. Para ícones sem texto indicar símbolo, posição e descrição de acessibilidade. Conferir o roteiro contra a implementação entregue.

Por funcionalidade, cobrir os cenários aplicáveis de uso normal, entradas inválidas, estados vazios, cancelamento, repetição, recuperação após falha, retrocesso, rotação, encerramento e reabertura, permissões concedidas e recusadas, modo offline, compatibilidade visual e regressões anteriores. Omitir casos irrelevantes. Encadear os ensaios, explicitar quando reiniciar, repor exemplos ou limpar estado temporário. Nunca exigir eliminação de documentos reais.

| ID | Teste | Resultado | Observações |
|---|---|---|---|
| MAN-XX-001 | Nome do teste | PENDENTE | |

Aceitar apenas PENDENTE, APROVADO, REPROVADO, BLOQUEADO e NÃO APLICÁVEL. Aceitar respostas por ID e estado, com passo e sintomas quando disponíveis. Após cada retorno, actualizar a tabela, corrigir os problemas e fornecer um novo roteiro de repetição dos IDs afectados e regressões relacionadas. Não transportar aprovações para comportamentos alterados sem nova confirmação.

Distinguir testes automatizados preparados, executados e aprovados, testes manuais pendentes, testes manuais aprovados pelo titular e funcionalidades efectivamente validadas. Não inferir aprovação manual a partir de automatização ou autorização de merge. Sem confirmação explícita do titular, não marcar um caso manual como aprovado. Registar origem e limites da evidência, sem inventar métricas.

Para cada próxima fase:

1. Criar a branch a partir da main actualizada.
2. Implementar exclusivamente o âmbito autorizado.
3. Criar commits atómicos após revisão e git diff --check, com inclusão explícita dos ficheiros.
4. Executar os testes disponíveis.
5. Publicar a branch.
6. Preparar o pull request.
7. Entregar o roteiro detalhado de testes manuais.
8. Aguardar resultados do titular.
9. Corrigir problemas comunicados.
10. Repetir testes afectados e regressões pertinentes.
11. Obter aprovação final explícita.
12. Actualizar documentação, evidências e pull request.
13. Após confirmar a revisão, conflitos e verificações obrigatórias, retirar o estado de rascunho e integrar na main respeitando as protecções.
14. Actualizar a main local por fast-forward e conferir hashes, conteúdo e estado final.

A aprovação explícita da etapa autoriza executar autonomamente a integração acordada sem pedir confirmação de cada comando. Não contornar protecções, publicar releases ou iniciar outra fase sem a respectiva especificação e autorização. Preservar a branch experimental feat/mvp isolada.

## 20. Compilação e publicação

As compilações de desenvolvimento deverão ser distinguidas das compilações oficiais.

Nenhum commit, push, merge, tag ou compilação deverá originar automaticamente uma publicação oficial.

A publicação deverá depender de autorização expressa do responsável pelo projecto.

As chaves privadas de assinatura de produção deverão ser criadas e conservadas localmente, de forma segura.

O código-fonte proprietário não deverá ser incluído no repositório público de distribuição.

Os agentes não deverão publicar APKs, releases ou outros artefactos sem autorização.

## 21. Gestão de recursos externos

Os agentes não deverão criar, modificar ou eliminar recursos externos sem autorização.

Esta regra aplica-se, entre outros, a:

- Repositórios GitHub.
- Projectos Firebase.
- Bases de dados remotas.
- Serviços cloud.
- Domínios.
- Contas.
- Certificados.
- Configurações de facturação.
- Workflows de publicação.

A utilização de serviços que possam gerar custos deverá ser previamente aprovada.

## 22. Relatório de conclusão

No final de cada actividade, o agente deverá apresentar um relatório contendo, conforme aplicável:

1. Objectivo da actividade.
2. Trabalho realizado.
3. Ficheiros criados.
4. Ficheiros modificados.
5. Ficheiros eliminados.
6. Decisões técnicas tomadas.
7. Dependências introduzidas ou alteradas.
8. Testes executados.
9. Resultados dos testes.
10. Medições de desempenho.
11. Limitações identificadas.
12. Problemas pendentes.
13. Requisitos afectados.
14. Actualizações da documentação.
15. Actualizações do checklist.
16. Recomendações para a actividade seguinte.

As decisões tomadas sem orientação explícita deverão ser identificadas e justificadas.

Os agentes deverão distinguir claramente aquilo que foi planeado, implementado, testado e validado.

## 23. Gestão de impedimentos

Quando uma actividade não puder ser concluída, o agente deverá:

- Identificar o impedimento.
- Explicar a respectiva causa.
- Identificar os requisitos afectados.
- Apresentar alternativas viáveis.
- Identificar os riscos de cada alternativa.
- Registar o trabalho pendente.
- Solicitar uma decisão quando necessário.

Os agentes não deverão ocultar falhas, limitações ou resultados negativos.

## 24. Disposição final

O objectivo dos agentes é auxiliar o responsável pelo projecto no desenvolvimento da SCAN - New, respeitando as decisões aprovadas, a integridade do código, a segurança, a privacidade e a qualidade da aplicação.

O presente documento deverá ser actualizado sempre que forem aprovadas alterações às regras de desenvolvimento.

---

Copyright © 2026 Armando Alberto Massingue.

SCAN - New. All rights reserved.