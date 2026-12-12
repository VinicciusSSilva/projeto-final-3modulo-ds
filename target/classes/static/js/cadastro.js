// Pega os elementos da página
const formulario = document.getElementById("formCadastro");
const caixaMensagem = document.getElementById("mensagem");
const botao = document.getElementById("botaoCadastrar");

// Mostra uma mensagem de erro na tela
function mostrarErro(texto) {
    caixaMensagem.textContent = texto; // textContent evita injetar HTML
    caixaMensagem.className = "mensagem erro";
}

// Quando o formulário for enviado
formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault(); // Impede o envio normal da página

    // Lê os campos
    const nome = document.getElementById("nome").value.trim();
    const login = document.getElementById("login").value.trim();
    const senha = document.getElementById("senha").value;
    const confirmarSenha = document.getElementById("confirmarSenha").value;

    // Confere se as duas senhas são iguais
    if (senha !== confirmarSenha) {
        mostrarErro("As senhas não são iguais.");
        return;
    }

    botao.disabled = true; // Evita clicar duas vezes
    try {
        // Envia os dados para a API de cadastro
        const resposta = await fetch("/api/usuarios", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ nome: nome, login: login, senha: senha })
        });

        if (resposta.ok) { // Cadastrou, vai para o login com aviso
            window.location.href = "/login.html?cadastrado";
            return;
        }

        // Se deu erro, a API devolve {"mensagem": "..."}
        const erro = await resposta.json().catch(() => null);
        mostrarErro(erro && erro.mensagem ? erro.mensagem : "Não foi possível cadastrar.");
    } catch (e) { // Servidor fora do ar, sem internet...
        mostrarErro("Erro de conexão com o servidor.");
    } finally {
        botao.disabled = false;
    }
});
