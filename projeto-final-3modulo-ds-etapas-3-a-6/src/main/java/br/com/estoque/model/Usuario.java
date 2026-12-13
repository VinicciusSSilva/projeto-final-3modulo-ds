package br.com.estoque.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Lombok gera os getters, os setters e o construtor vazio sozinho (não precisa escrever)
@Getter
@Setter
@NoArgsConstructor
@Entity // Marca a classe como entidade (tabela) do JPA
@Table(name = "usuarios")
public class Usuario {

    // Atributos privados encapsulados da classe
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco gera o id (AUTO_INCREMENT)
    @Column(name = "id_usuario")
    private Long id;

    @NotBlank(message = "O nome é obrigatório") // Validação de campo obrigatório
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "O login é obrigatório")
    @Size(min = 3, max = 50, message = "O login deve ter entre 3 e 50 caracteres")
    @Column(nullable = false, unique = true, length = 50) // Unique impede login repetido
    private String login;

    // Guarda o hash BCrypt (a criptografia é feita no service) e nunca volta no JSON
    @NotBlank(message = "A senha é obrigatória")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 100)
    private String senha;

    // Relacionamento 1:N (um usuário cadastra vários produtos)
    @JsonIgnore // Evita loop infinito ao transformar em JSON
    @OneToMany(mappedBy = "usuario")
    private List<Produto> produtos = new ArrayList<>();

    // Relacionamento 1:N (um usuário faz várias movimentações)
    @JsonIgnore
    @OneToMany(mappedBy = "usuario")
    private List<Movimentacao> movimentacoes = new ArrayList<>();
}
