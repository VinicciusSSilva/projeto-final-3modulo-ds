package br.com.estoque.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.estoque.model.Movimentacao; // Importa a classe Movimentacao
import br.com.estoque.service.MovimentacaoService;
import lombok.RequiredArgsConstructor;

@RestController // Responde com JSON
@RequestMapping("/api/historico") // Endereço base deste controller
@RequiredArgsConstructor
public class HistoricoController {

    private final MovimentacaoService movimentacaoService;

    // GET /api/historico  ou  GET /api/historico?idProduto=1  (RF07, mais recentes primeiro)
    @GetMapping
    public List<Movimentacao> historico(@RequestParam(required = false) Long idProduto) {
        return movimentacaoService.historico(idProduto);
    }
}
