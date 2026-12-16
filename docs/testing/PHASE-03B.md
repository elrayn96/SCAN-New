# 03-B — Limites do documento, perspectiva e lote

Base 81679597c8a483f0ff4e4813c0660f159e912ee4, integração autorizada do PR #11. O titular confirmou disparo manual pelo ecrã e volume e funcionamento do zoom na 03-A. A branch experimental feat/mvp continua em afeb22eb6034c5bce4bc17ad533410da5bc2ff6e.

## Implementação

O ícone de arranque deixou de incluir lettering. O nome e o rodapé são elementos separados na transição de saída. A máscara nativa depende do sistema. O sino usa contador apenas com alertas por ler, borda e estado acessível. Os exemplos continuam locais. Importar, armazenamento, legendas por pressão longa, flash, som, foco, exposição e escala temporária de zoom foram revistos.

A saída de uma sessão com páginas oferece cancelar, descartar ou guardar um rascunho privado retomado em Scanear. Existe apenas uma sessão local. Sem exportação nesta etapa.

CameraX partilha o enquadramento entre visor, análise e captura. O detector C++ trabalha sobre luminância reduzida, gradientes, componentes conexas, convexidade e suporte das arestas. O contorno é suavizado. A fotografia orientada é analisada de novo, sem reutilizar cegamente as coordenadas do visor. Se a combinação de fluxos falhar, tenta-se manter a captura manual. A estabilidade durante 700 ms, o contraste das arestas e a luz são estimativas, sem garantia de foco óptico. A comparação de amostras reduz disparos repetidos, mas pode confundir páginas semelhantes ou alterações de luz.

A revisão oferece ajuste de cantos e arestas, lupa, eliminação confirmada, rotação, espelho, desfazer e refazer. O último ajuste é persistido por página. O histórico completo mantém-se em memória. A homografia volta à fotografia original com descodificação reduzida até 4096 píxeis e saída limitada a cerca de 10 MP. Rever e editar mostra o resultado da transformação. As ferramentas de filtros e organização pertencem à próxima etapa.

## Evidência

- O programa nativo em app/src/test/cpp/document_test.cpp passou 15 cenários com g++ C++17 e UBSan. Inclui fundos claros e escuros, gradiente de sombra, inclinação, imagem uniforme, círculo e ponteiro nulo.
- 117 XML e referências conferidos, 449 IDs preservados. Inventário de 69 testes JVM e 46 instrumentados.
- O wrapper parou antes das tarefas de compilação, Lint e testes. Distribuição Gradle 9.3.1 ausente da cache e rede inacessível. Sem jni.h no compilador anfitrião, sem ADB ou USB do Galaxy A06. Não há APK, captura, medição de latência ou aprovação visual desta entrega.

## O que deves experimentar na aplicação

1. Abre a frio e compara a nitidez do símbolo. No sino alterna os exemplos, toca na linha destacada e observa o contador. Compara Importar e o aviso de pouco espaço nos dois temas.
2. Em Scanear, pressiona os ícones, experimenta flash e som, toca no papel para focar e amplia com dois dedos. Observa a escala, o limite e a resolução.
3. Fotografa uma folha inclinada em mesa escura e branca. Observa o contorno antes da captura. Arrasta cantos e arestas e compara a lupa, o recorte total e Rever e editar. Vê se as margens e letras ficaram intactas.
4. Usa a miniatura com o sinal de adição. Na segunda fotografia escolhe Digitalizar todas e capta mais páginas. Toca no contador e compara ordem e nitidez. Experimenta desfazer, refazer e eliminar apenas uma página de ensaio.
5. No temporizador escolhe captura automática e observa o tempo até ao disparo. Experimenta a mesma folha imóvel e depois outra página. Desliga a opção para voltar à captura manual.
6. Fecha com X e guarda o rascunho. Volta a Scanear e avalia a retoma. Apenas numa sessão descartável experimenta rejeitar o convite pelo X na segunda captura.

Aguardar avaliação do titular. Sem integração da 03-B ou início da etapa D.
