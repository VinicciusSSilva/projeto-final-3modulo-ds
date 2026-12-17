# Instruções de Configuração e Execução

**Sistema de Controle de Estoque** · Spring Boot + MySQL

Este documento ensina, passo a passo, como colocar o sistema para funcionar em uma máquina nova.

## 1. O que precisa estar instalado

| Item | Versão | Observação |
|---|---|---|
| Java (JDK) | 17 ou superior | Confira com `java -version` |
| MySQL Server | **8.0.16 ou superior** | Versões anteriores ignoram as regras `CHECK` do banco |
| MySQL Workbench | qualquer | Opcional: serve para executar o script SQL |
| Maven | não precisa | O projeto já traz o Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| Navegador | qualquer atual | Chrome, Edge ou Firefox |

## 2. Estrutura do pacote entregue

```
projeto-final-3modulo-ds/
├── database/estoque_db.sql      <- script do banco (executar PRIMEIRO)
├── docs/                        <- documentação e modelo lógico
├── scripts/teste-ponta-a-ponta.sh
├── src/                         <- código-fonte (Java + HTML/CSS/JS)
├── pom.xml  mvnw  mvnw.cmd
└── README.md
```

## 3. Passo a passo

### Passo 1 – Criar o banco de dados

O script cria o banco `estoque_db` e as 4 tabelas (`usuarios`, `categorias`, `produtos`, `movimentacoes`).

**Pelo MySQL Workbench:** `File > Open SQL Script...` > escolha `database/estoque_db.sql` > clique no raio (**Execute**).

**Pelo terminal:**

```
mysql -u root -p < database/estoque_db.sql
```

> O script usa `CREATE ... IF NOT EXISTS`, então pode ser executado mais de uma vez sem apagar dados.
> Para **recomeçar do zero**, rode antes `DROP DATABASE estoque_db;` e execute o script de novo.

### Passo 2 – Informar o usuário e a senha do MySQL

A aplicação lê o acesso ao banco das variáveis de ambiente `DB_USER` (se não existir, usa `root`) e `DB_PASSWORD` (se não existir, usa senha vazia). **Assim a senha nunca fica escrita no código.**

Defina conforme o seu sistema (troque `minhasenha` pela senha do seu MySQL):

| Sistema | Comando |
|---|---|
| Windows (PowerShell, só nesta janela) | `$env:DB_PASSWORD="minhasenha"` |
| Windows (CMD, só nesta janela) | `set DB_PASSWORD=minhasenha` |
| Windows (permanente) | `setx DB_PASSWORD "minhasenha"` e depois **feche e abra** o terminal/IDE |
| Linux / macOS | `export DB_PASSWORD=minhasenha` |

Se o seu usuário do MySQL **não** for `root`, defina também `DB_USER` do mesmo jeito.

**Dentro de uma IDE** (se for rodar por ela), cadastre as variáveis na configuração de execução:

- **IntelliJ IDEA:** `Run > Edit Configurations > Environment variables` > `DB_PASSWORD=minhasenha`
- **Eclipse / STS:** `Run > Run Configurations > Environment > New`
- **VS Code:** no `launch.json`, dentro da configuração Java, use `"env": { "DB_PASSWORD": "minhasenha" }`

### Passo 3 – Executar a aplicação

Na pasta do projeto, com a variável já definida **no mesmo terminal**:

| Sistema | Comando |
|---|---|
| Windows | `mvnw.cmd spring-boot:run` |
| Linux / macOS | `./mvnw spring-boot:run` |

Ou, pela IDE, execute a classe `br.com.estoque.EstoqueApplication`.

A primeira execução baixa as dependências (precisa de internet) e pode demorar alguns minutos. A aplicação está pronta quando o console mostrar uma linha parecida com:

```
Started EstoqueApplication in 6.5 seconds
```

Para encerrar, pressione `Ctrl + C` no terminal.

### Passo 4 – Acessar o sistema

Abra **http://localhost:8080** no navegador. Você será levado à tela de login.

