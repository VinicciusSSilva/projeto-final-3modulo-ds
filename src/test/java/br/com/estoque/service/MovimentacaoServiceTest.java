package br.com.estoque.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.estoque.dto.MovimentacaoRequest;
import br.com.estoque.model.Movimentacao;
import br.com.estoque.model.Produto;
import br.com.estoque.model.TipoMovimentacao;
import br.com.estoque.model.Usuario;
import br.com.estoque.repository.MovimentacaoRepository;
import br.com.estoque.repository.ProdutoRepository;

// Testa as regras do RF06 sem precisar do MySQL (os repositories são de mentira)
@ExtendWith(MockitoExtension.class)
class MovimentacaoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    @Mock
    private UsuarioService usuarioService;

    private MovimentacaoService movimentacaoService;

    @BeforeEach
    void iniciar() {
        movimentacaoService = new MovimentacaoService(produtoRepository, movimentacaoRepository, usuarioService);
    }

    // Produto de teste com 10 unidades em estoque
    private Produto produtoComDezUnidades() {
        Produto produto = new Produto();
        produto.setId(1L);
        produto.setNome("Mouse");
        produto.setQuantidade(10);
        return produto;
    }

    @Test
    void entradaDeveSomarNoEstoque() {
        Produto produto = produtoComDezUnidades();
        Usuario usuario = new Usuario();
        when(produtoRepository.buscarParaAtualizarEstoque(1L)).thenReturn(Optional.of(produto));
        when(usuarioService.buscarPorLogin("ana")).thenReturn(usuario);
        when(movimentacaoRepository.save(any(Movimentacao.class))).thenAnswer(i -> i.getArgument(0));

        Movimentacao salva = movimentacaoService
                .registrar(new MovimentacaoRequest(1L, TipoMovimentacao.ENTRADA, 5), "ana");

        assertEquals(15, produto.getQuantidade());
        assertEquals(TipoMovimentacao.ENTRADA, salva.getTipo());
        assertEquals(5, salva.getQuantidade());
        assertEquals(usuario, salva.getUsuario());
    }

    @Test
    void saidaDeveDiminuirDoEstoque() {
        Produto produto = produtoComDezUnidades();
        when(produtoRepository.buscarParaAtualizarEstoque(1L)).thenReturn(Optional.of(produto));
        when(usuarioService.buscarPorLogin("ana")).thenReturn(new Usuario());
        when(movimentacaoRepository.save(any(Movimentacao.class))).thenAnswer(i -> i.getArgument(0));

        movimentacaoService.registrar(new MovimentacaoRequest(1L, TipoMovimentacao.SAIDA, 4), "ana");

        assertEquals(6, produto.getQuantidade());
    }

    @Test
    void saidaMaiorQueEstoqueDeveSerBloqueada() {
        Produto produto = produtoComDezUnidades();
        when(produtoRepository.buscarParaAtualizarEstoque(1L)).thenReturn(Optional.of(produto));

        assertThrows(IllegalStateException.class, () -> movimentacaoService
                .registrar(new MovimentacaoRequest(1L, TipoMovimentacao.SAIDA, 11), "ana"));

        assertEquals(10, produto.getQuantidade()); // Estoque não mudou
        verify(movimentacaoRepository, never()).save(any(Movimentacao.class));
    }
}
