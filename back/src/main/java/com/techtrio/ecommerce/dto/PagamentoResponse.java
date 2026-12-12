package com.techtrio.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.techtrio.ecommerce.entidade.PagamentoEntity;

public record PagamentoResponse(
        Long id,
        Long pedidoId,
        String tipo,
        BigDecimal valor,
        LocalDate dataDoPagamento,
        String situacao,
        String comprovante,
        String detalhe) {

    public static PagamentoResponse de(PagamentoEntity p) {
        return new PagamentoResponse(
                p.getId(),
                p.getPedido() != null ? p.getPedido().getId() : null,
                p.getTipo(),
                p.getValor(),
                p.getDataDoPagamento(),
                p.getSituacao(),
                p.getComprovante(),
                p.getDetalhe());
    }
}
