# 02-J — Correcções da experiência de utilização

O titular aprovou a 02-I. O PR #9 foi integrado em a2eff37281c9abe913950d29c632e87e5df548d8, base de feat/phase-02j-ux-corrections. A referência remota feat/mvp ficou em afeb22eb6034c5bce4bc17ad533410da5bc2ff6e. Nenhuma branch MVP local nesta cópia.

Foram consultadas as 24 páginas de observações e as 27 imagens. As 11 referências da interface orientam esta entrega. As 16 sobre captura e revisão ficam reservadas às fases seguintes. A 02-J não abre a câmara, não produz PDFs nem lê ficheiros pessoais.

## Implementação

- Os dois temas usam alpha B3 (179/255, cerca de 70%) em card_glass, badge_glass, create_glass e create_tile_fill. Apenas a superfície recebe essa opacidade. A barra fixa recebe um fundo sólido ao deslocar para manter o texto legível. O aviso de armazenamento continua vermelho com legenda. O feedback de pressão tem cantos arredondados e o foco tem contorno.
- O arranque usa o recurso oficial do launcher, 88 dp como dimensão de referência na saída, o nome e «from Intellectus» em texto. Antes da API 31 usa a janela existente. No Android 12 ou posterior a dimensão inicial pertence ao sistema. A saída animada depende das preferências do sistema.
- Início e Ficheiros partilham cartões, miniaturas demonstrativas, menu e três modos. O cabeçalho da raiz omite o título redundante. A indicação de simulação mantém-se no armazenamento.
- Pesquisa integrada em Início, Ficheiros e Definições. Sugestões por prefixo, resultados sem distinção de acentos ou caixa, histórico local de até 20 termos por campo, só após submissão ou escolha. Remoção individual ou por campo.
- A camada de Criar termina no topo da barra, para evitar que uma janela modal tape o botão original. A pega permite arrastar. O botão roda com a posição do painel. A folha A4 é branca e o nome inicial fica seleccionado. Importar tem ícones e a navegação de retorno usa uma divisa.
- Apenas em Debug, o sino oferece um exemplo alternável.

## Evidência de 16 de Dezembro de 2026

A conferência estática validou 99 XML, referências a recursos, 449 IDs e a preservação dos testes anteriores. O inventário passou de 49 para 56 testes JVM e de 39 para 42 instrumentados. Verificou-se a ausência de alterações no manifesto, versões, Gradle, JNI, C++ e recursos do launcher. O contraste calculado do texto de aviso em superfícies de referência foi de pelo menos 4,94 para 1. A composição efectiva no telefone continua por verificar.

O wrapper Linux foi invocado com bash por não ter bit de execução. A compilação inicial e final e a tentativa instrumentada pararam antes das tarefas. Gradle 9.3.1 ausente da cache e rede inacessível para obter a distribuição. Sem adb ou USB do A06. Nenhum resultado de execução, Lint, APK, medição ou captura real disponível. Pendente avaliar a primeira composição, o arranque a frio e a quente, teclado, rotação, contraste e fluidez no dispositivo.

## O que deves experimentar na aplicação

1. Abre a aplicação a frio e volta a ela. Observa tamanho, nitidez e continuidade da marca. Alterna o tema do sistema e compara cartões e painéis logo na primeira abertura.
2. Em Recentes e Ficheiros, toca em Ver como e compara Lista, Grelha e Detalhes. Observa Recibo.pdf, Fotografia.jpg e o nome comprido de Notas.
3. Pesquisa «rec», escolhe Recibo e limpa o campo. Experimenta reutilizar e remover o termo. Desloca os resultados com o campo no topo. Em Ficheiros pesquisa «relatorio» em Documentos e nas Definições procura «aparencia».
4. No sino toca em Alternar exemplo. Compara a legibilidade do estado vazio com a mensagem de revisão.
5. No botão central arrasta a pega devagar. Avalia a relação entre rotação e movimento. Experimenta Importar e depois Documento vazio. Escreve «Aula» imediatamente e avalia a proporção da folha e o espaço com teclado.
6. Em Ficheiros percorre Todos, PDF e Imagem. Volta a Todos e desce ao armazenamento. Compara Simular pouco espaço e Repor espaço normal.

Comentários livres, imagens ou vídeo são suficientes. Aprovação da 02-J pendente. A etapa B exige integração de A e autorização própria.
