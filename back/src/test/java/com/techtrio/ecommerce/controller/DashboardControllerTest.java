package com.techtrio.ecommerce.controller;

import com.techtrio.ecommerce.dto.DashboardResponse;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.PagamentoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @InjectMocks
    private DashboardController dashboardController;

    @Test
    void deveRetornarDashboardComTotais() {

        when(produtoRepository.count()).thenReturn(10L);
        when(clienteRepository.count()).thenReturn(5L);
        when(pedidoRepository.count()).thenReturn(8L);
        when(pagamentoRepository.count()).thenReturn(6L);

        DashboardResponse resposta = dashboardController.dashboard();

        assertEquals(10L, resposta.totalProdutos());
        assertEquals(5L, resposta.totalClientes());
        assertEquals(8L, resposta.totalPedidos());
        assertEquals(6L, resposta.totalPagamentos());
    }

    @Test
    void deveRetornarDashboardMesmoSemRegistros() {

        when(produtoRepository.count()).thenReturn(0L);
        when(clienteRepository.count()).thenReturn(0L);
        when(pedidoRepository.count()).thenReturn(0L);
        when(pagamentoRepository.count()).thenReturn(0L);

        DashboardResponse resposta = dashboardController.dashboard();

        assertEquals(0L, resposta.totalProdutos());
        assertEquals(0L, resposta.totalClientes());
        assertEquals(0L, resposta.totalPedidos());
        assertEquals(0L, resposta.totalPagamentos());
    }
}
