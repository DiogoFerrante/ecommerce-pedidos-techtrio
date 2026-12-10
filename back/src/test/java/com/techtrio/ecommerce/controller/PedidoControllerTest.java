
package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.servico.PedidoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    @InjectMocks
    private PedidoController pedidoController;

    private ClienteEntity criarCliente() {
        ClienteEntity cliente = new ClienteEntity();
        cliente.setNome("Diogo Ferrante");
        cliente.setDocumento("12345678900");
        cliente.setEmail("diogo@email.com");
        cliente.setTelefone("16999999999");
        cliente.setEndereco("Rua das Flores");
        return cliente;
    }

    private ProdutoEntity criarProduto() {
        ProdutoEntity produto = new ProdutoEntity();
        produto.setCodigo("PROD001");
        produto.setNome("Teclado");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEmEstoque(10);
        return produto;
    }

    @Test
    void deveListarPedidos() {

        when(pedidoRepository.findAll()).thenReturn(List.of());
        when(clienteRepository.findAll()).thenReturn(List.of());
        when(produtoRepository.findAll()).thenReturn(List.of());

        String pagina = pedidoController.listar(model);

        assertEquals("pedidos", pagina);

        verify(model).addAttribute("pedidos", List.of());
        verify(model).addAttribute("clientes", List.of());
        verify(model).addAttribute("produtos", List.of());
    }

    @Test
    void deveCadastrarPedidoComSucesso() {

        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(criarCliente()));

        when(produtoRepository.findByCodigo("PROD001"))
                .thenReturn(Optional.of(criarProduto()));

        String resultado = pedidoController.cadastrar(
                "PED001",
                "12345678900",
                "PROD001",
                2,
                "2026-12-10",
                redirectAttributes
        );

        assertEquals("redirect:/pedidos", resultado);

        verify(pedidoService).cadastrar(any(Pedido.class));

        verify(redirectAttributes).addFlashAttribute(
                "sucesso",
                "Pedido cadastrado com sucesso!"
        );
    }

    @Test
    void deveTratarClienteNaoEncontrado() {

        when(clienteRepository.findByDocumento("00000000000"))
                .thenReturn(Optional.empty());

        String resultado = pedidoController.cadastrar(
                "PED002",
                "00000000000",
                "PROD001",
                1,
                "2026-12-10",
                redirectAttributes
        );

        assertEquals("redirect:/pedidos", resultado);

        verify(pedidoService, never()).cadastrar(any(Pedido.class));

        verify(redirectAttributes).addFlashAttribute(
                eq("erro"),
                contains("Cliente")
        );
    }

    @Test
    void deveTratarProdutoNaoEncontrado() {

        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(criarCliente()));

        when(produtoRepository.findByCodigo("INVALIDO"))
                .thenReturn(Optional.empty());

        String resultado = pedidoController.cadastrar(
                "PED003",
                "12345678900",
                "INVALIDO",
                1,
                "2026-12-10",
                redirectAttributes
        );

        assertEquals("redirect:/pedidos", resultado);

        verify(pedidoService, never()).cadastrar(any(Pedido.class));

        verify(redirectAttributes).addFlashAttribute(
                eq("erro"),
                contains("Produto")
        );
    }

    @Test
    void deveTratarErroAoCadastrarPedido() {

        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(criarCliente()));

        when(produtoRepository.findByCodigo("PROD001"))
                .thenReturn(Optional.of(criarProduto()));

        doThrow(new RuntimeException("Erro de cadastro"))
                .when(pedidoService)
                .cadastrar(any(Pedido.class));

        String resultado = pedidoController.cadastrar(
                "PED004",
                "12345678900",
                "PROD001",
                2,
                "2026-12-10",
                redirectAttributes
        );

        assertEquals("redirect:/pedidos", resultado);

        verify(redirectAttributes).addFlashAttribute(
                eq("erro"),
                contains("Erro de cadastro")
        );
    }
}