### Passo 5 – Primeiro uso

1. Clique em **Cadastre-se** e crie seu usuário (login com 3 a 50 caracteres).
2. Faça o login. Você chega ao menu principal.
3. **Categorias:** crie ao menos uma (ex.: "Periféricos").
4. **Produtos:** cadastre um produto nessa categoria (o usuário responsável é preenchido sozinho).
5. **Movimentações:** registre uma entrada e uma saída.
6. **Histórico:** confira as movimentações registradas.

## 4. Roteiro de verificação (o que deve acontecer)

| Ação | Resultado esperado |
|---|---|
| Acessar uma tela sem estar logado | Redireciona para o login |
| Excluir uma categoria que tem produtos | Bloqueado, com mensagem informando que ela possui produtos |
| Registrar entrada de 5 num produto com estoque 10 | Estoque passa a 15 |
| Registrar saída de 100 nesse mesmo produto | Recusada: "Estoque insuficiente"; estoque continua 15 |
| Excluir um produto que já foi movimentado | Bloqueado, com mensagem informando que ele possui movimentações |
| Abrir o Histórico | Movimentações listadas da mais recente para a mais antiga, com usuário e data/hora |
| Clicar em **Sair** | Volta ao login e a sessão é encerrada |

## 5. Testes automatizados

| O que | Comando | Precisa de MySQL? |
|---|---|---|
| Testes unitários (regras dos services, com Mockito) | `./mvnw test` (Windows: `mvnw.cmd test`) | Não |
| Teste de integração (sobe a aplicação completa) | `./mvnw test -Dteste.integracao=true` | **Sim** (script executado e `DB_PASSWORD` definida) |
| Teste de ponta a ponta pela API | `bash scripts/teste-ponta-a-ponta.sh` | **Sim**, com a aplicação no ar |

O script de ponta a ponta usa `curl` (no Windows, rode pelo **Git Bash**), cria um usuário e registros com nome único e mostra `[OK]` ou `[FALHA]` para cada verificação. Para usar outra porta/endereço: `bash scripts/teste-ponta-a-ponta.sh http://localhost:8081`.

## 6. Problemas comuns

| Mensagem ou sintoma | Causa provável | Solução |
|---|---|---|
| `Access denied for user 'root'@'localhost'` | Senha errada ou variável `DB_PASSWORD` não definida **neste terminal** | Defina a variável de novo (Passo 2) e rode no mesmo terminal. Com `setx`, abra um terminal novo |
| `Communications link failure` / `Connection refused` | MySQL desligado ou em outra porta | Inicie o serviço MySQL; confirme a porta 3306 |
| `Unknown database 'estoque_db'` | Script SQL não foi executado | Execute `database/estoque_db.sql` (Passo 1) |
| `Schema-validation: missing table [...]` ou `wrong column type` | O banco está desatualizado em relação ao código | `DROP DATABASE estoque_db;` e execute o script atual de novo |
| `Port 8080 was already in use` | Outro programa usa a porta | Rode com `--spring.boot.run.arguments=--server.port=8081` e acesse a nova porta |
| `release version 17 not supported` | Java anterior ao 17 | Instale o JDK 17+ e confira o `JAVA_HOME` |
| `./mvnw: Permission denied` (Linux/macOS) | Arquivo sem permissão de execução | `chmod +x mvnw` |
| Dados negativos ou inválidos são aceitos no banco | MySQL anterior à 8.0.16 | Atualize para o MySQL 8.0.16 ou superior |
| Tela volta sempre para o login | Sessão expirada ou cookies bloqueados | Entre de novo e confira se o navegador aceita cookies de `localhost` |

## 7. Observações de configuração

- A aplicação roda com `spring.jpa.hibernate.ddl-auto=validate`: o Hibernate **não cria nem altera tabelas**, apenas confere se o banco bate com o código. Por isso o script SQL precisa ser executado antes.
- A porta padrão é **8080**.
- Todos os dados de conexão ficam em `src/main/resources/application.properties`; nenhuma senha é gravada nele.
