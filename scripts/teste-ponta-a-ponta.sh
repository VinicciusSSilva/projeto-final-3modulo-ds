#!/usr/bin/env bash
# =============================================================================
# Teste de ponta a ponta do Sistema de Controle de Estoque
#
# Antes de rodar: MySQL ligado, script database/estoque_db.sql executado e a
# aplicação no ar (./mvnw spring-boot:run). Precisa do "curl" (no Windows, use o
# Git Bash, que já vem com ele).
#
# Uso:   bash scripts/teste-ponta-a-ponta.sh [URL_BASE]
# Ex.:   bash scripts/teste-ponta-a-ponta.sh http://localhost:8080
#
# O script cria um usuário e registros de teste com nome único (data/hora), então
# pode ser repetido quantas vezes quiser. Termina com código 0 se tudo passou.
# =============================================================================
BASE="${1:-http://localhost:8080}"
ID="$(date +%s)"
LOGIN="teste$ID"
SENHA="senha123"
JAR="$(mktemp)"
CORPO="$(mktemp)"
OK=0
FALHAS=0
trap 'rm -f "$JAR" "$CORPO"' EXIT

# --- Funções auxiliares -------------------------------------------------------
# chamar MÉTODO CAMINHO [JSON]  -> preenche $STATUS e $RESP (usa o cookie de sessão)
chamar() {
  local metodo="$1" caminho="$2" json="$3"
  if [ -n "$json" ]; then
    STATUS=$(curl -s -o "$CORPO" -w '%{http_code}' -b "$JAR" -c "$JAR" -X "$metodo" \
      -H 'Content-Type: application/json' -d "$json" "$BASE$caminho")
  else
    STATUS=$(curl -s -o "$CORPO" -w '%{http_code}' -b "$JAR" -c "$JAR" -X "$metodo" "$BASE$caminho")
  fi
  RESP="$(cat "$CORPO")"
}

# conferir "descrição" ESPERADO OBTIDO
conferir() {
  if [ "$2" = "$3" ]; then
    echo "  [OK]    $1"; OK=$((OK + 1))
  else
    echo "  [FALHA] $1 (esperado: $2 | obtido: $3)"; FALHAS=$((FALHAS + 1))
  fi
}

# contem "descrição" TEXTO  -> confere se a última resposta contém o texto
contem() {
  if printf '%s' "$RESP" | grep -qF -- "$2"; then
    echo "  [OK]    $1"; OK=$((OK + 1))
  else
    echo "  [FALHA] $1 (não encontrei \"$2\" na resposta: $RESP)"; FALHAS=$((FALHAS + 1))
  fi
}

# primeiro "id" do JSON da última resposta
pegar_id() { printf '%s' "$RESP" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2; }

echo "Testando $BASE  (usuário de teste: $LOGIN)"

# --- 1. Usuário e login -------------------------------------------------------
echo; echo "1. Cadastro, login e proteção das rotas"
chamar GET /api/produtos
conferir "API sem login responde 401" 401 "$STATUS"

chamar POST /api/usuarios "{\"nome\":\"Usuario Teste\",\"login\":\"$LOGIN\",\"senha\":\"$SENHA\"}"
conferir "cadastro de usuário responde 201" 201 "$STATUS"
chamar POST /api/usuarios "{\"nome\":\"Usuario Teste\",\"login\":\"$LOGIN\",\"senha\":\"$SENHA\"}"
conferir "login repetido é recusado (400)" 400 "$STATUS"

RESULTADO=$(curl -s -o /dev/null -w '%{http_code} %{redirect_url}' -b "$JAR" -c "$JAR" \
  --data-urlencode "login=$LOGIN" --data-urlencode "senha=$SENHA" "$BASE/login")
conferir "login redireciona para /index.html" "302 $BASE/index.html" "$RESULTADO"

chamar GET /api/usuarios/logado
conferir "usuário logado responde 200" 200 "$STATUS"
contem "devolve o login do usuário" "\"login\":\"$LOGIN\""

# --- 2. Categorias ------------------------------------------------------------
echo; echo "2. Categorias"
chamar POST /api/categorias '{"nome":"","descricao":"x"}'
conferir "categoria sem nome responde 400" 400 "$STATUS"

chamar POST /api/categorias "{\"nome\":\"Categoria $ID\",\"descricao\":\"Teste\"}"
conferir "cadastro de categoria responde 201" 201 "$STATUS"
CAT=$(pegar_id)

chamar PUT "/api/categorias/$CAT" "{\"nome\":\"Categoria $ID editada\",\"descricao\":\"Teste 2\"}"
conferir "alteração de categoria responde 200" 200 "$STATUS"

chamar GET "/api/categorias?nome=editada"
contem "pesquisa por nome encontra a categoria" "Categoria $ID editada"

chamar GET /api/categorias/999999999
conferir "categoria inexistente responde 404" 404 "$STATUS"

# --- 3. Produtos --------------------------------------------------------------
echo; echo "3. Produtos"
chamar POST /api/produtos "{\"nome\":\"Produto $ID\",\"quantidade\":10,\"preco\":59.90,\"categoria\":{\"id\":$CAT}}"
conferir "cadastro de produto responde 201" 201 "$STATUS"
contem "usuário logado preenchido automaticamente" "\"login\":\"$LOGIN\""
PROD=$(pegar_id)

