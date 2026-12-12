package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.techtrio.ecommerce.dto.ItemPedidoRequest;
import com.techtrio.ecommerce.dto.PedidoRequest;
import com.techtrio.ecommerce.dto.PedidoResponse;
import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;
import com.techtrio.ecommerce.servico.PedidoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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

    private PedidoEntity criarPedidoEntity() {
        PedidoEntity pedido = new PedidoEntity();
        pedido.setId(1L);
        pedido.setNumero("PED001");
        pedido.setCliente(criarCliente());
        pedido.setData(LocalDate.of(2026, 12, 10));
        pedido.setSituacao("PENDENTE");
        return pedido;
    }

    private PedidoRequest criarRequest(
            String numero, String documento, String codigo, Integer quantidade) {

        return new PedidoRequest(
                numero,
                documento,
                "2026-12-10",
                List.of(new ItemPedidoRequest(codigo, quantidade))
        );
    }

    @Test
    void deveListarPedidos() {

        when(pedidoRepository.findAll())
                .thenReturn(List.of(criarPedidoEntity()));

        List<PedidoResponse> resposta = pedidoController.listar();

        assertEquals(1, resposta.size());
        assertEquals("PED001", resposta.get(0).numero());
        assertEquals("Diogo Ferrante", resposta.get(0).clienteNome());
        assertEquals(LocalDate.of(2026, 12, 10), resposta.get(0).data());
    }

    @Test
    void deveCadastrarPedidoComSucesso() throws Exception {

        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(criarCliente()));

        when(produtoRepository.findByCodigo("PROD001"))
                .thenReturn(Optional.of(criarProduto()));

        when(pedidoService.cadastrar(any(Pedido.class)))
                .thenReturn(criarPedidoEntity());

        PedidoResponse resposta = pedidoController.cadastrar(
                criarRequest("PED001", "12345678900", "PROD001", 2));

        assertEquals("PED001", resposta.numero());
        assertEquals("PENDENTE", resposta.situacao());

        verify(pedidoService).cadastrar(any(Pedido.class));
    }

    @Test
    void deveCadastrarPedidoComVariosProdutos() throws Exception {

        ProdutoEntity mouse = new ProdutoEntity();
        mouse.setCodigo("PROD002");
        mouse.setNome("Mouse");
        mouse.setPreco(new BigDecimal("50.00"));
        mouse.setQuantidadeEmEstoque(5);

        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(criarCliente()));

        when(produtoRepository.findByCodigo("PROD001"))
                .thenReturn(Optional.of(criarProduto()));

        when(produtoRepository.findByCodigo("PROD002"))
                .thenReturn(Optional.of(mouse));

        when(pedidoService.cadastrar(any(Pedido.class)))
                .thenReturn(criarPedidoEntity());

        pedidoController.cadastrar(new PedidoRequest(
                "PED001",
                "12345678900",
                "2026-12-10",
                List.of(
                        new ItemPedidoRequest("PROD001", 1),
                        new ItemPedidoRequest("PROD002", 3)
                )
        ));

        verify(pedidoService).cadastrar(argThat(p -> p.getItens().size() == 2));
    }

    @Test
    void deveExigirPeloMenosUmProduto() {

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> pedidoController.cadastrar(new PedidoRequest(
                        "PED005", "12345678900", "2026-12-10", List.of()))
        );

        assertTrue(e.getMessage().contains("pelo menos um produto"));

        verify(pedidoService, never()).cadastrar(any(Pedido.class));
    }

    @Test
    void deveRejeitarQuantidadeInvalida() {

        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(criarCliente()));

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoController.cadastrar(
                        criarRequest("PED006", "12345678900", "PROD001", 0))
        );

        verify(pedidoService, never()).cadastrar(any(Pedido.class));
    }

    @Test
    void deveTratarClienteNaoEncontrado() {

        when(clienteRepository.findByDocumento("00000000000"))
                .thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> pedidoController.cadastrar(
                        criarRequest("PED002", "00000000000", "PROD001", 1))
        );

        assertTrue(e.getMessage().contains("Cliente"));

        verify(pedidoService, never()).cadastrar(any(Pedido.class));
    }

    @Test
    void deveTratarProdutoNaoEncontrado() {

        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(criarCliente()));

        when(produtoRepository.findByCodigo("INVALIDO"))
                .thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> pedidoController.cadastrar(
                        criarRequest("PED003", "12345678900", "INVALIDO", 1))
        );

        assertTrue(e.getMessage().contains("Produto"));

        verify(pedidoService, never()).cadastrar(any(Pedido.class));
    }

    @Test
    void devePropagarErroDoServicoAoCadastrarPedido() {

        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(criarCliente()));

        when(produtoRepository.findByCodigo("PROD001"))
                .thenReturn(Optional.of(criarProduto()));

        when(pedidoService.cadastrar(any(Pedido.class)))
                .thenThrow(new IllegalArgumentException("Erro de cadastro"));

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> pedidoController.cadastrar(
                        criarRequest("PED004", "12345678900", "PROD001", 2))
        );

        assertEquals("Erro de cadastro", e.getMessage());
    }
}
