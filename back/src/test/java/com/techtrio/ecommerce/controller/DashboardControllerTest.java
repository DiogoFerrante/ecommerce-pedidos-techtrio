
package com.techtrio.ecommerce.controller;

import com.techtrio.ecommerce.repositorio.ProdutoRepository;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.repositorio.PagamentoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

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

    @Mock
    private Model model;

    @InjectMocks
    private DashboardController dashboardController;

    @Test
    void deveExibirDashboardComTotais() {

        when(produtoRepository.count()).thenReturn(10L);
        when(clienteRepository.count()).thenReturn(5L);
        when(pedidoRepository.count()).thenReturn(8L);
        when(pagamentoRepository.count()).thenReturn(6L);

        String pagina = dashboardController.dashboard(model);

        assertEquals("dashboard", pagina);

        verify(model).addAttribute("totalProdutos", 10L);
        verify(model).addAttribute("totalClientes", 5L);
        verify(model).addAttribute("totalPedidos", 8L);
        verify(model).addAttribute("totalPagamentos", 6L);
    }

    @Test
    void deveExibirDashboardMesmoSemRegistros() {

        when(produtoRepository.count()).thenReturn(0L);
        when(clienteRepository.count()).thenReturn(0L);
        when(pedidoRepository.count()).thenReturn(0L);
        when(pagamentoRepository.count()).thenReturn(0L);

        String pagina = dashboardController.dashboard(model);

        assertEquals("dashboard", pagina);

        verify(model).addAttribute("totalProdutos", 0L);
        verify(model).addAttribute("totalClientes", 0L);
        verify(model).addAttribute("totalPedidos", 0L);
        verify(model).addAttribute("totalPagamentos", 0L);
    }
}
