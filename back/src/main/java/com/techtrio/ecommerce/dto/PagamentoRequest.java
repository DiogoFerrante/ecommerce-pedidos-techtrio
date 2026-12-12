package com.techtrio.ecommerce.dto;

import java.math.BigDecimal;

/**
 * Corpo do POST /api/pagamentos.
 * "tipo": PIX, BOLETO, CARTAO ou DINHEIRO. Os demais campos dependem do tipo.
 */
public record PagamentoRequest(
        Long pedidoId,
        String tipo,
        String chavePix,
        String codigoBarras,
        String numeroCartao,
        String nomeTitular,
        String bandeira,
        Integer parcelas,
        BigDecimal valorRecebido) {
}
