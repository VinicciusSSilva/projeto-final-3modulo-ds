package br.com.estoque.dto;

import br.com.estoque.model.TipoMovimentacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Dados que a tela envia para registrar uma entrada ou saída
// (o usuário e a data não vêm da tela: o sistema preenche)
public record MovimentacaoRequest(

        @NotNull(message = "O produto é obrigatório") Long idProduto,

        @NotNull(message = "O tipo de movimentação é obrigatório") TipoMovimentacao tipo,

        @NotNull(message = "A quantidade é obrigatória") @Positive(message = "A quantidade deve ser maior que zero") Integer quantidade) {
}
