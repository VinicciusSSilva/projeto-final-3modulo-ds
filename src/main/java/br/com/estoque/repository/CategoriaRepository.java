package br.com.estoque.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.estoque.model.Categoria; // Importa a classe Categoria

@Repository // Marca como a camada de acesso ao banco
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Pesquisa por parte do nome, sem diferenciar maiúscula de minúscula (WHERE nome LIKE %?%)
    List<Categoria> findByNomeContainingIgnoreCase(String nome);
}
