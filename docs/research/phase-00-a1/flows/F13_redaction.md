# F13 — Desfoque e censura permanente

## Evidência externa

Adobe documenta remoção de dados sensíveis em Acrobat; transferência conceptual para Android. Fontes consultadas em 8 de Dezembro de 2026. As referências são Android quando a própria fonte o indica. Versões só são conhecidas quando indicadas na fonte. O inventário distingue Android, Windows e materiais multimodais. Esta síntese tem confiança documental moderada no comportamento descrito e baixa nas variantes, gestos e casos de falha.

[S050 · Remove Sensitive Information | Adobe Acrobat](https://experienceleague.adobe.com/en/docs/document-cloud-learn/acrobat-learning/advanced-tasks/protect/redact)

## Proposta para a SCAN - New

| Campo | Proposta |
|---|---|
| Objectivo, ecrã inicial e entrada | Editar inicia o percurso de desfoque e censura permanente a partir da interface indicada. |
| Sequência e resultados | Editar → Censura permanente → marcar → rever → confirmar → verificar cópia. Cada passo deixa o resultado indicado disponível para a etapa seguinte. |
| Localização e hierarquia | Ferramentas distintas para Desfoque visual e Censura permanente; cor e zonas com resumo antes da confirmação |
| Alternativas, interrupção, cancelamento e erros | Voltar antes de confirmar mantém marcações editáveis; falha na verificação impede disponibilizar a cópia como segura |
| Voltar | Fechar o painel mais recente e devolver foco ao controlo de origem. Se houver alterações recuperáveis, conservar o rascunho e voltar ao ecrã anterior. Aplicar a excepção específica acima quando indicada. |
| Offline e permissões | Preservar o estado local. Pedir concessões Android apenas para a acção que as exige. Rede é indispensável para enviar à comunidade ou obter actualização/modelo que ainda não esteja instalado. Acesso a ficheiros externos depende do fornecedor escolhido. |
| Interacções, gestos e feedback | Contar separadamente toques, gestos, permissões e passos por página. Este percurso é conceptual. Os gestos específicos estão na disposição acima. Dar feedback visual e semântico; som e vibração opcionais quando aplicáveis. |
| Acessibilidade e recuperação | Manter rótulos TalkBack, alvos de 48 dp como referência de design e alternativa ao gesto. Anunciar mudanças de estado e restaurar foco no retorno. |
| Vantagem e contrapartida | O controlo primário ganha acesso directo e as opções secundárias ficam agrupadas. As opções agrupadas custam um toque adicional e precisam de rótulos localizáveis. |
| Questões pendentes e aceitação | Testar texto OCR, objectos vectoriais, camadas, anexos, incremental saves, metadados e reabertura independente |
| Confiança da proposta | Inferida. Confirmar ergonomia, viabilidade e estados num protótipo local e em Android 8 com 2 GB. |

## Operações a validar individualmente

Cada ID aponta para um requisito. As entradas com evidência específica estão anotadas. As restantes mantêm lacuna de verificação individual.

<a id="f13-01"></a>

- **F13-01** Desfoque visual.

<a id="f13-02"></a>

- **F13-02** Ajuste da intensidade.

<a id="f13-03"></a>

- **F13-03** Selecção da área.

<a id="f13-04"></a>

- **F13-04** Censura permanente.

<a id="f13-05"></a>

- **F13-05** Escolha da cor da censura.

<a id="f13-06"></a>

- **F13-06** Confirmação de operações irreversíveis.

<a id="f13-07"></a>

- **F13-07** Remoção efectiva de informação subjacente.

<a id="f13-08"></a>

- **F13-08** Remoção de texto OCR nas áreas censuradas.

<a id="f13-09"></a>

- **F13-09** Verificação do resultado final.

<a id="f13-10"></a>

- **F13-10** A interface deverá explicar claramente que desfoque visual não equivale necessariamente à eliminação segura da informação.
