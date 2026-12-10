
package com.techtrio.ecommerce.modelo.pagamento;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.techtrio.ecommerce.excecao.PagamentoRecusadoException;

class CoberturaPagamentoTest {

    @Test
    void deveValidarValorDoPagamento() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pix(null, "chave"));

        assertThrows(IllegalArgumentException.class,
                () -> new Pix(BigDecimal.ZERO, "chave"));

        assertThrows(IllegalArgumentException.class,
                () -> new Pix(new BigDecimal("-10"), "chave"));
    }

    @Test
    void deveValidarDadosGeraisDoPix() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pix(new BigDecimal("100"), null));

        assertThrows(IllegalArgumentException.class,
                () -> new Pix(new BigDecimal("100"), " "));
    }

    @Test
    void deveRetornarInformacoesDoPix() {
        Pix pix = new Pix(new BigDecimal("100"), "teste@email.com");

        assertEquals("PIX", pix.getTipo());
        assertEquals("Pagamento via PIX", pix.getDetalhe());
        assertEquals("teste@email.com", pix.getChavePix());
        assertTrue(pix.getResumo().contains("PENDENTE"));
        assertNotNull(pix.getDataDoPagamento());
        assertEquals(LocalDate.now(), pix.getDataDoPagamento());
    }

    @Test
    void pixNaoDeveProcessarValorDiferenteOuNulo() {
        Pix pix = new Pix(new BigDecimal("100"), "chave");

        assertFalse(pix.processar(new BigDecimal("90")));
        assertFalse(pix.processar(null));
        assertEquals("PENDENTE", pix.getSituacao());
    }

    @Test
    void boletoNaoDeveProcessarValorDiferenteOuNulo() {
        Boleto boleto = new Boleto(new BigDecimal("100"), "123456");

        assertFalse(boleto.processar(new BigDecimal("90")));
        assertFalse(boleto.processar(null));
        assertEquals("PENDENTE", boleto.getSituacao());
    }

    @Test
    void deveRetornarInformacoesDoBoleto() {
        Boleto boleto = new Boleto(new BigDecimal("100"), "123456");

        assertEquals("BOLETO", boleto.getTipo());
        assertEquals("Boleto gerado - aguardando pagamento",
                boleto.getDetalhe());
        assertEquals("123456", boleto.getCodigoBarras());
        assertTrue(boleto.getResumo().contains("PENDENTE"));
    }

    @Test
    void cartaoNaoDeveProcessarValorDiferenteOuNulo()
            throws PagamentoRecusadoException {

        CartaoCredito cartao = new CartaoCredito(
                new BigDecimal("100"),
                "1234",
                "Diogo",
                "Visa",
                1
        );

        assertFalse(cartao.processar(new BigDecimal("90")));
        assertFalse(cartao.processar(null));
        assertEquals("PENDENTE", cartao.getSituacao());
    }

    @Test
    void deveRetornarInformacoesDoCartao() {
        CartaoCredito cartao = new CartaoCredito(
                new BigDecimal("100"),
                "1234",
                "Diogo",
                "Visa",
                2
        );

        assertEquals("CARTAO", cartao.getTipo());
        assertEquals("Visa - 2 parcelas", cartao.getDetalhe());
        assertTrue(cartao.getResumo().contains("Visa"));
    }

    @Test
    void deveValidarDadosNulosDoCartao() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100"), null, "Diogo", "Visa", 1
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100"), "1234", null, "Visa", 1
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100"), "1234", "Diogo", null, 1
                ));
    }

    @Test
    void deveValidarLimitesDasParcelasDoCartao() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100"), "1234", "Diogo", "Visa", -1
                ));

        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("100"), "1234", "Diogo", "Visa", 13
                ));

        assertDoesNotThrow(() -> new CartaoCredito(
                new BigDecimal("120"),
                "1234",
                "Diogo",
                "Visa",
                12
        ));
    }

    @Test
    void deveValidarValorMinimoDaParcela() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartaoCredito(
                        new BigDecimal("99.94"),
                        "1234",
                        "Diogo",
                        "Visa",
                        10
                ));
    }

    @Test
    void dinheiroNaoDeveProcessarValorDiferenteOuNulo() {
        Dinheiro dinheiro = new Dinheiro(
                new BigDecimal("100"),
                new BigDecimal("120")
        );

        assertFalse(dinheiro.processar(new BigDecimal("90")));
        assertFalse(dinheiro.processar(null));
        assertEquals("PENDENTE", dinheiro.getSituacao());
    }

    @Test
    void naoDeveCriarDinheiroComValorRecebidoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Dinheiro(
                        new BigDecimal("100"),
                        new BigDecimal("-1")
                ));
    }

    @Test
    void deveRetornarInformacoesDoDinheiro() {
        Dinheiro dinheiro = new Dinheiro(
                new BigDecimal("80"),
                new BigDecimal("100")
        );

        assertEquals("DINHEIRO", dinheiro.getTipo());
        assertTrue(dinheiro.getDetalhe().contains("Troco"));
        assertEquals(new BigDecimal("100"), dinheiro.getValorRecebido());
        assertTrue(dinheiro.getResumo().contains("PENDENTE"));
    }
}
