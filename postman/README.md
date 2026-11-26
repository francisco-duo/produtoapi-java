# Testes das consultas no Postman

## Importar
1. No Postman: **Import** → selecione `produtoapi-consultas.postman_collection.json`.
2. A variável `baseUrl` já vem como `http://127.0.0.1:8080` (edite na aba *Variables* da coleção se precisar).

## Rodar
1. Suba o banco (`docker compose up -d`) e a aplicação.
2. Execute a pasta **0 - Preparação**: ela cria uma categoria com nome único e dois produtos,
   e guarda `categoriaId` e `categoriaNome` nas variáveis da coleção.
3. Execute as demais pastas (ou a coleção inteira pelo **Runner**).

## Endpoints das consultas

| Consulta do repository              | Tipo     | Endpoint                                              |
|-------------------------------------|----------|-------------------------------------------------------|
| `findByNomeContainingIgnoreCase`    | Derivada | `GET /api/produtos/buscar?nome=`                      |
| `findByCategoriaId`                 | Derivada | `GET /api/produtos/categoria/{categoriaId}`           |
| `findByPrecoBetween`                | Derivada | `GET /api/produtos/preco?minimo=&maximo=`             |
| `findByQuantidadeGreaterThan`       | Derivada | `GET /api/produtos/quantidade?quantidade=`            |
| `buscarProdutosMaisCarosQue`        | JPQL     | `GET /api/produtos/mais-caros?preco=`                 |
| `buscarPorCategoriaComQuery`        | JPQL     | `GET /api/produtos/categoria/{categoriaId}/query`     |
| `calcularValorTotalEstoque`         | JPQL     | `GET /api/produtos/estoque/valor-total`               |
| `buscarProdutosComEstoqueBaixo`     | Nativa   | `GET /api/produtos/estoque/baixo?quantidade=`         |
| `buscarProdutosPorNomeCategoria`    | Nativa   | `GET /api/produtos/categoria/nome?nome=`              |
| `calcularValorEstoquePorCategoria`  | Nativa   | `GET /api/produtos/estoque/valor-por-categoria`       |
