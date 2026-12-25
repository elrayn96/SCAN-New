<p align="center">

## Fase 05 em ensaio · 25 de Dezembro de 2026

Em Ficheiros, abre Documentos locais. Em Criar, usa Abrir no editor local. Usa apenas dados de ensaio. [Matriz e roteiro](docs/testing/PHASE-05.md).
  <img src="assets/branding/logo.png"
       alt="SCAN - New"
       width="128">
</p>

<h1 align="center">SCAN - New</h1>

**Digitalização e gestão de documentos PDF para Android.**

> Projecto proprietário em desenvolvimento.

## 1. Sobre o projecto

A SCAN - New é uma aplicação Android destinada à digitalização, edição, organização, protecção e gestão de documentos digitais.

O projecto pretende disponibilizar uma solução gratuita, moderna, eficiente e acessível, permitindo aos utilizadores realizar operações sobre documentos sem depender permanentemente de uma ligação à Internet.

## 2. Princípios fundamentais

- Funcionamento offline-first.
- Disponibilidade gratuita para utilização pessoal e profissional.
- Privacidade e segurança dos documentos.
- Compatibilidade com dispositivos de recursos limitados.
- Qualidade e precisão no processamento de documentos.
- Interface moderna, intuitiva, personalizável e acessível.
- Desenvolvimento incremental, documentado e orientado por testes.
- Independência de serviços externos para as funcionalidades essenciais.

## 3. Funcionalidades previstas

- Digitalização manual e automática de documentos.
- Captura individual e contínua.
- Digitalização de documentos de identificação, livros, recibos, fotografias e outros tipos de documentos.
- Detecção automática, recorte e correcção geométrica.
- Processamento de imagens e aplicação de filtros.
- Importação de imagens e documentos PDF.
- Criação, edição, junção e divisão de documentos.
- Reconhecimento óptico de caracteres (OCR), incluindo texto impresso e manuscrito.
- Pesquisa e extracção de texto.
- Anotações, assinaturas e marcas de água.
- Ocultação e redacção permanente de informações.
- Exportação de documentos PDF e imagens.
- Organização e gestão de ficheiros.
- Leitura integrada de documentos PDF.
- Gestão de rascunhos, versões e documentos eliminados.
- Protecção, autenticação e encriptação de documentos.
- Processamento de tarefas em segundo plano.
- Personalização da interface e suporte multilingue.
- Tutoriais interactivos.
- Comunidade, avaliações e sugestões.
- Sistema integrado de actualizações.

A descrição acima representa o âmbito geral previsto e não significa que estas funcionalidades já estejam implementadas.

## 4. Objectivos técnicos

| Propriedade | Objectivo |
|---|---|
| Plataforma | Android |
| Application ID | `com.intellectus.scwn` |
| Android mínimo | Android 8 — API 26 |
| Memória RAM mínima pretendida | 2 GB |
| Linguagem principal | Kotlin |
| Processamento nativo | C++ |
| Arquitecturas pretendidas | ARM32 e ARM64 |
| Formato de distribuição inicial | APK universal |
| Tamanho preferencial do APK | Até 10 MB |
| Tamanho máximo pretendido | 20 MB |
| Funcionamento essencial | Offline |
| Idioma predefinido | Português de Moçambique |

Os objectivos de tamanho, desempenho e compatibilidade serão avaliados durante o desenvolvimento, sem eliminação unilateral de funcionalidades.

## 5. Idiomas previstos

- Português de Moçambique.
- Português de Portugal.
- Inglês.
- Francês.
- Changana.
- Alemão.
- Mandarim.
- Espanhol.

## 6. Tecnologias

O projecto prevê a utilização das seguintes tecnologias:

- Kotlin.
- C++.
- Android SDK.
- Android NDK.
- JNI.
- CMake.
- Gradle.
- SQLite.
- Firebase, para funcionalidades que necessitem de serviços online.
- Git e GitHub.

A selecção definitiva das bibliotecas e dos motores de processamento será realizada progressivamente, considerando desempenho, compatibilidade, precisão, segurança, tamanho e licenciamento.

## 7. Metodologia de desenvolvimento

O desenvolvimento da SCAN - New segue uma abordagem incremental.

Para cada funcionalidade:

1. Identificar os requisitos.
2. Discutir e aprovar o comportamento pretendido.
3. Elaborar ou actualizar a documentação correspondente.
4. Implementar a funcionalidade.
5. Executar os testes aplicáveis.
6. Corrigir os problemas identificados.
7. Actualizar a documentação e o estado de implementação.
8. Avançar para a funcionalidade seguinte.

As decisões técnicas e funcionais deverão ser documentadas e justificadas.

A implementação de uma funcionalidade não implica automaticamente a sua validação.

## 8. Organização da documentação

A documentação será criada e actualizada progressivamente.

| Ficheiro ou directório | Finalidade |
|---|---|
| `README.md` | Apresentação geral do projecto |
| `LICENSE` | Licença do código proprietário |
| `NOTICE` | Avisos legais e direitos de autor |
| `ROADMAP.md` | Planeamento do desenvolvimento |
| `CHECKLIST.md` | Acompanhamento dos requisitos e funcionalidades |
| `AGENTS.md` | Instruções para agentes de desenvolvimento |
| `CHANGELOG.md` | Histórico de alterações |
| `docs/research/` | Investigação funcional e de experiência