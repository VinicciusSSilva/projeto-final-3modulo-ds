// Tela de produtos (RF04 e RF05): cadastrar, listar, pesquisar por nome, editar e excluir

const formulario = pegar("formProduto");
const campoNome = pegar("nome");
const campoCategoria = pegar("categoria");
const campoPreco = pegar("preco");
const campoQuantidade = pegar("quantidade");
const campoBusca = pegar("busca");
const corpoTabela = pegar("corpoTabela");
const botaoCancelar = pegar("botaoCancelar");
const botaoSalvar = pegar("botaoSalvar");

let produtoEmEdicao = null; // null = cadastrando; com valor = editando esse produto

// Preenche o select com as categorias cadastradas
async function carregarCategorias() {
    try {
        const categorias = await api("/api/categorias");
        campoCategoria.replaceChildren();

        if (categorias.length === 0) {
            campoCategoria.appendChild(criar("option", "Nenhuma categoria cadastrada"));
            campoCategoria.disabled = true;
            botaoSalvar.disabled = true;
            mostrarMensagem("Cadastre uma categoria antes de cadastrar produtos.", "erro");
            return;
        }

        categorias.forEach((categoria) => {
            const opcao = criar("option", categoria.nome);
            opcao.value = categoria.id;
            campoCategoria.appendChild(opcao);
        });
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    }
}

// Busca os produtos na API (com o filtro de nome, se tiver) e monta a tabela
async function carregar() {
    try {
        const nome = campoBusca.value.trim();
        const url = nome ? "/api/produtos?nome=" + encodeURIComponent(nome) : "/api/produtos";
        const produtos = await api(url);

        corpoTabela.replaceChildren();
        if (produtos.length === 0) {
            linhaVazia(corpoTabela, 6, "Nenhum produto encontrado.");
            return;
        }

        produtos.forEach((produto) => {
            const linha = criar("tr");
            linha.appendChild(criar("td", produto.nome));
            linha.appendChild(criar("td", produto.categoria.nome));
            // Estoque zerado aparece em vermelho
            linha.appendChild(criar("td", produto.quantidade, produto.quantidade === 0 ? "numero baixo" : "numero"));
            linha.appendChild(criar("td", formatarPreco(produto.preco), "numero"));
            linha.appendChild(criar("td", produto.usuario.nome));

            const acoes = criar("td", null, "acoes");
            acoes.appendChild(botaoAcao("Editar", "botao-sec", () => iniciarEdicao(produto)));
            acoes.appendChild(botaoAcao("Excluir", "botao-perigo", () => excluir(produto)));
            linha.appendChild(acoes);

            corpoTabela.appendChild(linha);
        });
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    }
}

// Joga os dados do produto no formulário para editar
function iniciarEdicao(produto) {
    produtoEmEdicao = produto;
    campoNome.value = produto.nome;
    campoCategoria.value = produto.categoria.id;
    campoPreco.value = produto.preco;
    campoQuantidade.value = produto.quantidade;
    campoQuantidade.disabled = true; // A quantidade só muda por entrada/saída
    pegar("dicaQuantidade").hidden = false;
    pegar("tituloFormulario").textContent = "Editando: " + produto.nome;
    botaoCancelar.hidden = false;
    limparMensagem();
    campoNome.focus();
}

// Volta o formulário para o modo "novo produto"
function limparFormulario() {
    produtoEmEdicao = null;
    formulario.reset();
    campoQuantidade.disabled = false;
    pegar("dicaQuantidade").hidden = true;
    pegar("tituloFormulario").textContent = "Novo produto";
    botaoCancelar.hidden = true;
}

// Excluir (a API recusa com mensagem se o produto já tiver movimentações)
async function excluir(produto) {
    if (!confirm("Excluir o produto \"" + produto.nome + "\"?")) {
        return;
    }
    try {
        await api("/api/produtos/" + produto.id, { method: "DELETE" });
        if (produtoEmEdicao && produtoEmEdicao.id === produto.id) {
            limparFormulario();
        }
        mostrarMensagem("Produto excluído.", "ok");
        carregar();
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    }
}

// Salvar (POST se for novo, PUT se for edição)
formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const editando = produtoEmEdicao !== null;
    // O usuário responsável NÃO é enviado: o servidor usa o usuário logado
    const dados = {
        nome: campoNome.value.trim(),
        preco: Number(campoPreco.value),
        // Na edição a quantidade não muda (o servidor mantém a atual)
        quantidade: editando ? produtoEmEdicao.quantidade : Number(campoQuantidade.value),
        categoria: { id: Number(campoCategoria.value) }
    };

    botaoSalvar.disabled = true; // Evita clicar duas vezes
    try {
        await api(editando ? "/api/produtos/" + produtoEmEdicao.id : "/api/produtos", {
            method: editando ? "PUT" : "POST",
            body: dados
        });
        limparFormulario();
        mostrarMensagem(editando ? "Produto atualizado." : "Produto cadastrado.", "ok");
        carregar();
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    } finally {
        botaoSalvar.disabled = campoCategoria.disabled; // Continua travado se não há categorias
    }
});

botaoCancelar.addEventListener("click", limparFormulario);

// Pesquisa enquanto digita (espera 300 ms parado para não chamar a API a cada tecla)
let temporizadorBusca = null;
campoBusca.addEventListener("input", () => {
    clearTimeout(temporizadorBusca);
    temporizadorBusca = setTimeout(carregar, 300);
});
pegar("botaoLimparBusca").addEventListener("click", () => {
    campoBusca.value = "";
    carregar();
});

carregarCategorias();
carregar();
