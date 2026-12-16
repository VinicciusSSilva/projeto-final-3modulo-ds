// Tela de categorias (RF03): cadastrar, listar, pesquisar, editar e excluir

const formulario = pegar("formCategoria");
const campoNome = pegar("nome");
const campoDescricao = pegar("descricao");
const campoBusca = pegar("busca");
const corpoTabela = pegar("corpoTabela");
const botaoCancelar = pegar("botaoCancelar");

let idEmEdicao = null; // null = cadastrando; com valor = editando essa categoria

// Busca as categorias na API (com o filtro de nome, se tiver) e monta a tabela
async function carregar() {
    try {
        const nome = campoBusca.value.trim();
        const url = nome ? "/api/categorias?nome=" + encodeURIComponent(nome) : "/api/categorias";
        const categorias = await api(url);

        corpoTabela.replaceChildren();
        if (categorias.length === 0) {
            linhaVazia(corpoTabela, 3, "Nenhuma categoria encontrada.");
            return;
        }

        categorias.forEach((categoria) => {
            const linha = criar("tr");
            linha.appendChild(criar("td", categoria.nome));
            linha.appendChild(criar("td", categoria.descricao || "-"));

            const acoes = criar("td", null, "acoes");
            acoes.appendChild(botaoAcao("Editar", "botao-sec", () => iniciarEdicao(categoria)));
            acoes.appendChild(botaoAcao("Excluir", "botao-perigo", () => excluir(categoria)));
            linha.appendChild(acoes);

            corpoTabela.appendChild(linha);
        });
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    }
}

// Joga os dados da categoria no formulário para editar
function iniciarEdicao(categoria) {
    idEmEdicao = categoria.id;
    campoNome.value = categoria.nome;
    campoDescricao.value = categoria.descricao || "";
    pegar("tituloFormulario").textContent = "Editando: " + categoria.nome;
    botaoCancelar.hidden = false;
    limparMensagem();
    campoNome.focus();
}

// Volta o formulário para o modo "nova categoria"
function limparFormulario() {
    idEmEdicao = null;
    formulario.reset();
    pegar("tituloFormulario").textContent = "Nova categoria";
    botaoCancelar.hidden = true;
}

// Excluir (a API recusa com mensagem se a categoria tiver produtos)
async function excluir(categoria) {
    if (!confirm("Excluir a categoria \"" + categoria.nome + "\"?")) {
        return;
    }
    try {
        await api("/api/categorias/" + categoria.id, { method: "DELETE" });
        if (idEmEdicao === categoria.id) {
            limparFormulario();
        }
        mostrarMensagem("Categoria excluída.", "ok");
        carregar();
    } catch (e) {
        mostrarMensagem(e.message, "erro"); // Ex: "Não é possível excluir ... possui produtos."
    }
}

// Salvar (POST se for nova, PUT se for edição)
formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const dados = {
        nome: campoNome.value.trim(),
        descricao: campoDescricao.value.trim() || null
    };
    const editando = idEmEdicao !== null;
    const botao = pegar("botaoSalvar");

    botao.disabled = true; // Evita clicar duas vezes
    try {
        await api(editando ? "/api/categorias/" + idEmEdicao : "/api/categorias", {
            method: editando ? "PUT" : "POST",
            body: dados
        });
        limparFormulario();
        mostrarMensagem(editando ? "Categoria atualizada." : "Categoria cadastrada.", "ok");
        carregar();
    } catch (e) {
        mostrarMensagem(e.message, "erro");
    } finally {
        botao.disabled = false;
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

carregar();
