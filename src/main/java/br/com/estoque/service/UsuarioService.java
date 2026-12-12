package br.com.estoque.service;

import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.estoque.model.Usuario; // Importa a classe Usuario
import br.com.estoque.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

@Service // Camada das regras de negócio
@RequiredArgsConstructor // Lombok cria o construtor com os atributos final
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // RF02: cadastra um usuário novo com a senha criptografada
    public Usuario cadastrar(Usuario usuario) {
        // Tira espaços do começo e do fim
        usuario.setNome(usuario.getNome().trim());
        usuario.setLogin(usuario.getLogin().trim());

        // Regra da senha (o BCrypt aceita no máximo 72 bytes)
        String senha = usuario.getSenha();
        if (senha.length() < 6 || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
        }

        // Impede login repetido
        if (usuarioRepository.existsByLogin(usuario.getLogin())) {
            throw new IllegalArgumentException("Esse login já está em uso.");
        }

        usuario.setId(null); // Garante que é um cadastro novo e não uma alteração
        usuario.setSenha(passwordEncoder.encode(senha)); // Guarda só o hash BCrypt
        return usuarioRepository.save(usuario); // Grava no banco
    }

    // Usado para descobrir quem é o usuário logado (também vai servir no cadastro de produtos)
    public Usuario buscarPorLogin(String login) {
        return usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado."));
    }
}
