# Documentação do Trabalho

## Sistema de Controle de Estoque

| | |
|---|---|
| **Disciplina** | Desenvolvimento de Sistemas – 3º módulo (projeto final) |
| **Aluno(a)** | _______________________________ |
| **Turma / Professor(a)** | _______________________________ |
| **Data** | Dezembro de 2026 |
| **Tecnologias** | Java 17 · Spring Boot 4 · Spring Data JPA · Spring Security · MySQL 8 · HTML/CSS/JavaScript |

---

## 1. Introdução

Pequenas empresas costumam controlar o estoque em planilhas ou cadernos, o que gera erros de contagem, falta de rastreabilidade (ninguém sabe quem mexeu, nem quando) e risco de vender o que não existe. Este trabalho entrega um **sistema web de controle de estoque** que resolve esses pontos: cadastra produtos organizados por categoria, registra cada entrada e saída com responsável e horário e impede que o estoque fique negativo.

### Objetivos

- **Geral:** construir um sistema web completo (banco, regras de negócio, API e telas) para controlar o estoque de uma empresa.
- **Específicos:**
  - autenticar usuários com senha criptografada;
  - organizar produtos em categorias, protegendo os dados contra exclusões indevidas;
  - registrar entradas e saídas de forma **transacional**, garantindo a consistência do saldo;
  - manter um **histórico auditável** de todas as movimentações;
  - aplicar boas práticas de mercado: arquitetura em camadas, validação, tratamento padronizado de erros, testes automatizados e documentação.

## 2. Requisitos

### 2.1 Requisitos funcionais

| Código | Requisito | Onde está implementado |
|---|---|---|
| RF01 | Login e logout de usuários | `SecurityConfig`, `login.html` |
| RF02 | Cadastro de usuários com senha criptografada (BCrypt) | `UsuarioService`, `UsuarioController`, `cadastro.html` |
| RF03 | CRUD de categorias; **não excluir categoria que tem produtos** | `CategoriaService`, `CategoriaController`, `categorias.html` |
| RF04 | CRUD de produtos; usuário logado preenchido automaticamente | `ProdutoService`, `ProdutoController`, `produtos.html` |
| RF05 | Pesquisa de produtos por nome | `ProdutoRepository`, campo de busca em `produtos.html` |
| RF06 | Entrada e saída de estoque, com `@Transactional`; saída não pode passar do saldo | `MovimentacaoService`, `MovimentacaoController`, `movimentacoes.html` |
| RF07 | Histórico das movimentações (mais recentes primeiro) | `MovimentacaoService.historico`, `HistoricoController`, `historico.html` |

### 2.2 Requisitos não funcionais

| Qualidade | Como foi atendida |
|---|---|
| **Segurança** | Senhas com hash BCrypt (nunca voltam no JSON); todas as rotas, exceto login e cadastro, exigem sessão autenticada; API responde `401` sem login; textos do banco são escritos na tela com `textContent` (sem injeção de HTML); senha do banco fora do código (variável de ambiente) |
| **Integridade dos dados** | Chaves estrangeiras com `ON DELETE RESTRICT`; restrições `CHECK` (quantidade ≥ 0, preço ≥ 0, tipo válido); validação em duas camadas (Bean Validation e banco) |
| **Consistência / concorrência** | Transação + lock pessimista (`SELECT ... FOR UPDATE`) na movimentação, para que duas saídas simultâneas nunca deixem o estoque negativo |
| **Desempenho** | `@EntityGraph` carrega os relacionamentos num único `SELECT` (evita o problema N+1); índice em `movimentacoes.data_hora` para o histórico; `open-in-view` desligado; transações `readOnly` nas consultas |
| **Manutenibilidade** | Arquitetura em camadas, responsabilidade única por classe, Lombok para reduzir código repetitivo, comentários didáticos |
| **Testabilidade** | Regras de negócio isoladas nos services e cobertas por testes unitários sem banco |
| **Portabilidade** | Configuração por variáveis de ambiente; Maven Wrapper incluso (não exige Maven instalado) |
| **Usabilidade** | Mensagens de erro claras vindas da API; confirmação antes de excluir; botões desativados durante o envio; layout adaptável a telas menores (grade flexível e tabelas com rolagem horizontal) |

## 3. Tecnologias utilizadas

