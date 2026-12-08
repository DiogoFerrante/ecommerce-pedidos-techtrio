
package com.techtrio.ecommerce.modelo.pagamento;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.techtrio.ecommerce.excecao.PagamentoRecusadoException;

class FormasPagamentoTest {

    // =========================
    // TESTES DE BOLETO
    // =========================

    @Test
    void deveCriarBoletoComSucesso() {
        Boleto boleto = new Boleto(
                new BigDecimal("100.00"),
                "123456789"
        );

        assertEquals("123456789", boleto.getCodigoBarras());
        assertEquals("PENDENTE", boleto.getSituacao());
        assertTrue(boleto.getComprovante().startsWith("BOLETO-"));
        assertTrue(boleto.getDescricao().contains("123456789"));
        assertTrue(boleto.getResumo().contains("Boleto"));
    }

    @Test
    void naoDeveCriarBoletoComCodigoVazio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Boleto(new BigDecimal("100.00"), ""));
    }

    @Test
    void naoDeveCriarBoletoComCodigoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Boleto(new BigDecimal("100.00"), null));
    }

    @Test
    void boletoDevePermanecerPendenteAoProcessar() {
        Boleto boleto = new Boleto(
                new BigDecimal("100.00"),
                "123456789"
        );

        assertFalse(boleto.processar(new BigDecimal("100.00")));
        assertEquals("PENDENTE", boleto.getSituacao());
    }

    // =========================
    // TESTES DE CARTAO
    // =========================

    @Test
    void deveCriarCartaoComSucesso() {
        CartaoCredito cartao = new CartaoCredito(
                new BigDecimal("120.00"),
                "123456789",
                "Diogo",
                "Visa",
                3
        );

        assertEquals("123456789", cartao.getNumero());
        assertEquals("Diogo", cartao.getNomeTitular());
        assertEquals("Visa", cartao.getBandeira());
        assertEquals(3, cartao.getParcelas());
        assertTrue(cartao.getComprovante().startsWith("CARTAO-"));
        assertTrue(cartao.getDescricao().contains("Visa"));
        assertTrue(cartao.getResumo().contains("Parcelas: 3"));
    }

    @Test
    void naoDeveCriarCartaoComNumeroVazio() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100.00"), "", "Diogo", "Visa", 1
                ));
    }

    @Test
    void naoDeveCriarCartaoComTitularVazio() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100.00"), "1234", "", "Visa", 1
                ));
    }

    @Test
    void naoDeveCriarCartaoComBandeiraVazia() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100.00"), "1234", "Diogo", "", 1
                ));
    }

    @Test
    void naoDeveCriarCartaoComParcelasInvalidas() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100.00"), "1234", "Diogo", "Visa", 0
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100.00"), "1234", "Diogo", "Visa", 13
                ));
    }

    @Test
    void naoDeveCriarCartaoComParcelaMenorQueDezReais() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100.00"), "1234", "Diogo", "Visa", 11
                ));
    }

    @Test
    void deveProcessarCartaoComSucesso() throws PagamentoRecusadoException {
        CartaoCredito cartao = new CartaoCredito(
                new BigDecimal("100.00"),
                "123456",
                "Diogo",
                "Mastercard",
                2
        );

        assertTrue(cartao.processar(new BigDecimal("100.00")));
        assertEquals("PAGO", cartao.getSituacao());
    }

    @Test
    void deveRecusarCartaoComNumeroBloqueado() {
        CartaoCredito cartao = new CartaoCredito(
                new BigDecimal("100.00"),
                "0000",
                "Diogo",
                "Visa",
                1
        );

        assertThrows(PagamentoRecusadoException.class,
                () -> cartao.processar(new BigDecimal("100.00")));
    }

    // =========================
    // TESTES DE DINHEIRO
    // =========================

    @Test
    void deveCriarPagamentoEmDinheiro() {
        Dinheiro dinheiro = new Dinheiro(
                new BigDecimal("80.00"),
                new BigDecimal("100.00")
        );

        assertEquals(new BigDecimal("100.00"), dinheiro.getValorRecebido());
        assertEquals(new BigDecimal("20.00"), dinheiro.calcularTroco());
        assertTrue(dinheiro.getComprovante().startsWith("DINHEIRO-"));
        assertTrue(dinheiro.getDescricao().contains("Troco"));
        assertTrue(dinheiro.getResumo().contains("Dinheiro"));
    }

    @Test
    void naoDeveCriarDinheiroComValorRecebidoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Dinheiro(
                        new BigDecimal("80.00"), null
                ));
    }

    @Test
    void deveProcessarPagamentoEmDinheiroComSucesso() {
        Dinheiro dinheiro = new Dinheiro(
                new BigDecimal("80.00"),
                new BigDecimal("100.00")
        );

        assertTrue(dinheiro.processar(new BigDecimal("80.00")));
        assertEquals("PAGO", dinheiro.getSituacao());
    }

    @Test
    void naoDeveAprovarPagamentoComDinheiroInsuficiente() {
        Dinheiro dinheiro = new Dinheiro(
                new BigDecimal("100.00"),
                new BigDecimal("80.00")
        );

        assertFalse(dinheiro.processar(new BigDecimal("100.00")));
        assertEquals("PENDENTE", dinheiro.getSituacao());
    }

    @Test
    void deveCalcularTrocoSemNecessidadeDeTroco() {
        Dinheiro dinheiro = new Dinheiro(
                new BigDecimal("50.00"),
                new BigDecimal("50.00")
        );

        assertEquals(
                0,
                dinheiro.calcularTroco().compareTo(BigDecimal.ZERO)
        );
    }
}
