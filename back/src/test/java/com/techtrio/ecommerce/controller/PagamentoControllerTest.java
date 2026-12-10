
package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.entidade.ItemPedidoEntity;
import com.techtrio.ecommerce.entidade.PagamentoEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.repositorio.ItemPedidoRepository;
import com.techtrio.ecommerce.repositorio.PagamentoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.servico.PagamentoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagamentoControllerTest {

    @Mock
    private PagamentoService pagamentoService;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ItemPedidoRepository itemPedidoRepository;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    @InjectMocks
    private PagamentoController pagamentoController;

    private PedidoEntity criarPedido() {

        ClienteEntity cliente = new ClienteEntity();
        cliente.setNome("Diogo Ferrante");
        cliente.setDocumento("12345678900");
        cliente.setEmail("diogo@email.com");
        cliente.setTelefone("16999999999");
        cliente.setEndereco("Rua das Flores");

        PedidoEntity pedido = new PedidoEntity();
        pedido.setId(1L);
        pedido.setNumero("PED001");
        pedido.setCliente(cliente);
        pedido.setData(LocalDate.of(2026, 12, 10));
        pedido.setSituacao("PENDENTE");

        return pedido;
    }

    private ItemPedidoEntity criarItem() {

        ProdutoEntity produto = new ProdutoEntity();
        produto.setCodigo("PROD001");
        produto.setNome("Teclado");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEmEstoque(10);

        ItemPedidoEntity item = new ItemPedidoEntity();
        item.setProduto(produto);
        item.setQuantidade(1);
        item.setPreco(new BigDecimal("100.00"));

        return item;
    }

    private void prepararPedido() throws Exception {

        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.of(criarPedido()));

        when(itemPedidoRepository.findByPedidoId(1L))
                .thenReturn(List.of(criarItem()));

        PagamentoEntity pagamento = mock(PagamentoEntity.class);

        when(pagamento.getSituacao()).thenReturn("PAGO");

        when(pagamentoService.processarPagamento(
                any(Pedido.class),
                any(PedidoEntity.class),
                any()
        )).thenReturn(pagamento);
    }

    @Test
    void deveListarPagamentos() throws Exception {

        when(pagamentoRepository.findAll()).thenReturn(List.of());
        when(pedidoRepository.findAll()).thenReturn(List.of());

        String pagina = pagamentoController.listar(model);

        assertEquals("pagamentos", pagina);

        verify(model).addAttribute("pagamentos", List.of());
        verify(model).addAttribute("pedidos", List.of());
    }

    @Test
    void deveProcessarPagamentoPix() throws Exception {

        prepararPedido();

        String resultado = pagamentoController.processar(
                1L,
                "PIX",
                "diogo@email.com",
                null,
                null,
                null,
                null,
                null,
                null,
                redirectAttributes
        );

        assertEquals("redirect:/pagamentos", resultado);

        verify(pagamentoService).processarPagamento(
                any(Pedido.class),
                any(PedidoEntity.class),
                any()
        );

        verify(redirectAttributes).addFlashAttribute(
                eq("sucesso"),
                contains("PAGO")
        );
    }

    @Test
    void deveProcessarPagamentoBoleto() throws Exception {

        prepararPedido();

        String resultado = pagamentoController.processar(
                1L,
                "BOLETO",
                null,
                "12345678901234567890",
                null,
                null,
                null,
                null,
                null,
                redirectAttributes
        );

        assertEquals("redirect:/pagamentos", resultado);

        verify(pagamentoService).processarPagamento(
                any(Pedido.class),
                any(PedidoEntity.class),
                any()
        );
    }

    @Test
    void deveProcessarPagamentoCartao() throws Exception {

        prepararPedido();

        String resultado = pagamentoController.processar(
                1L,
                "CARTAO",
                null,
                null,
                "1234",
                "Diogo Ferrante",
                "Visa",
                1,
                null,
                redirectAttributes
        );

        assertEquals("redirect:/pagamentos", resultado);

        verify(pagamentoService).processarPagamento(
                any(Pedido.class),
                any(PedidoEntity.class),
                any()
        );
    }

    @Test
    void deveProcessarPagamentoDinheiro() throws Exception {

        prepararPedido();

        String resultado = pagamentoController.processar(
                1L,
                "DINHEIRO",
                null,
                null,
                null,
                null,
                null,
                null,
                new BigDecimal("150.00"),
                redirectAttributes
        );

        assertEquals("redirect:/pagamentos", resultado);

        verify(pagamentoService).processarPagamento(
                any(Pedido.class),
                any(PedidoEntity.class),
                any()
        );
    }

    @Test
    void deveTratarPedidoNaoEncontrado() throws Exception {

        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.empty());

        String resultado = pagamentoController.processar(
                1L,
                "PIX",
                "diogo@email.com",
                null,
                null,
                null,
                null,
                null,
                null,
                redirectAttributes
        );

        assertEquals("redirect:/pagamentos", resultado);

        verify(pagamentoService, never()).processarPagamento(
                any(),
                any(),
                any()
        );

        verify(redirectAttributes).addFlashAttribute(
                eq("erro"),
                contains("Pedido")
        );
    }

    @Test
    void deveTratarPedidoSemItens() throws Exception {

        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.of(criarPedido()));

        when(itemPedidoRepository.findByPedidoId(1L))
                .thenReturn(List.of());

        String resultado = pagamentoController.processar(
                1L,
                "PIX",
                "diogo@email.com",
                null,
                null,
                null,
                null,
                null,
                null,
                redirectAttributes
        );

        assertEquals("redirect:/pagamentos", resultado);

        verify(pagamentoService, never()).processarPagamento(
                any(),
                any(),
                any()
        );

        verify(redirectAttributes).addFlashAttribute(
                eq("erro"),
                contains("não possui itens")
        );
    }

    @Test
    @MockitoSettings(strictness = Strictness.LENIENT)
    void deveTratarFormaDePagamentoInvalida() throws Exception {

        prepararPedido();

        String resultado = pagamentoController.processar(
                1L,
                "INVALIDO",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                redirectAttributes
        );

        assertEquals("redirect:/pagamentos", resultado);

        verify(pagamentoService, never()).processarPagamento(
                any(),
                any(),
                any()
        );

        verify(redirectAttributes).addFlashAttribute(
                eq("erro"),
                contains("pagamento")
        );
    }
}
