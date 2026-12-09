package br.com.estoque.model;

// Os dois tipos possíveis de movimentação (gravados como texto no banco)
public enum TipoMovimentacao {
    ENTRADA, // Aumenta o estoque
    SAIDA // Diminui o estoque
}
