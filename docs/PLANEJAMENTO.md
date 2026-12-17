# Planejamento – Sistema de Controle de Estoque (Spring Boot)

## Do projeto anterior (JDBC) para o Spring Boot com JPA

| Projeto anterior | Neste projeto |
|---|---|
| `conexao/Conexao.java` | `application.properties` (`spring.datasource.*`) |
| `DAO/EquipamentoDAO.java` | `repository/*Repository` (`JpaRepository`, o Spring gera o SQL) |
| `model` com getters/setters à mão | `model` com Lombok + anotações JPA |
| `setAutoCommit/commit/rollback` | `@Transactional` nos services |
| `controller` + `view` (Swing) | `service` (regras) + `controller` (HTTP) + HTML/CSS/JS em `static` |

## Arquitetura (pacotes em `br.com.estoque`)

    model       -> Usuario, Categoria, Produto, Movimentacao, TipoMovimentacao
    repository  -> interfaces JpaRepository (acesso ao MySQL)
    service     -> regras de negócio e transações
    controller  -> endpoints REST/páginas
    config      -> SecurityConfig (BCrypt, login, logout)
    resources/static -> HTML, CSS e JS

## Etapas

| # | Etapa | Entrega | Critérios cobertos |
|---|---|---|---|
| 1 | Base (feita) | pom, application.properties, script SQL, model, repository | Modelagem, camadas, conexão/persistência |
| 2 | Segurança e usuários (feita) | SecurityConfig, UsuarioDetailsService, UsuarioService/Controller, GlobalExceptionHandler, telas login, cadastro e principal | RF01, RF02 |
| 3 | Categorias (feita) | CategoriaService/Controller, bloqueio de exclusão com produtos | RF03 |
| 4 | Produtos (feita) | ProdutoService/Controller, usuário logado automático, pesquisa por nome | RF04, RF05 |
| 5 | Movimentações (feita) | `@Transactional`, entrada/saída, bloqueio de saída > estoque | RF06 |
| 6 | Histórico (feita) | listagem de movimentações | RF07 |
| 7 | Interface (feita) | login, cadastro, principal, produtos, categorias, movimentações, histórico | Interface |
| 8 | Entrega (feita) | modelo lógico (imagem), script SQL, instruções de execução, documentação, ZIP | Entrega |

## Decisões
- Banco: `estoque_db`, script em `database/estoque_db.sql`.
- Dados do banco só no `application.properties`.
- `ddl-auto=validate` na versão final (o Hibernate só confere o banco; `update` fica restrito ao desenvolvimento).
- Tipo da movimentação gravado como texto (`ENTRADA`/`SAIDA`).
- Chaves estrangeiras com `ON DELETE RESTRICT`.
- Saída de estoque: lock pessimista (`buscarParaAtualizarEstoque`) dentro do `@Transactional` do service.

## Como testar esta etapa
1. Rodar `database/estoque_db.sql` no MySQL Workbench.
2. Definir as variáveis de ambiente `DB_USER` (padrão `root`) e `DB_PASSWORD`.
3. Rodar `EstoqueApplication`. Se subir sem erro e mostrar o `Hibernate` mapeando as 4 tabelas, a conexão e o mapeamento estão corretos.
4. Com o Spring Security ativo, qualquer página pede login até a etapa 2.
