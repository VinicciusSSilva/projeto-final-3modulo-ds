// Tela de histórico (RF07): movimentações mais recentes primeiro, com filtro por produto

const filtroProduto = pegar("filtroProduto");
const corpoTabela = pegar("corpoTabela");

// Preenche o filtro com "Todos" e os produtos cadastrados
async function carregarFiltro() {
    try {
        const produtos = await api("/api/produtos");
        filtroProduto.replaceChildren();

        const todos = criar("option", "Todos os produtos");
        todos.value = "";
        filtroProduto.appendChild(todos);

        produtos.forEach((produto) => {
            const opcao = criar("option", produto.nome);
            opcao.value = produto.id;
            filtroProduto.appendChild(opcao);
        });
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    }
}

// Busca o histórico na API (geral ou de um produto) e monta a tabela
async function carregar() {
    try {
        const id = filtroProduto.value;
        const url = id ? "/api/historico?idProduto=" + encodeURIComponent(id) : "/api/historico";
        const movimentacoes = await api(url);

        corpoTabela.replaceChildren();
        if (movimentacoes.length === 0) {
            linhaVazia(corpoTabela, 5, "Nenhuma movimentação registrada.");
            return;
        }

        movimentacoes.forEach((mov) => {
            const entrada = mov.tipo === "ENTRADA";
            const linha = criar("tr");
            linha.appendChild(criar("td", formatarDataHora(mov.dataHora)));
            linha.appendChild(criar("td", mov.produto.nome));

            const celulaTipo = criar("td");
            celulaTipo.appendChild(criar("span", entrada ? "Entrada" : "Saída", "etiqueta " + (entrada ? "entrada" : "saida")));
            linha.appendChild(celulaTipo);

            linha.appendChild(criar("td", (entrada ? "+" : "-") + mov.quantidade, "numero"));
            linha.appendChild(criar("td", mov.usuario.nome));
            corpoTabela.appendChild(linha);
        });
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    }
}

filtroProduto.addEventListener("change", carregar);

carregarFiltro();
carregar();
