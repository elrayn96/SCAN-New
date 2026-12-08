# F22 — Actualizações

## Evidência externa

Obtainium é referência de distribuição; Android documenta PackageInstaller; GitHub documenta assets. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S045 · Obtainium | F-Droid - Free and Open Source Android App Repository](https://f-droid.org/en/packages/dev.imranr.obtainium.fdroid/) · [S091 · PackageInstaller  |  API reference  |  Android Developers](https://developer.android.com/reference/kotlin/android/content/pm/PackageInstaller.html) · [S094 · REST API endpoints for release assets - GitHub Docs](https://docs.github.com/en/rest/releases/assets)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Definições inicia o percurso de actualizações a partir da interface indicada. |
| Sequência e resultados | Definições → Actualizações → ver versões/notas/tamanho → transferir → verificar → instalador Android → reabrir. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Chip de versão; painel de download com bytes, velocidade e ETA aproximada; verificar no arranque e janela diária sem prometer hora exacta |
| Alternativas, interrupção, cancelamento e erros | Persistir bloqueio obrigatório detectado; permitir reabrir detalhes e repetir transferência offline quando possível; mostrar falhas accionáveis e manter rascunhos |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Testar Range/206, ETag, fallback para fluxo único, hash, assinatura, espaço, permissão da origem, interrupção e pacote errado |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f22-01"></a>

- **F22-01** Verificação ao iniciar a aplicação.

<a id="f22-02"></a>

- **F22-02** Verificação periódica a cada 24 horas, quando permitida pelo Android.

<a id="f22-03"></a>

- **F22-03** Actualizações opcionais.

<a id="f22-04"></a>

- **F22-04** Actualizações obrigatórias definidas remotamente.

<a id="f22-05"></a>

- **F22-05** Bloqueio da aplicação após detectar uma actualização obrigatória.

<a id="f22-06"></a>

- **F22-06** Persistência do bloqueio quando a ligação é perdida.

<a id="f22-07"></a>

- **F22-07** Apresentação da versão instalada.

<a id="f22-08"></a>

- **F22-08** Apresentação da versão disponível.

<a id="f22-09"></a>

- **F22-09** Notas de lançamento.

<a id="f22-10"></a>

- **F22-10** Tamanho do APK.

<a id="f22-11"></a>

- **F22-11** Download paralelo por segmentos.

<a id="f22-12"></a>

- **F22-12** Progresso global.

<a id="f22-13"></a>

- **F22-13** Velocidade de transferência.

<a id="f22-14"></a>

- **F22-14** Tempo restante estimado.

<a id="f22-15"></a>

- **F22-15** Pausa.

<a id="f22-16"></a>

- **F22-16** Retomada.

<a id="f22-17"></a>

- **F22-17** Reconstrução do ficheiro.

<a id="f22-18"></a>

- **F22-18** Verificação de integridade.

<a id="f22-19"></a>

- **F22-19** Verificação da assinatura.

<a id="f22-20"></a>

- **F22-20** Permissão de instalação.

<a id="f22-21"></a>

- **F22-21** Instalação através dos mecanismos oficiais do Android.

  **Confirmada por documentação oficial.** API de instalação documentada pelo Android; fluxo SCAN segue por validar. [S091 · PackageInstaller  |  API reference  |  Android Developers](https://developer.android.com/reference/kotlin/android/content/pm/PackageInstaller.html)

<a id="f22-22"></a>

- **F22-22** Tratamento de falhas.

<a id="f22-23"></a>

- **F22-23** Reabertura após instalação.

<a id="f22-24"></a>

- **F22-24** Investigar gestores de downloads e aplicações Android que implementem mecanismos próprios de actualização.

<a id="f22-25"></a>

- **F22-25** Repositório privado de desenvolvimento.

<a id="f22-26"></a>

- **F22-26** Repositório público de distribuição.

<a id="f22-27"></a>

- **F22-27** Documentar os riscos do bloqueio obrigatório, especialmente quando o utilizador perde a ligação ou a actualização apresenta problemas.
