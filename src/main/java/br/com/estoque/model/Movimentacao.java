package br.com.estoque.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Lombok gera os getters, os setters e o construtor vazio sozinho
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "movimentacoes")
public class Movimentacao {

    // Atributos privados encapsulados da classe
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimentacao")
    private Long id;

    @NotNull(message = "O tipo de movimentação é obrigatório")
    @Enumerated(EnumType.STRING) // Grava o texto ENTRADA/SAIDA em vez do número
    @JdbcTypeCode(SqlTypes.VARCHAR) // Mantém a coluna como VARCHAR(10), igual ao script SQL (e não ENUM do MySQL)
    @Column(nullable = false, length = 10)
    private TipoMovimentacao tipo;

    @NotNull(message = "A quantidade é obrigatória")
    @Positive(message = "A quantidade deve ser maior que zero") // Regra do RF06
    @Column(nullable = false)
    private Integer quantidade;

    // Data e hora da movimentação (preenchida automaticamente na hora de salvar)
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    // Relacionamento N:1 (várias movimentações são de um produto)
    @NotNull(message = "O produto é obrigatório")
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_produto", nullable = false)
    private Produto produto;

    // Usuário responsável (preenchido pelo sistema com o usuário logado)
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // Roda sozinho antes de gravar no banco: se não veio data, usa a hora atual
    @PrePersist
    private void antesDeSalvar() {
        if (dataHora == null) {
            dataHora = LocalDateTime.now();
        }
    }
}
