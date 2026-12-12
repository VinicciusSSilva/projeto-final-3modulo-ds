// Pega a caixa de mensagem da página
const caixaMensagem = document.getElementById("mensagem");

// Lê os parâmetros da URL (ex: login.html?erro)
const parametros = new URLSearchParams(window.location.search);

// Mostra a mensagem certa conforme o parâmetro que veio
if (parametros.has("erro")) {
    caixaMensagem.textContent = "Login ou senha inválidos.";
    caixaMensagem.className = "mensagem erro";
} else if (parametros.has("logout")) {
    caixaMensagem.textContent = "Você saiu do sistema.";
    caixaMensagem.className = "mensagem ok";
} else if (parametros.has("cadastrado")) {
    caixaMensagem.textContent = "Cadastro realizado! Faça o login.";
    caixaMensagem.className = "mensagem ok";
}
