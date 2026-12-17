# Sistema de Controle de Estoque

Projeto final da matéria de Desenvolvimento de Sistemas (3º módulo): sistema web de controle de estoque com **Spring Boot + MySQL**.

- Login e cadastro de usuários (senha com BCrypt)
- Categorias, produtos (com pesquisa por nome) e movimentações de entrada/saída com `@Transactional`
- Histórico de movimentações
- Telas em HTML, CSS e JavaScript

## Como executar

Pré-requisitos: **Java 17+** e **MySQL 8.0.16+** (não precisa instalar o Maven).

1. Execute o script `database/estoque_db.sql` no MySQL (Workbench ou `mysql -u root -p < database/estoque_db.sql`).
2. Defina a senha do MySQL na variável de ambiente `DB_PASSWORD` (e `DB_USER`, se o usuário não for `root`):

   | Sistema | Comando |
   |---|---|
   | Windows (PowerShell) | `$env:DB_PASSWORD="minhasenha"` |
   | Windows (CMD) | `set DB_PASSWORD=minhasenha` |
   | Linux / macOS | `export DB_PASSWORD=minhasenha` |

   A senha **não** fica no código: o `application.properties` apenas lê `${DB_PASSWORD}`.
3. No **mesmo terminal**, rode:
   - Windows: `mvnw.cmd spring-boot:run`
   - Linux / macOS: `./mvnw spring-boot:run`
4. Acesse http://localhost:8080 e crie sua conta em **Cadastre-se**.

Passo a passo completo, uso em IDE e solução de problemas: [`docs/INSTRUCOES_DE_EXECUCAO.md`](docs/INSTRUCOES_DE_EXECUCAO.md).

## Testes

| Tipo | Comando |
|---|---|
| Unitários (sem banco) | `./mvnw test` |
| Integração (precisa do MySQL) | `./mvnw test -Dteste.integracao=true` |
| Ponta a ponta pela API (aplicação no ar) | `bash scripts/teste-ponta-a-ponta.sh` |

## Andamento

- [x] Etapa 1: banco, model e repository
- [x] Etapa 2: login, logout e cadastro de usuários
- [x] Etapa 3: categorias
- [x] Etapa 4: produtos
- [x] Etapa 5: movimentações
- [x] Etapa 6: histórico
- [x] Etapa 7: interface (HTML, CSS e JS)
- [x] Etapa 8: entrega (modelo lógico, `ddl-auto=validate`, documentação)

## Documentação

| Documento | Conteúdo |
|---|---|
| [`docs/DOCUMENTACAO_DO_TRABALHO.md`](docs/DOCUMENTACAO_DO_TRABALHO.md) | Requisitos, modelagem, arquitetura, API, regras, testes e decisões |
| [`docs/INSTRUCOES_DE_EXECUCAO.md`](docs/INSTRUCOES_DE_EXECUCAO.md) | Configuração e execução passo a passo |
| [`docs/img/modelo-logico.png`](docs/img/modelo-logico.png) | Modelo lógico do banco |
| [`docs/PLANEJAMENTO.md`](docs/PLANEJAMENTO.md) | Planejamento das etapas |
| [`database/estoque_db.sql`](database/estoque_db.sql) | Script do banco |
