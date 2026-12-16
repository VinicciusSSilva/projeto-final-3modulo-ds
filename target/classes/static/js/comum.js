// Funções usadas por todas as telas internas

// Atalho para document.getElementById
function pegar(id) {
    return document.getElementById(id);
}

// Chama a API. Já converte o corpo para JSON e devolve o JSON da resposta.
// Se der erro, lança um Error com a mensagem que veio do servidor ({"mensagem": "..."})
async function api(url, opcoes) {
    const config = Object.assign({ headers: {} }, opcoes);
    if (config.body !== undefined) {
        config.headers["Content-Type"] = "application/json";
        config.body = JSON.stringify(config.body);
    }

    const resposta = await fetch(url, config);

    if (resposta.status === 401) { // Sessão expirada, volta para o login
        window.location.href = "/login.html";
        throw new Error("Sessão expirada.");
    }
    if (!resposta.ok) {
        const erro = await resposta.json().catch(() => null);
        throw new Error(erro && erro.mensagem ? erro.mensagem : "Não foi possível concluir a operação.");
    }
    if (resposta.status === 204) { // Sem conteúdo (exclusão)
        return null;
    }
    return resposta.json();
}

// Mostra uma mensagem na caixa #mensagem (tipo = "ok" ou "erro")
let temporizadorMensagem = null;
function mostrarMensagem(texto, tipo) {
    const caixa = pegar("mensagem");
    caixa.textContent = texto; // textContent evita injetar HTML
    caixa.className = "mensagem " + tipo;
    clearTimeout(temporizadorMensagem);
    if (tipo === "ok") { // Mensagem de sucesso some sozinha
        temporizadorMensagem = setTimeout(limparMensagem, 5000);
    }
}

function limparMensagem() {
    const caixa = pegar("mensagem");
    caixa.textContent = "";
    caixa.className = "mensagem";
}

// Cria um elemento com texto (sem usar innerHTML, por segurança)
function criar(tag, texto, classe) {
    const elemento = document.createElement(tag);
    if (texto !== undefined && texto !== null) {
        elemento.textContent = texto;
    }
    if (classe) {
        elemento.className = classe;
    }
    return elemento;
}

// Cria um botão pequeno para as linhas da tabela
function botaoAcao(texto, classe, aoClicar) {
    const botao = criar("button", texto, classe);
    botao.type = "button";
    botao.addEventListener("click", aoClicar);
    return botao;
}

// Escreve na tabela uma linha única avisando que não há registros
function linhaVazia(corpo, colunas, texto) {
    corpo.replaceChildren();
    const linha = criar("tr");
    const celula = criar("td", texto, "vazio");
    celula.colSpan = colunas;
    linha.appendChild(celula);
    corpo.appendChild(linha);
}

// 59.9 -> "R$ 59,90"
function formatarPreco(valor) {
    return Number(valor).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

// Converte a data que vem da API para "dd/mm/aaaa hh:mm"
function formatarDataHora(valor) {
    if (!valor) {
        return "";
    }
    let data;
    if (Array.isArray(valor)) { // Formato [ano, mês, dia, hora, minuto, segundo]
        data = new Date(valor[0], valor[1] - 1, valor[2], valor[3] || 0, valor[4] || 0, valor[5] || 0);
    } else { // Formato "2026-12-13T21:25:00.123456" (corta os decimais)
        data = new Date(String(valor).substring(0, 19));
    }
    return data.toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" });
}

// Mostra o nome do usuário logado no topo (se a página tiver o #nomeUsuario)
async function carregarUsuario() {
    const campo = pegar("nomeUsuario");
    if (!campo) {
        return;
    }
    try {
        const usuario = await api("/api/usuarios/logado");
        campo.textContent = "Olá, " + usuario.nome;
    } catch (e) {
        campo.textContent = "";
    }
}

carregarUsuario();
