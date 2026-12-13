// Busca na API quem é o usuário logado
fetch("/api/usuarios/logado")
    .then((resposta) => {
        if (resposta.status === 401) { // Sessão expirada, volta para o login
            window.location.href = "/login.html";
            return null;
        }
        return resposta.json();
    })
    .then((usuario) => {
        if (usuario) { // Mostra o nome no topo da página
            document.getElementById("nomeUsuario").textContent = "Olá, " + usuario.nome;
        }
    })
    .catch(() => {
        document.getElementById("nomeUsuario").textContent = "";
    });
