# F12 — Anotações e assinaturas

## Evidência externa

Acrobat Android documenta assinatura visual; Foxit Mobile é referência de edição. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S049 · Sign documents — Acrobat for Android Help](https://www.adobe.com/devnet-docs/acrobat/android/en/signing.html) · [S039 · Foxit PDF Editor Mobile 2025.5: Organize PDF Pages](https://help.foxit.com/manuals/pdf-editor/mobile/en_us/2025.5.0/Organize_PDF_Pages.html)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Leitor inicia o percurso de anotações e assinaturas a partir da interface indicada. |
| Sequência e resultados | Leitor → Anotar → ferramenta → editar objecto → Guardar; Segurança do PDF → Assinar com certificado. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Ferramentas em baixo; propriedades em painel; assinatura visual e certificado com rótulos próprios; pré-validar impacto sobre assinaturas existentes |
| Alternativas, interrupção, cancelamento e erros | Cancelar deixa revisão anterior; certificado inválido ou sem chave privada bloqueia assinatura; preservar cópia anterior |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | P12/PFX, geração própria, cadeia, integridade, confiança e revogação são casos separados; testar ficheiro alterado após assinatura |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f12-01"></a>

- **F12-01** Inserção de texto.

<a id="f12-02"></a>

- **F12-02** Desenho livre.

<a id="f12-03"></a>

- **F12-03** Realce.

<a id="f12-04"></a>

- **F12-04** Linhas.

<a id="f12-05"></a>

- **F12-05** Setas.

<a id="f12-06"></a>

- **F12-06** Rectângulos.

<a id="f12-07"></a>

- **F12-07** Círculos.

<a id="f12-08"></a>

- **F12-08** Alteração de cor.

<a id="f12-09"></a>

- **F12-09** Espessura.

<a id="f12-10"></a>

- **F12-10** Opacidade.

<a id="f12-11"></a>

- **F12-11** Tamanho.

<a id="f12-12"></a>

- **F12-12** Movimentação.

<a id="f12-13"></a>

- **F12-13** Redimensionamento.

<a id="f12-14"></a>

- **F12-14** Rotação.

<a id="f12-15"></a>

- **F12-15** Eliminação.

<a id="f12-16"></a>

- **F12-16** Criação de assinatura manuscrita.

<a id="f12-17"></a>

- **F12-17** Importação de assinatura a partir de imagem.

<a id="f12-18"></a>

- **F12-18** Remoção do fundo da assinatura.

<a id="f12-19"></a>

- **F12-19** Conservação de assinaturas reutilizáveis.

<a id="f12-20"></a>

- **F12-20** Importação de certificados P12/PFX.

<a id="f12-21"></a>

- **F12-21** Criação de certificados próprios.

<a id="f12-22"></a>

- **F12-22** Assinatura digital criptográfica.

<a id="f12-23"></a>

- **F12-23** Validação de assinaturas.

<a id="f12-24"></a>

- **F12-24** Avisos sobre invalidação de assinaturas existentes.
