package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.techtrio.ecommerce.dto.PagamentoRequest;
import com.techtrio.ecommerce.dto.PagamentoResponse;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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

        PagamentoEntity pagamento = new PagamentoEntity();
        pagamento.setId(10L);
        pagamento.setPedido(criarPedido());
        pagamento.setSituacao("PAGO");

        when(pagamentoService.processarPagamento(
                any(Pedido.class),
                any(PedidoEntity.class),
                any()
        )).thenReturn(pagamento);
    }

    private PagamentoRequest request(
            String tipo, String chavePix, String codigoBarras,
            String numeroCartao, String nomeTitular, String bandeira,
            Integer parcelas, BigDecimal valorRecebido) {

        return new PagamentoRequest(
                1L, tipo, chavePix, codigoBarras, numeroCartao,
                nomeTitular, bandeira, parcelas, valorRecebido);
    }

    private void verificarProcessado() throws Exception {
        verify(pagamentoService).processarPagamento(
                any(Pedido.class),
                any(PedidoEntity.class),
                any()
        );
    }

    private void verificarNaoProcessado() throws Exception {
        verify(pagamentoService, never()).processarPagamento(
                any(),
                any(),
                any()
        );
    }

    @Test
    void deveListarPagamentos() {

        PagamentoEntity pagamento = new PagamentoEntity();
        pagamento.setId(10L);
        pagamento.setPedido(criarPedido());
        pagamento.setTipo("PIX");
        pagamento.setValor(new BigDecimal("100.00"));
        pagamento.setDataDoPagamento(LocalDate.of(2026, 12, 10));
        pagamento.setSituacao("PAGO");

        when(pagamentoRepository.findAll()).thenReturn(List.of(pagamento));

        List<PagamentoResponse> resposta = pagamentoController.listar();

        assertEquals(1, resposta.size());
        assertEquals(1L, resposta.get(0).pedidoId());
        assertEquals("PIX", resposta.get(0).tipo());
        assertEquals("PAGO", resposta.get(0).situacao());
    }

    @Test
    void deveProcessarPagamentoPix() throws Exception {

        prepararPedido();

        PagamentoResponse resposta = pagamentoController.processar(
                request("PIX", "diogo@email.com", null, null, null, null,
                        null, null));

        assertEquals("PAGO", resposta.situacao());
        verificarProcessado();
    }

    @Test
    void deveProcessarPagamentoBoleto() throws Exception {

        prepararPedido();

        pagamentoController.processar(
                request("BOLETO", null, "12345678901234567890", null, null,
                        null, null, null));

        verificarProcessado();
    }

    @Test
    void deveProcessarPagamentoCartao() throws Exception {

        prepararPedido();

        pagamentoController.processar(
                request("CARTAO", null, null, "1234", "Diogo Ferrante",
                        "Visa", 1, null));

        verificarProcessado();
    }

    @Test
    void deveUsarUmaParcelaQuandoNaoInformada() throws Exception {

        prepararPedido();

        pagamentoController.processar(
                request("CARTAO", null, null, "1234", "Diogo Ferrante",
                        "Visa", null, null));

        verificarProcessado();
    }

    @Test
    void deveProcessarPagamentoDinheiro() throws Exception {

        prepararPedido();

        pagamentoController.processar(
                request("DINHEIRO", null, null, null, null, null, null,
                        new BigDecimal("150.00")));

        verificarProcessado();
    }

    @Test
    void deveExigirPedido() throws Exception {

        PagamentoRequest semPedido = new PagamentoRequest(
                null, "PIX", "chave", null, null, null, null, null, null);

        assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoController.processar(semPedido)
        );

        verificarNaoProcessado();
    }

    @Test
    void deveExigirFormaDePagamento() throws Exception {

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoController.processar(
                        request(" ", null, null, null, null, null, null, null))
        );

        assertTrue(e.getMessage().contains("forma de pagamento"));

        verificarNaoProcessado();
    }

    @Test
    void deveTratarPedidoNaoEncontrado() throws Exception {

        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoController.processar(
                        request("PIX", "diogo@email.com", null, null, null,
                                null, null, null))
        );

        assertTrue(e.getMessage().contains("Pedido"));

        verificarNaoProcessado();
    }

    @Test
    void deveTratarPedidoSemItens() throws Exception {

        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.of(criarPedido()));

        when(itemPedidoRepository.findByPedidoId(1L))
                .thenReturn(List.of());

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoController.processar(
                        request("PIX", "diogo@email.com", null, null, null,
                                null, null, null))
        );

        assertTrue(e.getMessage().contains("não possui itens"));

        verificarNaoProcessado();
    }

    @Test
    @MockitoSettings(strictness = Strictness.LENIENT)
    void deveTratarFormaDePagamentoInvalida() throws Exception {

        prepararPedido();

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoController.processar(
                        request("INVALIDO", null, null, null, null, null,
                                null, null))
        );

        assertTrue(e.getMessage().contains("pagamento"));

        verificarNaoProcessado();
    }
}
