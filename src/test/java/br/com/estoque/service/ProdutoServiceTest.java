package br.com.estoque.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.estoque.model.Categoria;
import br.com.estoque.model.Produto;
import br.com.estoque.model.Usuario;
import br.com.estoque.repository.CategoriaRepository;
import br.com.estoque.repository.MovimentacaoRepository;
import br.com.estoque.repository.ProdutoRepository;

// Testa as regras dos produtos (RF04 e RF05) sem precisar do MySQL (os repositories são de mentira)
@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    @Mock
    private UsuarioService usuarioService;

    private ProdutoService produtoService;

    @BeforeEach
    void iniciar() {
        produtoService = new ProdutoService(produtoRepository, categoriaRepository, movimentacaoRepository,
                usuarioService);
    }

    // ----- Métodos auxiliares para montar os dados de teste -----

    private Categoria categoria(Long id) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome("Periféricos");
        return categoria;
    }

    private Usuario usuario(String nome) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setLogin(nome.toLowerCase());
        return usuario;
    }

    // Produto como a tela envia no cadastro: só nome, quantidade, preço e o id da categoria
    private Produto produtoDaTela() {
        Produto produto = new Produto();
        produto.setNome("  Mouse  ");
        produto.setQuantidade(10);
        produto.setPreco(new BigDecimal("59.90"));
        Categoria referencia = new Categoria();
        referencia.setId(1L);
        produto.setCategoria(referencia);
        return produto;
    }

    // ----- Cadastro (RF04) -----

    @Test
    void deveCadastrarComOUsuarioLogadoAutomaticamente() {
        Usuario logado = usuario("Ana");
        Categoria categoria = categoria(1L);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(usuarioService.buscarPorLogin("ana")).thenReturn(logado);
        when(produtoRepository.save(any(Produto.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Produto salvo = produtoService.cadastrar(produtoDaTela(), "ana");

        assertSame(logado, salvo.getUsuario()); // Usuário preenchido pelo sistema
        assertSame(categoria, salvo.getCategoria()); // Categoria real, vinda do banco
        assertEquals("Mouse", salvo.getNome()); // Nome sem espaços nas pontas
    }

    @Test
    void deveIgnorarUsuarioEnviadoNoJsonAoCadastrar() {
        Usuario logado = usuario("Ana");
        Produto produto = produtoDaTela();
        produto.setUsuario(usuario("Intruso")); // Tentativa de cadastrar em nome de outra pessoa
        produto.setId(99L); // Tentativa de sobrescrever um produto existente
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria(1L)));
        when(usuarioService.buscarPorLogin("ana")).thenReturn(logado);
        when(produtoRepository.save(any(Produto.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Produto salvo = produtoService.cadastrar(produto, "ana");

        assertSame(logado, salvo.getUsuario());
        assertNull(salvo.getId()); // Cadastro sempre cria um registro novo
    }

    @Test
    void naoDeveCadastrarComCategoriaInexistente() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> produtoService.cadastrar(produtoDaTela(), "ana"));

        verify(produtoRepository, never()).save(any(Produto.class));
    }

    @Test
    void naoDeveCadastrarSemCategoria() {
        Produto produto = produtoDaTela();
        produto.setCategoria(null);

        assertThrows(IllegalArgumentException.class, () -> produtoService.cadastrar(produto, "ana"));

        verify(produtoRepository, never()).save(any(Produto.class));
    }

    // ----- Alteração (RF04) -----

    @Test
    void aoAtualizarDeveManterQuantidadeEUsuarioResponsavel() {
        Usuario dono = usuario("Ana");
        Produto existente = new Produto();
        existente.setId(5L);
        existente.setNome("Mouse");
        existente.setQuantidade(20);
        existente.setPreco(new BigDecimal("50.00"));
        existente.setUsuario(dono);

        Produto dados = produtoDaTela();
        dados.setNome("Mouse sem fio");
        dados.setQuantidade(999); // A tela não pode mudar o estoque por aqui
        dados.setPreco(new BigDecimal("79.90"));
        dados.setUsuario(usuario("Intruso"));

        when(produtoRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria(1L)));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Produto atualizado = produtoService.atualizar(5L, dados);

        assertEquals("Mouse sem fio", atualizado.getNome());
        assertEquals(new BigDecimal("79.90"), atualizado.getPreco());
        assertEquals(20, atualizado.getQuantidade()); // Estoque preservado
        assertSame(dono, atualizado.getUsuario()); // Responsável preservado
    }

    // ----- Exclusão (RF04) -----

    @Test
    void naoDeveExcluirProdutoComMovimentacao() {
        Produto produto = new Produto();
        produto.setId(5L);
        produto.setNome("Mouse");
        when(produtoRepository.findById(5L)).thenReturn(Optional.of(produto));
        when(movimentacaoRepository.existsByProdutoId(5L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> produtoService.excluir(5L));

        verify(produtoRepository, never()).delete(any(Produto.class));
    }

    @Test
    void deveExcluirProdutoSemMovimentacao() {
        Produto produto = new Produto();
        produto.setId(5L);
        produto.setNome("Mouse");
        when(produtoRepository.findById(5L)).thenReturn(Optional.of(produto));
        when(movimentacaoRepository.existsByProdutoId(5L)).thenReturn(false);

        produtoService.excluir(5L);

        verify(produtoRepository).delete(produto);
    }

    @Test
    void excluirProdutoInexistenteDeveDarErro() {
        when(produtoRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> produtoService.excluir(7L));

        verify(produtoRepository, never()).delete(any(Produto.class));
    }

    // ----- Pesquisa (RF05) -----

    @Test
    void pesquisaComNomeDeveFiltrarEIgnorarEspacos() {
        List<Produto> encontrados = List.of(new Produto());
        when(produtoRepository.findByNomeContainingIgnoreCase("mouse")).thenReturn(encontrados);

        assertSame(encontrados, produtoService.listar("  mouse "));
    }

    @Test
    void pesquisaVaziaDeveListarTodos() {
        List<Produto> todos = List.of(new Produto(), new Produto());
        when(produtoRepository.findAll()).thenReturn(todos);

        assertSame(todos, produtoService.listar("   "));
        assertSame(todos, produtoService.listar(null));
    }
}
