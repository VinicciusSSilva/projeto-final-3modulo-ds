package br.com.estoque.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estoque.dto.MovimentacaoRequest;
import br.com.estoque.model.Movimentacao; // Importa a classe Movimentacao
import br.com.estoque.model.Produto; // Importa a classe Produto
import br.com.estoque.model.TipoMovimentacao;
import br.com.estoque.repository.MovimentacaoRepository;
import br.com.estoque.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;

@Service // Camada das regras de negócio
@RequiredArgsConstructor // Lombok cria o construtor com os atributos final
public class MovimentacaoService {

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final UsuarioService usuarioService;

    // RF06: registra entrada ou saída.
    // O @Transactional faz o mesmo papel do antigo commit/rollback do JDBC: ou grava o novo saldo
    // do produto E a movimentação, ou não grava nada (qualquer erro desfaz tudo).
    @Transactional
    public Movimentacao registrar(MovimentacaoRequest pedido, String loginLogado) {
        // Busca o produto travando a linha no banco até o fim da transação
        Produto produto = produtoRepository.buscarParaAtualizarEstoque(pedido.idProduto())
                .orElseThrow(() -> new NoSuchElementException("Produto não encontrado."));

        int quantidade = pedido.quantidade();

        if (pedido.tipo() == TipoMovimentacao.ENTRADA) {
            produto.setQuantidade(produto.getQuantidade() + quantidade);
        } else {
            // Saída maior que o estoque não pode (o estoque nunca fica negativo)
            if (quantidade > produto.getQuantidade()) {
                throw new IllegalStateException("Estoque insuficiente para \"" + produto.getNome()
                        + "\": disponível " + produto.getQuantidade() + ", solicitado " + quantidade + ".");
            }
            produto.setQuantidade(produto.getQuantidade() - quantidade);
        }
        produtoRepository.save(produto); // Grava o novo saldo

        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setTipo(pedido.tipo());
        movimentacao.setQuantidade(quantidade);
        movimentacao.setProduto(produto);
        movimentacao.setUsuario(usuarioService.buscarPorLogin(loginLogado)); // Usuário logado, automático
        // A data e hora são preenchidas sozinhas pelo @PrePersist do model
        return movimentacaoRepository.save(movimentacao);
    }

    // RF07: histórico com as movimentações mais recentes primeiro
    // (se vier o id de um produto, mostra só o histórico dele)
    @Transactional(readOnly = true)
    public List<Movimentacao> historico(Long idProduto) {
        if (idProduto == null) {
            return movimentacaoRepository.findAllByOrderByDataHoraDesc();
        }
        return movimentacaoRepository.findByProdutoIdOrderByDataHoraDesc(idProduto);
    }
}
