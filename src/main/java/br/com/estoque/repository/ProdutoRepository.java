package br.com.estoque.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.com.estoque.model.Produto; // Importa a classe Produto
import jakarta.persistence.LockModeType;

@Repository // Marca como a camada de acesso ao banco
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // Lista todos já trazendo categoria e usuário no mesmo SELECT (JOIN), em vez de 1 consulta extra por produto
    @Override
    @EntityGraph(attributePaths = { "categoria", "usuario" })
    List<Produto> findAll();

    // Pesquisa pelo nome do produto (RF05), também com categoria e usuário no mesmo SELECT
    @EntityGraph(attributePaths = { "categoria", "usuario" })
    List<Produto> findByNomeContainingIgnoreCase(String nome);

    // Retorna true se a categoria ainda tem produtos (impede a exclusão no RF03)
    boolean existsByCategoriaId(Long idCategoria);

    // Busca o produto e TRAVA a linha no banco até o fim da transação
    // (evita que duas saídas ao mesmo tempo deixem o estoque negativo - RF06)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Produto p WHERE p.id = :id")
    Optional<Produto> buscarParaAtualizarEstoque(@Param("id") Long id);
}
