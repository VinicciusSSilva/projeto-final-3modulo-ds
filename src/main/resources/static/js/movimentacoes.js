// Tela de movimentações (RF06): registrar entrada e saída de estoque

const formulario = pegar("formMovimentacao");
const campoProduto = pegar("produto");
const campoTipo = pegar("tipo");
const campoQuantidade = pegar("quantidade");
const botao = pegar("botaoRegistrar");

let produtos = []; // Guarda os produtos para mostrar o estoque atual

// Preenche o select de produtos (mantém o produto escolhido, se der)
async function carregarProdutos(idParaSelecionar) {
    try {
        produtos = await api("/api/produtos");
        campoProduto.replaceChildren();

        if (produtos.length === 0) {
            campoProduto.appendChild(criar("option", "Nenhum produto cadastrado"));
            campoProduto.disabled = true;
            botao.disabled = true;
            mostrarMensagem("Cadastre um produto antes de registrar movimentações.", "erro");
            return;
        }

        produtos.forEach((produto) => {
            const opcao = criar("option", produto.nome);
            opcao.value = produto.id;
            campoProduto.appendChild(opcao);
        });
        if (idParaSelecionar) {
            campoProduto.value = idParaSelecionar;
        }
        mostrarEstoque();
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    }
}

// Mostra o estoque atual do produto escolhido
function mostrarEstoque() {
    const produto = produtos.find((p) => String(p.id) === campoProduto.value);
    pegar("infoEstoque").textContent = produto ? "Estoque atual: " + produto.quantidade + " unidade(s)" : "";
}

campoProduto.addEventListener("change", mostrarEstoque);

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    // Só o produto, o tipo e a quantidade vão para a API; usuário e data o servidor preenche
    const pedido = {
        idProduto: Number(campoProduto.value),
        tipo: campoTipo.value,
        quantidade: Number(campoQuantidade.value)
    };

    botao.disabled = true; // Evita clicar duas vezes
    try {
        const movimentacao = await api("/api/movimentacoes", { method: "POST", body: pedido });

        const palavra = movimentacao.tipo === "ENTRADA" ? "Entrada" : "Saída";
        mostrarMensagem(palavra + " de " + movimentacao.quantidade + " unidade(s) registrada em \""
            + movimentacao.produto.nome + "\". Novo estoque: " + movimentacao.produto.quantidade + ".", "ok");

        campoQuantidade.value = "";
        carregarProdutos(movimentacao.produto.id); // Atualiza o estoque mostrado
    } catch (e) {
        mostrarMensagem(e.message, "erro"); // Ex: "Estoque insuficiente ..."
    } finally {
        botao.disabled = campoProduto.disabled;
    }
});

carregarProdutos();