chamar POST /api/produtos "{\"nome\":\"Produto sem categoria\",\"quantidade\":1,\"preco\":5}"
conferir "produto sem categoria responde 400" 400 "$STATUS"

chamar POST /api/produtos "{\"nome\":\"Produto $ID\",\"quantidade\":1,\"preco\":0,\"categoria\":{\"id\":$CAT}}"
conferir "preço zero responde 400" 400 "$STATUS"

chamar POST /api/produtos "{\"nome\":\"Produto fantasma\",\"quantidade\":1,\"preco\":5,\"categoria\":{\"id\":999999999}}"
conferir "categoria inexistente responde 404" 404 "$STATUS"

chamar GET "/api/produtos?nome=PRODUTO $ID"
contem "pesquisa por nome (sem diferenciar maiúscula)" "Produto $ID"

chamar PUT "/api/produtos/$PROD" "{\"nome\":\"Produto $ID v2\",\"quantidade\":999,\"preco\":64.90,\"categoria\":{\"id\":$CAT}}"
conferir "alteração de produto responde 200" 200 "$STATUS"
contem "estoque não é alterado pelo PUT" '"quantidade":10'

# --- 4. Movimentações ---------------------------------------------------------
echo; echo "4. Movimentações (entrada e saída)"
chamar POST /api/movimentacoes "{\"idProduto\":$PROD,\"tipo\":\"ENTRADA\",\"quantidade\":5}"
conferir "entrada de 5 responde 201" 201 "$STATUS"
contem "estoque passou de 10 para 15" '"quantidade":15'

chamar POST /api/movimentacoes "{\"idProduto\":$PROD,\"tipo\":\"SAIDA\",\"quantidade\":100}"
conferir "saída maior que o estoque responde 409" 409 "$STATUS"
contem "mensagem de estoque insuficiente" "Estoque insuficiente"

chamar GET "/api/produtos/$PROD"
contem "estoque continua 15 após a saída recusada" '"quantidade":15'

chamar POST /api/movimentacoes "{\"idProduto\":$PROD,\"tipo\":\"SAIDA\",\"quantidade\":3}"
conferir "saída de 3 responde 201" 201 "$STATUS"
chamar GET "/api/produtos/$PROD"
contem "estoque final é 12" '"quantidade":12'

chamar POST /api/movimentacoes "{\"idProduto\":$PROD,\"tipo\":\"ENTRADA\",\"quantidade\":0}"
conferir "quantidade zero responde 400" 400 "$STATUS"

chamar POST /api/movimentacoes '{"idProduto":999999999,"tipo":"ENTRADA","quantidade":1}'
conferir "produto inexistente responde 404" 404 "$STATUS"

# --- 5. Exclusões bloqueadas e permitidas -------------------------------------
echo; echo "5. Exclusões"
chamar DELETE "/api/categorias/$CAT"
conferir "categoria com produtos não pode ser excluída (409)" 409 "$STATUS"
contem "mensagem explica o motivo" "possui produtos"

chamar DELETE "/api/produtos/$PROD"
conferir "produto com movimentações não pode ser excluído (409)" 409 "$STATUS"
contem "mensagem explica o motivo" "possui movimentações"

chamar POST /api/categorias "{\"nome\":\"Descartavel $ID\"}"
CAT2=$(pegar_id)
chamar POST /api/produtos "{\"nome\":\"Descartavel $ID\",\"quantidade\":0,\"preco\":1,\"categoria\":{\"id\":$CAT2}}"
PROD2=$(pegar_id)
chamar DELETE "/api/produtos/$PROD2"
conferir "produto sem movimentações é excluído (204)" 204 "$STATUS"
chamar DELETE "/api/categorias/$CAT2"
conferir "categoria sem produtos é excluída (204)" 204 "$STATUS"

# --- 6. Histórico -------------------------------------------------------------
echo; echo "6. Histórico"
chamar GET "/api/historico?idProduto=$PROD"
conferir "histórico do produto responde 200" 200 "$STATUS"
QTD=$(printf '%s' "$RESP" | grep -o '"tipo"' | wc -l | tr -d ' ')
conferir "histórico tem 2 movimentações (entrada e saída; a recusada não entra)" 2 "$QTD"
PRIMEIRO=$(printf '%s' "$RESP" | grep -o '"tipo":"[A-Z]*"' | head -1)
conferir "mais recente primeiro (a saída de 3)" '"tipo":"SAIDA"' "$PRIMEIRO"
contem "histórico mostra o usuário responsável" "\"login\":\"$LOGIN\""

chamar GET /api/historico
conferir "histórico geral responde 200" 200 "$STATUS"

# --- 7. Logout ----------------------------------------------------------------
echo; echo "7. Logout"
RESULTADO=$(curl -s -o /dev/null -w '%{http_code}' -b "$JAR" -c "$JAR" -X POST "$BASE/logout")
conferir "logout responde 302" 302 "$RESULTADO"
chamar GET /api/produtos
conferir "após o logout a API volta a responder 401" 401 "$STATUS"

# --- Resumo -------------------------------------------------------------------
echo
echo "Resultado: $OK verificações OK, $FALHAS falha(s)."
[ "$FALHAS" -eq 0 ]
