package br.com.estoque.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration // Classe de configuração do Spring
@EnableWebSecurity // Liga o Spring Security
public class SecurityConfig {

    // Criptografia das senhas (RF02): o Spring usa esse bean no login e no cadastro
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Regras de acesso do sistema
    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
                // Desligado para simplificar as páginas HTML estáticas (em produção o certo é manter ligado)
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        // Telas e arquivos liberados sem login
                        .requestMatchers("/login.html", "/cadastro.html", "/css/**", "/js/**", "/error").permitAll()
                        // Cadastro de novos usuários também é liberado (senão ninguém conseguiria o primeiro acesso)
                        .requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll()
                        // Todo o resto só depois de autenticar (RF01)
                        .anyRequest().authenticated())

                // Tela de login própria (RF01)
                .formLogin(form -> form
                        .loginPage("/login.html") // Página com o formulário
                        .loginProcessingUrl("/login") // Endereço que recebe o POST do formulário
                        .usernameParameter("login") // Nome do campo de login no HTML
                        .passwordParameter("senha") // Nome do campo de senha no HTML
                        .defaultSuccessUrl("/index.html", true) // Vai para a página principal depois de entrar
                        .failureUrl("/login.html?erro") // Credenciais inválidas volta pro login com aviso
                        .permitAll())

                // Logout (RF01)
                .logout(logout -> logout
                        .logoutUrl("/logout") // Endereço que encerra a sessão
                        .logoutSuccessUrl("/login.html?logout") // Volta pro login com aviso
                        .permitAll())

                // Chamadas da API sem login recebem 401 (e não o redirecionamento para a tela de login)
                .exceptionHandling(erro -> erro
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**")));

        return http.build();
    }
}
