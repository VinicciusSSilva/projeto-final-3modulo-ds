package br.com.estoque.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estoque.model.Categoria; // Importa a classe Categoria
import br.com.estoque.model.Produto; // Importa a classe Produto
import br.com.estoque.repository.CategoriaRepository;
import br.com.estoque.repository.MovimentacaoRepository;
import br.com.estoque.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;

@Service // Camada das regras de negócio
@RequiredArgsConstructor // Lombok cria o construtor com os atributos final
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final UsuarioService usuarioService;

    // RF05: lista todos os produtos ou pesquisa pelo nome (parte do nome, sem diferenciar maiúscula)
    @Transactional(readOnly = true)
    public List<Produto> listar(String nome) {
        if (nome == null || nome.isBlank()) {
            return produtoRepository.findAll();
        }
        return produtoRepository.findByNomeContainingIgnoreCase(nome.trim());
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Produto não encontrado."));
    }

    // RF04: cadastra o produto e preenche sozinho o usuário que está logado
    @Transactional
    public Produto cadastrar(Produto produto, String loginLogado) {
        produto.setId(null); // Garante que é um cadastro novo e não uma alteração
        produto.setNome(produto.getNome().trim());
        produto.setCategoria(buscarCategoria(produto));
        // Ignora qualquer usuário vindo no JSON: quem cadastra é sempre o usuário logado
        produto.setUsuario(usuarioService.buscarPorLogin(loginLogado));
        return produtoRepository.save(produto);
    }

    // RF04: altera nome, preço e categoria.
    // A quantidade NÃO muda aqui (só muda por entrada/saída) e o usuário responsável continua o mesmo.
    @Transactional
    public Produto atualizar(Long id, Produto dados) {
        Produto produto = buscarPorId(id);
        produto.setNome(dados.getNome().trim());
        produto.setPreco(dados.getPreco());
        produto.setCategoria(buscarCategoria(dados));
        return produtoRepository.save(produto);
    }

    // RF04: não deixa excluir produto que já tem movimentação (o histórico precisa ser mantido)
    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarPorId(id);

        if (movimentacaoRepository.existsByProdutoId(id)) {
            throw new IllegalStateException(
                    "Não é possível excluir o produto \"" + produto.getNome() + "\": ele possui movimentações.");
        }

        produtoRepository.delete(produto);
    }

    // Confere se a categoria informada existe de verdade no banco
    private Categoria buscarCategoria(Produto produto) {
        if (produto.getCategoria() == null || produto.getCategoria().getId() == null) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
        }
        return categoriaRepository.findById(produto.getCategoria().getId())
                .orElseThrow(() -> new NoSuchElementException("Categoria não encontrada."));
    }
}
