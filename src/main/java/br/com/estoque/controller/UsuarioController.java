package br.com.estoque.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.estoque.model.Usuario; // Importa a classe Usuario
import br.com.estoque.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController // Responde com JSON
@RequestMapping("/api/usuarios") // Endereço base deste controller
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    // RF02: cadastro de usuário (o @Valid confere os campos obrigatórios do model)
    @PostMapping
    public ResponseEntity<Usuario> cadastrar(@Valid @RequestBody Usuario usuario) {
        Usuario salvo = usuarioService.cadastrar(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo); // 201 = criado
    }

    // Devolve o usuário que está logado (a página principal mostra o nome)
    @GetMapping("/logado")
    public Usuario logado(Authentication autenticacao) {
        return usuarioService.buscarPorLogin(autenticacao.getName());
    }
}
