# Geração e exportação

Produzir página a página em staging. Pré-validar espaço estimado com margem e reportar falta efectiva; trabalho usa checkpoint por página com hash, revisão, tamanho e receita. Escrita contínua de PDF exige fechamento de xref/trailer; retomar na fronteira da página a partir de artefactos intermédios, evitando anexar bytes a PDF incompleto. Alternativa por documento pequeno usa PdfDocument; PDFs importados migram via montagem de objectos. Testar um writer orientado a stream com xref final, memory bounded e cancelamento cooperativo.

Gerar A4/A5/Letter/auto com conversão 72 pt por polegada. Para ID conhecido usar dimensões físicas confirmadas, mantendo possibilidade de ajuste e composição frente/verso em A4. Preservar relação de aspecto e explicar efeitos de margens. Imagens individuais e ZIP entram no mesmo exportador, com nomes seguros e escrita de stream por entrada.

Validar ficheiro com reabertura independente, contagem, render amostral e requisitos de texto/vector. Private staging usa fsync e rename local quando suportado; provider SAF pode oferecer apenas criação/cópia. Efetuar publicação com journal, reabrir e validar conteúdo exportado antes de finalizar a base de dados e recolher fontes. Símbolos/nomes temporários e cancelamentos ficam recuperáveis e idempotentes.
