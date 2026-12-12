package br.com.estoque.service;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.estoque.model.Usuario;
import br.com.estoque.repository.UsuarioRepository;

// Testa as regras do cadastro sem precisar do MySQL (o repository é de mentira)
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private UsuarioService usuarioService;

    @BeforeEach
    void iniciar() {
        usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
    }

    // Monta um usuário de teste
    private Usuario novoUsuario(String senha) {
        Usuario usuario = new Usuario();
        usuario.setNome("Ana");
        usuario.setLogin("ana");
        usuario.setSenha(senha);
        return usuario;
    }

    @Test
    void deveCriptografarASenhaAoCadastrar() {
        when(usuarioRepository.existsByLogin("ana")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Usuario salvo = usuarioService.cadastrar(novoUsuario("123456"));

        assertNotEquals("123456", salvo.getSenha()); // Não pode guardar a senha pura
        assertTrue(passwordEncoder.matches("123456", salvo.getSenha())); // O hash tem que bater
    }

    @Test
    void naoDeveCadastrarLoginRepetido() {
        when(usuarioRepository.existsByLogin("ana")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> usuarioService.cadastrar(novoUsuario("123456")));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void naoDeveCadastrarSenhaCurta() {
        assertThrows(IllegalArgumentException.class, () -> usuarioService.cadastrar(novoUsuario("123")));
        verify(usuarioRepository, never()).save(any());
    }
}