| Camada | Tecnologia | Para quê |
|---|---|---|
| Linguagem | Java 17 | Código do servidor |
| Framework | Spring Boot 4 (Web MVC) | API REST e servidor web embutido |
| Persistência | Spring Data JPA + Hibernate | Mapeamento objeto-relacional; o Spring gera o SQL |
| Segurança | Spring Security + BCrypt | Autenticação, sessão e criptografia de senha |
| Validação | Jakarta Bean Validation | `@NotBlank`, `@Size`, `@Positive`... |
| Banco | MySQL 8 (driver `mysql-connector-j`) | Armazenamento |
| Produtividade | Lombok | Getters, setters e construtores automáticos |
| Testes | JUnit 5 + Mockito | Testes unitários e de integração |
| Front-end | HTML, CSS e JavaScript puro (`fetch`) | Telas, sem dependência de framework |
| Build | Maven (com Wrapper) | Compilação, testes e execução |

## 4. Modelagem de dados

### 4.1 Modelo lógico

![Modelo lógico do banco de dados](img/modelo-logico.png)

Leitura do diagrama (notação pé-de-galinha): a barra dupla indica o lado **"um"** e o símbolo de garfo, o lado **"muitos"**.

- Uma **categoria** classifica vários **produtos**; cada produto pertence a uma única categoria.
- Um **usuário** cadastra vários **produtos**; cada produto guarda quem o cadastrou.
- Um **produto** tem várias **movimentações**; cada movimentação é de um único produto.
- Um **usuário** registra várias **movimentações**; cada movimentação guarda quem a fez.

### 4.2 Dicionário de dados

**usuarios**

| Coluna | Tipo | Regras |
|---|---|---|
| id_usuario | BIGINT | PK, auto incremento |
| nome | VARCHAR(100) | obrigatório |
| login | VARCHAR(50) | obrigatório, **único** |
| senha | VARCHAR(100) | obrigatório; guarda o hash BCrypt (60 caracteres) |

**categorias**

| Coluna | Tipo | Regras |
|---|---|---|
| id_categoria | BIGINT | PK, auto incremento |
| nome | VARCHAR(100) | obrigatório |
| descricao | VARCHAR(255) | opcional |

**produtos**

| Coluna | Tipo | Regras |
|---|---|---|
| id_produto | BIGINT | PK, auto incremento |
| nome | VARCHAR(100) | obrigatório |
| quantidade | INT | obrigatório, padrão 0, `CHECK (quantidade >= 0)` |
| preco | DECIMAL(10,2) | obrigatório, `CHECK (preco >= 0)` (a API exige preço maior que zero) |
| id_categoria | BIGINT | FK → categorias, `ON DELETE RESTRICT` |
| id_usuario | BIGINT | FK → usuarios, `ON DELETE RESTRICT` |

**movimentacoes**

| Coluna | Tipo | Regras |
|---|---|---|
| id_movimentacao | BIGINT | PK, auto incremento |
| tipo | VARCHAR(10) | `CHECK (tipo IN ('ENTRADA','SAIDA'))` |
| quantidade | INT | `CHECK (quantidade > 0)` |
| data_hora | DATETIME(6) | obrigatório; preenchido pelo sistema; **indexado** |
| id_produto | BIGINT | FK → produtos, `ON DELETE RESTRICT` |
| id_usuario | BIGINT | FK → usuarios, `ON DELETE RESTRICT` |

O script completo está em `database/estoque_db.sql`.

## 5. Arquitetura

O sistema segue o padrão em camadas. Cada camada só conversa com a vizinha, e as regras de negócio ficam concentradas no `service`:

```
Navegador (HTML + JS)
      │  fetch / JSON
      ▼
 controller   recebe a requisição HTTP, valida e devolve JSON
      │
      ▼
  service     regras de negócio e transações (@Transactional)
      │
      ▼
 repository   acesso ao banco (Spring Data JPA gera o SQL)
      │
      ▼
   MySQL
```

```
src/main/java/br/com/estoque
├── config        SecurityConfig
├── controller    Usuario, Categoria, Produto, Movimentacao, Historico, GlobalExceptionHandler
├── dto           MovimentacaoRequest
├── model         Usuario, Categoria, Produto, Movimentacao, TipoMovimentacao
├── repository    UsuarioRepository, CategoriaRepository, ProdutoRepository, MovimentacaoRepository
└── service       UsuarioService, CategoriaService, ProdutoService, MovimentacaoService, UsuarioDetailsService

src/main/resources
├── application.properties
└── static        login, cadastro, index, categorias, produtos, movimentacoes, historico (.html) · css/ · js/
```

## 6. Regras de negócio

