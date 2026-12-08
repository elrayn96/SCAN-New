# Metodologia

1. Decompor o pedido em módulos e IDs de operação. Conservar números, limites, variantes e condições.
2. Procurar documentação Android do fornecedor, listagem assinada, código público, imagens, demonstrações e relatos. Registar região, plataforma, versão, data, plano e timestamp quando verificáveis.
3. Para uma operação, anotar ecrã inicial, posição, sequência e resultado. Contar cada toque, pressão, gesto e submissão. Medir permissões, primeira utilização e uso recorrente separadamente. Comparar o mesmo objectivo e ponto de partida.
4. Classificar cada conclusão como **Confirmada por teste prático**, **Confirmada por documentação oficial**, **Observada em imagens ou vídeos**, **Reportada por utilizadores**, **Inferida** ou **Não verificada**. Relato isolado nunca sobe para documentação ou teste. Quando a plataforma ou versão for ambígua, usar explicitamente «por confirmar».
5. Produzir um percurso proposto e critérios de aceitação. Triangular casos em que a documentação de marketing só confirma que a funcionalidade existe.
6. Repetir com aparelho de 2 GB e Android 8, aparelho com pelo menos 4 GB e Android recente. Configurar idioma pt-MZ, TalkBack, fontes ampliadas e navegação gestual ou três botões segundo a versão. Isolar Wi-Fi, dados móveis, modo avião, encerramento do processo, disco cheio e entrada externa indisponível.

Nesta sessão, pesquisa documental e visual por catálogos indexados. Sem ADB/dispositivo disponível para instalar e testar. Capturas, vídeos e relatos ainda carecem de revisão sistemática e de medições por versão.

## Plano de bancada

Criar um corpus sem dados reais com abertura de livro curvo, documento de baixo contraste, ID fictício, PDF nativo com formulários/marcadores/links, PDF protegido com credencial conhecida, documento assinado, documentos mistos, manuscritos consentidos por idioma e ficheiros que excedam a memória do aparelho. Para cada operação, guardar versão, aparelho, orientação, rede, percurso, tempos, capturas, fonte e falhas. Medir mediana e p95 das tarefas críticas e registar consumo de disco e de memória. Fazer duas passagens com cada perfil de navegação e capturar regressões de TalkBack, contraste e foco.
