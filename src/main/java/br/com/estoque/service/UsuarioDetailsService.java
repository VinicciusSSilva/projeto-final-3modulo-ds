package br.com.estoque.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.com.estoque.model.Usuario; // Importa a classe Usuario
import br.com.estoque.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

// Ensina o Spring Security a buscar os usuários no MySQL (RF01)
@Service
@RequiredArgsConstructor // Lombok cria o construtor com os atributos final (injeção do repository)
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    // O Spring chama esse método sozinho quando alguém tenta fazer login
    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        // Busca o usuário pelo login, se não achar avisa o Spring
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + login));

        // Devolve login e senha (hash BCrypt) para o Spring conferir
        return User.withUsername(usuario.getLogin())
                .password(usuario.getSenha())
                .roles("USER")
                .build();
    }
}
