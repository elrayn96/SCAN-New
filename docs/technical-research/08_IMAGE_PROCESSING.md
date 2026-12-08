# Filtros e processamento

| Filtro | Pipeline candidato |
|---|---|
| Original | Perfil e orientação preservados, só transformações do utilizador |
| Melhoria automática / cor melhorada | Nível de fundo estimado, curvas robustas, cor com ganho limitado |
| Cinzentos / preto e branco | Luma, Otsu se uniforme, Sauvola adaptativo se sombra; Niblack como referência |
| Remoção de sombras | Campo local de iluminação em baixa resolução, divisão protegida e clipping |
| Quadro branco | Normalização do fundo, máscara de marcador e conservação de cor |
| Fotografia | Balanço de brancos moderado, ruído e nitidez com preservação de bordas |

Ajustes visíveis de brilho, contraste, saturação, nitidez e intensidade compõem uma receita parametrizada. Comparar CLAHE com equalização global e curvas percentílicas; clip limit e continuidade de tiles reduzem artefactos. Usar somas integrais ou janela deslizante para threshold adaptativo e morfologia limitada para preservar traços. Medir legibilidade OCR, alterações dos traços e diferença visual para avaliar o resultado, sem atribuir algoritmos a produtos proprietários.

Comparar Kotlin/Bitmap, C++ scalar/NEON e OpenGL ES/Vulkan, reutilizando amostras e buffers. Medir end-to-end incluindo upload/download de GPU e warm-up. Usar tiles com halo e escalonamento por linha para filtros locais; validar invariância entre execução tiled e integral. [Fontes](39_SOURCES.md#visao).
