package br.com.estoque.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.estoque.model.Movimentacao; // Importa a classe Movimentacao

@Repository // Marca como a camada de acesso ao banco
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    // Histórico geral com as mais recentes primeiro (ORDER BY data_hora DESC) - RF07
    List<Movimentacao> findAllByOrderByDataHoraDesc();

    // Histórico de um produto específico
    List<Movimentacao> findByProdutoIdOrderByDataHoraDesc(Long idProduto);

    // Retorna true se o produto já foi movimentado (impede excluir produto com histórico)
    boolean existsByProdutoId(Long idProduto);
}
