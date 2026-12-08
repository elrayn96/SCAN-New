# Tecnologia da interface

| Abordagem | Mérito | Custo e verificação |
|---|---|---|
| XML Views + RecyclerView + AndroidX | Lista e grelha virtualizadas, integração directa com PreviewView, base conservadora | Mais código de binding e estados. Medir cold start, tamanho e alocações |
| Compose + Navigation | UI declarativa, temas dinâmicos e animação consistentes | Medir dependências, recomposição e scroll em release; evitar imagens grandes em estados |
| Híbrida com Custom View | Canvas especializado para crop, zoom e sobreposições; restante UI reutiliza componentes | Exige semântica acessível e testes de foco e gestos; limitar mistura a fronteiras claras |

Proposta inicial Views/RecyclerView com Custom View para editor e sobreposições, Material apenas quando o custo medido couber. Tema claro, escuro e automático com acento configurável via tokens, tipografia do sistema, estados persistidos e animação compatível com definição do sistema. Nav inferior flutuante e menus expansíveis acessíveis por TalkBack, transição de foco e teclado. Bottom sheets com estado de expansão restaurado. POC-12 compara variantes equivalentes com mesmos activos, e mede startup, PSS, percentil de frames lentos, APK e scroll com milhares de miniaturas. Compose permanece candidato se os resultados sustentarem a escolha.