| # | Regra | Implementação |
|---|---|---|
| 1 | O login deve ser único | `UsuarioService.cadastrar` + `UNIQUE` no banco |
| 2 | A senha nunca é guardada em texto puro | BCrypt no `UsuarioService` |
| 3 | Categoria com produtos não pode ser excluída | `CategoriaService.excluir` (resposta 409) |
| 4 | Produto com movimentações não pode ser excluído (preserva o histórico) | `ProdutoService.excluir` (resposta 409) |
| 5 | O responsável pelo produto é sempre o usuário logado; o que vier no JSON é ignorado | `ProdutoService.cadastrar` |
| 6 | A categoria do produto precisa existir | `ProdutoService` (resposta 404) |
| 7 | Alterar um produto não muda o estoque nem o responsável | `ProdutoService.atualizar` |
| 8 | O estoque só muda por movimentação | `MovimentacaoService.registrar` |
| 9 | Saída maior que o saldo é recusada e nada é gravado | `MovimentacaoService.registrar` (resposta 409) |
| 10 | Usuário e data/hora da movimentação são preenchidos pelo sistema | `MovimentacaoService` + `@PrePersist` |
| 11 | Quantidade da movimentação deve ser maior que zero | `MovimentacaoRequest` (resposta 400) |

### 6.1 Transação e concorrência na movimentação

`MovimentacaoService.registrar` é `@Transactional` e executa, **numa única transação**:

1. busca o produto com **lock pessimista** (`SELECT ... FOR UPDATE`), travando a linha até o fim da transação;
2. confere se a saída cabe no saldo;
3. atualiza o saldo do produto;
4. grava a movimentação (com usuário logado e data/hora).

Se qualquer passo falhar, o Spring desfaz tudo (*rollback*): não existe saldo alterado sem movimentação, nem o contrário. O lock impede a falha clássica em que duas saídas simultâneas leem o mesmo saldo e o deixam negativo.

## 7. API REST

Todos os endpoints `/api/**` exigem login; sem sessão a resposta é `401`.

| Recurso | Método e caminho | Descrição | Respostas |
|---|---|---|---|
| Usuários | `POST /api/usuarios` | Cadastra (público) | 201, 400 |
| | `GET /api/usuarios/logado` | Usuário da sessão | 200 |
| Categorias | `GET /api/categorias[?nome=]` | Lista / pesquisa | 200 |
| | `GET /api/categorias/{id}` | Busca uma | 200, 404 |
| | `POST /api/categorias` | Cadastra | 201, 400 |
| | `PUT /api/categorias/{id}` | Altera | 200, 400, 404 |
| | `DELETE /api/categorias/{id}` | Exclui | 204, 404, 409 |
| Produtos | `GET /api/produtos[?nome=]` | Lista / pesquisa por nome | 200 |
| | `GET /api/produtos/{id}` | Busca um | 200, 404 |
| | `POST /api/produtos` | Cadastra (usuário logado automático) | 201, 400, 404 |
| | `PUT /api/produtos/{id}` | Altera nome, preço e categoria | 200, 400, 404 |
| | `DELETE /api/produtos/{id}` | Exclui | 204, 404, 409 |
| Movimentações | `POST /api/movimentacoes` | Entrada ou saída | 201, 400, 404, 409 |
| Histórico | `GET /api/historico[?idProduto=]` | Movimentações, mais recentes primeiro | 200 |

Exemplos de corpo:

```json
POST /api/produtos
{ "nome": "Mouse", "quantidade": 10, "preco": 59.90, "categoria": { "id": 1 } }

POST /api/movimentacoes
{ "idProduto": 1, "tipo": "ENTRADA", "quantidade": 5 }
```

### Tratamento padronizado de erros

O `GlobalExceptionHandler` converte qualquer falha em `{ "mensagem": "..." }`, que a tela exibe ao usuário:

| Código | Situação |
|---|---|
| 400 | Campo obrigatório ausente, valor inválido ou JSON mal formado |
| 401 | Sem login |
| 404 | Registro não encontrado |
| 409 | Regra de negócio impede a operação (exclusão bloqueada, estoque insuficiente, registro em uso) |

## 8. Interface

