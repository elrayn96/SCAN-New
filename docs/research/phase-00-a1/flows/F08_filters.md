# F08 — Filtros e ajustes

## Evidência externa

Google Photos documenta pressionar original; Snapseed documenta pilha editável. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S021 · Edit your photos - Android phone & tablet - Google Photos Help](https://support.google.com/photos/answer/6128850?co=GENIE.Platform%3DAndroid&hl=en) · [S024 · Save, Share, Export - Snapseed Help](https://support.google.com/snapseed/answer/6155519?hl=en-MG)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Editor inicia o percurso de filtros e ajustes a partir da interface indicada. |
| Sequência e resultados | Editor → Filtros → escolher → ajustar intensidade → definir âmbito → Aplicar. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Faixa inferior de filtros; Ajustes num painel adjacente; botão Original acessível além da pressão prolongada |
| Alternativas, interrupção, cancelamento e erros | Aplicação a várias páginas vira uma entrada no histórico; após exportar, convite dispensável para mudar predefinição do tipo |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Prévia em baixa resolução; validar halos, sombras, contraste e distinção dos filtros sem depender da cor |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f08-01"></a>

- **F08-01** Original.

<a id="f08-02"></a>

- **F08-02** Melhoria automática.

<a id="f08-03"></a>

- **F08-03** Escala de cinzentos.

<a id="f08-04"></a>

- **F08-04** Preto e branco.

<a id="f08-05"></a>

- **F08-05** Cor melhorada.

<a id="f08-06"></a>

- **F08-06** Remoção de sombras.

<a id="f08-07"></a>

- **F08-07** Quadro branco.

<a id="f08-08"></a>

- **F08-08** Fotografia.

<a id="f08-09"></a>

- **F08-09** Brilho.

<a id="f08-10"></a>

- **F08-10** Contraste.

<a id="f08-11"></a>

- **F08-11** Saturação.

<a id="f08-12"></a>

- **F08-12** Nitidez.

<a id="f08-13"></a>

- **F08-13** Intensidade do filtro.

<a id="f08-14"></a>

- **F08-14** Miniaturas de pré-visualização.

<a id="f08-15"></a>

- **F08-15** Animação durante aplicação.

<a id="f08-16"></a>

- **F08-16** Pressionar a imagem para visualizar o original.

  **Confirmada por documentação oficial.** Google Photos Android documenta pressionar a prévia. [S021 · Edit your photos - Android phone & tablet - Google Photos Help](https://support.google.com/photos/answer/6128850?co=GENIE.Platform%3DAndroid&hl=en)

<a id="f08-17"></a>

- **F08-17** Aplicar à página actual.

<a id="f08-18"></a>

- **F08-18** Aplicar a páginas seleccionadas.

<a id="f08-19"></a>

- **F08-19** Aplicar a todas as páginas.

<a id="f08-20"></a>

- **F08-20** Repor ajustes.

<a id="f08-21"></a>

- **F08-21** Desfazer e refazer.

<a id="f08-22"></a>

- **F08-22** Definir filtros predefinidos por tipo de documento.

<a id="f08-23"></a>

- **F08-23** Quando o utilizador utilizar um filtro diferente do predefinido, investigar como apresentar, após a conclusão do documento, a opção de o tornar predefinido para aquele tipo de documento.
