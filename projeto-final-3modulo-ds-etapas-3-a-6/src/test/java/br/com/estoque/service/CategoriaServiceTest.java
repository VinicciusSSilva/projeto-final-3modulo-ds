package br.com.estoque.service;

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

import br.com.estoque.model.Categoria;
import br.com.estoque.repository.CategoriaRepository;
import br.com.estoque.repository.ProdutoRepository;

// Testa a regra do RF03 sem precisar do MySQL (os repositories são de mentira)
@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    private CategoriaService categoriaService;

    @BeforeEach
    void iniciar() {
        categoriaService = new CategoriaService(categoriaRepository, produtoRepository);
    }

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Periféricos");
        return categoria;
    }

    @Test
    void naoDeveExcluirCategoriaComProdutos() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria()));
        when(produtoRepository.existsByCategoriaId(1L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> categoriaService.excluir(1L));

        verify(categoriaRepository, never()).delete(any(Categoria.class));
    }

    @Test
    void deveExcluirCategoriaSemProdutos() {
        Categoria categoria = categoria();
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(produtoRepository.existsByCategoriaId(1L)).thenReturn(false);

        categoriaService.excluir(1L);

        verify(categoriaRepository).delete(categoria);
    }
}
