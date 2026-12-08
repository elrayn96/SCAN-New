# F21 — Comunidade e avaliações

## Evidência externa

Stack Overflow e redes são referências de padrões a aprofundar; TikTok documenta rascunho. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S076 · ](https://support.tiktok.com/en/using-tiktok/creating-videos/editing-posting-and-deleting?invalid_lang=ru) · [S025 · How to search WhatsApp | WhatsApp Help Center](https://faq.whatsapp.com/1131773267485499/?cms_platform=web&query=PT.+GUNUNG+PERMATA+%28TIDAK+ADA+WHATSAPP%29)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Ajuda inicia o percurso de comunidade e avaliações a partir da interface indicada. |
| Sequência e resultados | Ajuda → Comunidade → consultar ou pesquisar → autenticar ao contribuir; Avaliar → estrelas → enviar. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Consulta pública; autenticação contextual; anonimato visível na composição; diagnóstico em acesso reservado; avaliar de modo discreto fora de operações críticas |
| Alternativas, interrupção, cancelamento e erros | Avaliação offline vai para fila, edição idempotente; máximo dois convites por semana até avaliação; conta com desactivar, recuperar ou eliminar |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Validar moderação, estados offline, abuso de votos, privacidade e retenção; explicar anonimato público |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f21-01"></a>

- **F21-01** Consulta pública sem autenticação.

<a id="f21-02"></a>

- **F21-02** Criação de conta.

<a id="f21-03"></a>

- **F21-03** Login com Google.

<a id="f21-04"></a>

- **F21-04** Login com e-mail.

<a id="f21-05"></a>

- **F21-05** Publicação de perguntas.

<a id="f21-06"></a>

- **F21-06** Respostas.

<a id="f21-07"></a>

- **F21-07** Votos.

<a id="f21-08"></a>

- **F21-08** Denúncias.

<a id="f21-09"></a>

- **F21-09** Publicação anónima perante outros utilizadores.

<a id="f21-10"></a>

- **F21-10** Edição e eliminação de publicações.

<a id="f21-11"></a>

- **F21-11** Notificações de respostas.

<a id="f21-12"></a>

- **F21-12** Pesquisa.

<a id="f21-13"></a>

- **F21-13** Avaliação de uma a cinco estrelas.

<a id="f21-14"></a>

- **F21-14** Nome opcional.

<a id="f21-15"></a>

- **F21-15** Comentário opcional.

<a id="f21-16"></a>

- **F21-16** Sugestões.

<a id="f21-17"></a>

- **F21-17** Avaliação offline.

<a id="f21-18"></a>

- **F21-18** Sincronização posterior.

<a id="f21-19"></a>

- **F21-19** Edição de avaliação existente.

<a id="f21-20"></a>

- **F21-20** Pedido de avaliação até duas vezes por semana enquanto não existir uma avaliação.

<a id="f21-21"></a>

- **F21-21** Não interromper operações importantes com pedidos de avaliação.

<a id="f21-22"></a>

- **F21-22** Investigar também desactivação, recuperação e eliminação de contas, com informação transparente sobre a conservação dos dados.

<a id="f21-23"></a>

- **F21-23** As estatísticas e os diagnósticos técnicos destinam-se à equipa de desenvolvimento, não a um painel público.
