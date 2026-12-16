package br.com.estoque.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.estoque.model.Produto; // Importa a classe Produto
import br.com.estoque.service.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController // Responde com JSON
@RequestMapping("/api/produtos") // Endereço base deste controller
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService produtoService;

    // GET /api/produtos  ou  GET /api/produtos?nome=mouse (pesquisa por nome - RF05)
    @GetMapping
    public List<Produto> listar(@RequestParam(required = false) String nome) {
        return produtoService.listar(nome);
    }

    // GET /api/produtos/1
    @GetMapping("/{id}")
    public Produto buscar(@PathVariable Long id) {
        return produtoService.buscarPorId(id);
    }

    // POST /api/produtos  (o usuário responsável é o logado: a tela não envia)
    // Exemplo de corpo: {"nome":"Mouse","quantidade":10,"preco":59.90,"categoria":{"id":1}}
    @PostMapping
    public ResponseEntity<Produto> cadastrar(@Valid @RequestBody Produto produto, Authentication autenticacao) {
        Produto salvo = produtoService.cadastrar(produto, autenticacao.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo); // 201 = criado
    }

    // PUT /api/produtos/1
    @PutMapping("/{id}")
    public Produto atualizar(@PathVariable Long id, @Valid @RequestBody Produto produto) {
        return produtoService.atualizar(id, produto);
    }

    // DELETE /api/produtos/1  (409 se o produto tiver movimentações)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        produtoService.excluir(id);
        return ResponseEntity.noContent().build(); // 204 = sem conteúdo
    }
}
