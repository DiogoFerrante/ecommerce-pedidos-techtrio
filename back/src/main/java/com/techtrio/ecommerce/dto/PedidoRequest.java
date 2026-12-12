package com.techtrio.ecommerce.dto;

import java.util.List;

/**
 * Corpo do POST /api/pedidos.
 * "data" no formato ISO (AAAA-MM-DD).
 */
public record PedidoRequest(
        String numero,
        String documentoCliente,
        String data,
        List<ItemPedidoRequest> itens) {
}
