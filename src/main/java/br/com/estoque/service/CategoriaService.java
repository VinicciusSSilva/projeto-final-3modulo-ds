package br.com.estoque.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estoque.model.Categoria; // Importa a classe Categoria
import br.com.estoque.repository.CategoriaRepository;
import br.com.estoque.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;

@Service // Camada das regras de negócio
@RequiredArgsConstructor // Lombok cria o construtor com os atributos final
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;

    // Lista todas as categorias (ou só as que têm o texto no nome, quando "nome" vem preenchido)
    @Transactional(readOnly = true)
    public List<Categoria> listar(String nome) {
        if (nome == null || nome.isBlank()) {
            return categoriaRepository.findAll();
        }
        return categoriaRepository.findByNomeContainingIgnoreCase(nome.trim());
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Categoria não encontrada."));
    }

    // RF03: cadastra uma categoria nova
    @Transactional
    public Categoria cadastrar(Categoria categoria) {
        categoria.setId(null); // Garante que é um cadastro novo e não uma alteração
        categoria.setNome(categoria.getNome().trim());
        return categoriaRepository.save(categoria);
    }

    // RF03: altera nome e descrição de uma categoria existente
    @Transactional
    public Categoria atualizar(Long id, Categoria dados) {
        Categoria categoria = buscarPorId(id);
        categoria.setNome(dados.getNome().trim());
        categoria.setDescricao(dados.getDescricao());
        return categoriaRepository.save(categoria);
    }

    // RF03: não deixa excluir uma categoria que ainda tem produtos
    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarPorId(id);

        if (produtoRepository.existsByCategoriaId(id)) {
            throw new IllegalStateException(
                    "Não é possível excluir a categoria \"" + categoria.getNome() + "\": ela possui produtos.");
        }

        categoriaRepository.delete(categoria);
    }
}
