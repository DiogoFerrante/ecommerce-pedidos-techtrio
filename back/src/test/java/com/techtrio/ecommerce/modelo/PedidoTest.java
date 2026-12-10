
package com.techtrio.ecommerce.modelo;

import com.techtrio.ecommerce.excecao.EstoqueInsuficienteException;
import com.techtrio.ecommerce.excecao.PedidoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {

    private Cliente criarCliente() {
        return new Cliente(
                "Ana",
                "12345678900",
                "ana@email.com",
                "16999999999",
                "Rua Teste"
        );
    }

    private Produto criarProduto() {
        return new Produto(
                "P001",
                "Notebook",
                new BigDecimal("3000.00"),
                10
        );
    }

    @Test
    void deveCalcularValorTotalComDoisItens()
            throws EstoqueInsuficienteException, PedidoInvalidoException {

        Produto notebook = criarProduto();

        Produto mouse = new Produto(
                "P002",
                "Mouse",
                new BigDecimal("100.00"),
                10
        );

        Pedido pedido = new Pedido(
                "PED001",
                criarCliente(),
                "07/10/2026",
                "ABERTO"
        );

        pedido.adicionarItem(notebook, 2);
        pedido.adicionarItem(mouse, 3);

        BigDecimal totalEsperado = new BigDecimal("6300.00");

        assertEquals(
                0,
                pedido.calcularValorTotal().compareTo(totalEsperado)
        );
    }

    @Test
    void deveImpedirCriacaoComClienteNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Pedido("PED001", null, "10/12/2026", "ABERTO")
        );
    }

    @Test
    void deveImpedirNumeroNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Pedido(null, criarCliente(), "10/12/2026", "ABERTO")
        );
    }

    @Test
    void deveImpedirNumeroVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Pedido("   ", criarCliente(), "10/12/2026", "ABERTO")
        );
    }

    @Test
    void deveRemoverEspacosDasPontasDoNumero() {

        Pedido pedido = new Pedido(
                " PED001 ",
                criarCliente(),
                "10/12/2026",
                "ABERTO"
        );

        assertEquals("PED001", pedido.getNumero());
    }

    @Test
    void deveImpedirProdutoNulo()
            throws EstoqueInsuficienteException, PedidoInvalidoException {

        Pedido pedido = new Pedido(
                "PED001",
                criarCliente(),
                "10/12/2026",
                "ABERTO"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> pedido.adicionarItem(null, 1)
        );
    }

    @Test
    void deveImpedirAdicionarItemEmPedidoPago() {

        Pedido pedido = new Pedido(
                "PED001",
                criarCliente(),
                "10/12/2026",
                "PAGO"
        );

        assertThrows(
                PedidoInvalidoException.class,
                () -> pedido.adicionarItem(criarProduto(), 1)
        );
    }

    @Test
    void deveIniciarComListaDeItensVazia() {

        Pedido pedido = new Pedido(
                "PED001",
                criarCliente(),
                "10/12/2026",
                "ABERTO"
        );

        assertTrue(pedido.getItens().isEmpty());
        assertEquals(BigDecimal.ZERO, pedido.calcularValorTotal());
    }

    @Test
    void deveRetornarListaDeItensSomenteParaLeitura()
            throws EstoqueInsuficienteException, PedidoInvalidoException {

        Pedido pedido = new Pedido(
                "PED001",
                criarCliente(),
                "10/12/2026",
                "ABERTO"
        );

        pedido.adicionarItem(criarProduto(), 1);

        List<ItemPedido> itens = pedido.getItens();

        assertEquals(1, itens.size());

        assertThrows(
                UnsupportedOperationException.class,
                itens::clear
        );
    }

    @Test
    void deveAlterarSituacaoDoPedido() {

        Pedido pedido = new Pedido(
                "PED001",
                criarCliente(),
                "10/12/2026",
                "ABERTO"
        );

        pedido.setSituacao("PAGO");

        assertEquals("PAGO", pedido.getSituacao());
    }

    @Test
    void deveRepresentarPedidoComoTexto() {

        Pedido pedido = new Pedido(
                "PED001",
                criarCliente(),
                "10/12/2026",
                "ABERTO"
        );

        String resultado = pedido.toString();

        assertTrue(resultado.contains("PED001"));
        assertTrue(resultado.contains("Ana"));
        assertTrue(resultado.contains("valorTotal=0"));
    }
}
