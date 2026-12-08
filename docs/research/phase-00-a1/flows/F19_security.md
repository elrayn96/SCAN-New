# F19 — Segurança

## Evidência externa

Bitwarden documenta desbloqueio biométrico e opções de app. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S054 · Unlock with Biometrics | Bitwarden](https://bitwarden.com/help/biometrics/)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Definições inicia o percurso de segurança a partir da interface indicada. |
| Sequência e resultados | Definições → Segurança → escolher escopo → autenticar → confirmar recuperação; item protegido → desbloquear. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Prompt nativo para biometria/credencial onde disponível; gestão de palavra-passe de recuperação distinta; exportar backup antes de desinstalar |
| Alternativas, interrupção, cancelamento e erros | Recusa mantém estado anterior; PDF externo depende de credencial legítima; sem bloqueio inicial por inactividade |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Validar encriptação, rotação de credencial, metadados e protecção de captura por janela; rever versões/cópias |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f19-01"></a>

- **F19-01** Protecção da aplicação.

<a id="f19-02"></a>

- **F19-02** Protecção individual de documentos.

<a id="f19-03"></a>

- **F19-03** Protecção de pastas.

<a id="f19-04"></a>

- **F19-04** Autenticação biométrica nativa.

<a id="f19-05"></a>

- **F19-05** Credenciais do dispositivo.

<a id="f19-06"></a>

- **F19-06** Palavra-passe de recuperação independente.

<a id="f19-07"></a>

- **F19-07** Redefinição de palavras-passe de documentos próprios.

<a id="f19-08"></a>

- **F19-08** Encriptação efectiva.

<a id="f19-09"></a>

- **F19-09** Protecção contra capturas de ecrã em documentos marcados.

<a id="f19-10"></a>

- **F19-10** Recuperação autorizada.

<a id="f19-11"></a>

- **F19-11** Avisos de perda de credenciais.

<a id="f19-12"></a>

- **F19-12** Preparação para desinstalação.

<a id="f19-13"></a>

- **F19-13** Preservação de documentos, etiquetas, favoritos, categorias, definições e versões.

<a id="f19-14"></a>

- **F19-14** Não implementar bloqueio automático por inactividade como requisito inicial.

<a id="f19-15"></a>

- **F19-15** Distinguir protecção visual, controlo de acesso e encriptação criptográfica.

<a id="f19-16"></a>

- **F19-16** Não assumir que a autenticação do Android permite desencriptar PDFs externos cuja palavra-passe seja desconhecida.