| Tela | Endereço | Funções |
|---|---|---|
| Login | `/login.html` | Entrar no sistema |
| Cadastro | `/cadastro.html` | Criar conta |
| Início | `/index.html` | Menu com atalhos |
| Categorias | `/categorias.html` | Cadastrar, editar, excluir, pesquisar por nome |
| Produtos | `/produtos.html` | Cadastrar, editar, excluir, pesquisar por nome; mostra categoria, estoque (zerado em vermelho), preço e responsável |
| Movimentações | `/movimentacoes.html` | Escolher produto, tipo e quantidade; mostra o estoque atual e o novo saldo |
| Histórico | `/historico.html` | Data, produto, tipo, quantidade e usuário; filtro por produto |

O arquivo `js/comum.js` concentra a chamada à API (tratamento de erro e redirecionamento ao login quando a sessão expira), as mensagens e as formatações de moeda e data. Cada tela tem seu próprio `.js`.

## 9. Estratégia de testes

| Nível | O que cobre | Como executar |
|---|---|---|
| **Unitário** (JUnit 5 + Mockito, sem banco) | `UsuarioServiceTest`: senha criptografada e login repetido · `CategoriaServiceTest`: bloqueio de exclusão com produtos · `ProdutoServiceTest`: usuário logado automático, usuário/id do JSON ignorados, categoria inexistente, estoque preservado na alteração, exclusão com e sem movimentação, pesquisa por nome · `MovimentacaoServiceTest`: entrada soma, saída subtrai, saída maior que o saldo é bloqueada sem gravar | `./mvnw test` |
| **Integração** | Sobe a aplicação completa conectada ao MySQL e valida o mapeamento das entidades contra o script SQL | `./mvnw test -Dteste.integracao=true` |
| **Ponta a ponta** (API) | `scripts/teste-ponta-a-ponta.sh`: cadastro e login, categorias, produtos, entrada, saída acima do saldo, exclusões bloqueadas e permitidas, histórico e logout, com 40+ verificações | `bash scripts/teste-ponta-a-ponta.sh` |
| **Manual** (interface) | Roteiro da seção 4 de `INSTRUCOES_DE_EXECUCAO.md` | Pelo navegador |

Os testes unitários isolam cada service com repositories simulados, por isso rodam em milissegundos e sem depender de banco.

## 10. Decisões de projeto

- **Exclusão bloqueada em vez de exclusão em cascata:** preserva o histórico e evita perda acidental de dados. O banco reforça a regra com `ON DELETE RESTRICT`.
- **Estoque alterado somente por movimentação:** garante que todo saldo tenha uma trilha de auditoria. No cadastro é aceita uma quantidade inicial.
- **DTO para a movimentação (`MovimentacaoRequest`):** a tela envia só produto, tipo e quantidade; usuário e data são do sistema, o que impede falsificação.
- **Tipo da movimentação como texto (`ENTRADA`/`SAIDA`):** legível no banco e imune a mudanças na ordem do enum. O mapeamento é fixado como `VARCHAR` para coincidir exatamente com o script SQL.
- **`ddl-auto=validate`:** o Hibernate nunca altera o banco em produção; o script SQL é a fonte oficial do esquema.
- **Front-end sem framework:** reduz dependências e deixa claro como a tela conversa com a API.

## 11. Limitações e evoluções possíveis

| Limitação atual | Evolução sugerida |
|---|---|
| CSRF desativado para simplificar as páginas estáticas | Reativar o CSRF e enviar o token nas requisições |
| Todos os usuários têm o mesmo nível de acesso | Perfis (ex.: administrador e operador) com `hasRole` |
| Listagens sem paginação | `Pageable` na API e paginação na tela |
| Esquema controlado por script manual | Versionamento de banco com Flyway ou Liquibase |
| Sem alerta de estoque baixo | Campo de estoque mínimo e destaque/relatório |
| Sem exportação | Relatórios em PDF/CSV do histórico |
| Teste de integração depende de um MySQL instalado | Testcontainers para subir o MySQL automaticamente nos testes |
| Instalação manual | Empacotar com Docker Compose (aplicação + MySQL) |

## 12. Conclusão

O sistema atende a todos os requisitos propostos (RF01 a RF07) com uma arquitetura em camadas, regras de negócio protegidas por transação e por restrições no banco, tratamento padronizado de erros, interface completa e testes automatizados. As decisões de segurança (BCrypt, rotas protegidas, senha fora do código), consistência (lock pessimista, `@Transactional`) e desempenho (consultas sem N+1, índice no histórico) seguem práticas usadas no mercado de desenvolvimento Java. O projeto está pronto para ser executado seguindo o documento `INSTRUCOES_DE_EXECUCAO.md` e pode evoluir com as melhorias listadas na seção 11.
