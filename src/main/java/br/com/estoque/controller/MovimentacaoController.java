package br.com.estoque.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.estoque.dto.MovimentacaoRequest;
import br.com.estoque.model.Movimentacao; // Importa a classe Movimentacao
import br.com.estoque.service.MovimentacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController // Responde com JSON
@RequestMapping("/api/movimentacoes") // Endereço base deste controller
@RequiredArgsConstructor
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    // POST /api/movimentacoes  (RF06)
    // Exemplo de corpo: {"idProduto":1,"tipo":"ENTRADA","quantidade":5}
    @PostMapping
    public ResponseEntity<Movimentacao> registrar(@Valid @RequestBody MovimentacaoRequest pedido,
            Authentication autenticacao) {
        Movimentacao salva = movimentacaoService.registrar(pedido, autenticacao.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(salva); // 201 = criado
    }
}
