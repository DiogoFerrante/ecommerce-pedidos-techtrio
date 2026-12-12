package com.techtrio.ecommerce.dto;

public record DashboardResponse(
        long totalProdutos,
        long totalClientes,
        long totalPedidos,
        long totalPagamentos) {
}
