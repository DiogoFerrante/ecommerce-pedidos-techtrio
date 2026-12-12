package com.techtrio.ecommerce.dto;

import java.time.LocalDate;

import com.techtrio.ecommerce.entidade.PedidoEntity;

public record PedidoResponse(
        Long id,
        String numero,
        String clienteNome,
        String clienteDocumento,
        LocalDate data,
        String situacao) {

    public static PedidoResponse de(PedidoEntity p) {
        return new PedidoResponse(
                p.getId(),
                p.getNumero(),
                p.getCliente().getNome(),
                p.getCliente().getDocumento(),
                p.getData(),
                p.getSituacao());
    }
}
