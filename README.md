# projeto-final-3modulo-ds
Projeto final da matéria de Desenvolvimento de Sistemas 3º módulo: sistema web de controle de estoque (Spring Boot + MySQL).

## Como executar
1. Instale Java 17+ e MySQL 8.0.16+.
2. Execute o script `database/estoque_db.sql` no MySQL Workbench.
3. Confira usuário e senha do banco em `src/main/resources/application.properties`.
4. Rode a classe `EstoqueApplication` (ou `./mvnw spring-boot:run`).
5. Acesse http://localhost:8080 e crie sua conta em **Cadastre-se**.

## Andamento
- [x] Etapa 1: banco, model e repository
- [x] Etapa 2: login, logout e cadastro de usuários
- [ ] Etapa 3: categorias
- [ ] Etapa 4: produtos
- [ ] Etapa 5: movimentações
- [ ] Etapa 6: histórico
