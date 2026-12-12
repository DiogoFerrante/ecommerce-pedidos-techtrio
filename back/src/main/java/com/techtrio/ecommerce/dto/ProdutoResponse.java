package com.techtrio.ecommerce.dto;

import java.math.BigDecimal;

import com.techtrio.ecommerce.entidade.ProdutoEntity;

public record ProdutoResponse(
        Long id,
        String codigo,
        String nome,
        BigDecimal preco,
        int quantidadeEmEstoque) {

    public static ProdutoResponse de(ProdutoEntity p) {
        return new ProdutoResponse(
                p.getId(),
                p.getCodigo(),
                p.getNome(),
                p.getPreco(),
                p.getQuantidadeEmEstoque());
    }
}
