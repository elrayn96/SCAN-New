# Avaliação comparativa

Estimativas de design, não medições. Escala ordinal de 1 a 5 com 5 favorável, incluindo implementação (5 = menor esforço). Usar 3 quando a alternativa é viável com compromisso. Contagem de interacções usa 5 para até dois gestos no percurso curto, 3 para três ou quatro, 1 para cinco ou mais. As pontuações assumem Android em retrato, ecrã pequeno, componente bem implementado e função equivalente.

| Decisão / variante | Aprender | Velocidade | Interacções | Acessibilidade | Uma mão | Clareza | Prevenir erro | Recuperar | Consistência | Desempenho | Implementação | Poucos recursos |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Criar · painel inferior com lista | 5 | 5 | 5 | 5 | 5 | 5 | 4 | 5 | 5 | 5 | 4 | 5 |
| Criar · ecrã de grelha | 4 | 4 | 5 | 4 | 3 | 4 | 4 | 5 | 4 | 4 | 4 | 4 |
| Criar · menu radial | 2 | 3 | 5 | 2 | 3 | 2 | 2 | 4 | 2 | 4 | 2 | 4 |
| Captura · confirmar cada página (lote de 3) | 5 | 2 | 1 | 4 | 4 | 5 | 5 | 5 | 5 | 3 | 4 | 4 |
| Captura · contínuo com revisão final (lote de 3 após activação) | 4 | 5 | 4 | 4 | 5 | 4 | 3 | 4 | 4 | 4 | 3 | 4 |
| Reordenar uma página · arrastar | 4 | 5 | 5 | 2 | 3 | 4 | 3 | 4 | 4 | 4 | 3 | 4 |
| Reordenar uma página · mover para posição | 4 | 3 | 3 | 5 | 4 | 5 | 4 | 4 | 4 | 5 | 4 | 5 |

- Painel e grelha ambos usam dois toques. A lista mantém cinco alvos estáveis perto da zona inferior e leitura linear. A grelha tem vantagem de espaço em tablet, com maior dispersão em telefone. O radial exige descobrir posições e um percurso de foco específico.
- Confirmação individual consome pelo menos três disparos e três confirmações para três páginas. O contínuo automático pode reduzir o percurso a enquadramento e revisão, mas um erro de contorno demora mais a descobrir. A escolha após segunda confirmação conserva as duas alternativas.
- Arrastar é rápido em documentos curtos e exige apontamento sustentado. Mover para posição acrescenta passos e permite trabalhar com teclas, leitor de ecrã e documentos longos. Usar as duas acções com o mesmo resultado e histórico.
- A escala não foi ponderada nem calibrada em hardware. Comparações adicionais para filtros, retenção, segurança, exportação e actualização aguardam protótipo e verificação nativa.
