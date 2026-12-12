package com.techtrio.ecommerce.dto;

import java.math.BigDecimal;

public record ProdutoRequest(
        String codigo,
        String nome,
        BigDecimal preco,
        Integer quantidadeEmEstoque) {
}
