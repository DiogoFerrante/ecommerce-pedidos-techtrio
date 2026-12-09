
package com.techtrio.ecommerce.modelo.pagamento;

import java.math.BigDecimal;

public class Dinheiro extends FormaPagamento {

    private BigDecimal valorRecebido;

    public Dinheiro(BigDecimal valor, BigDecimal valorRecebido) {
        super(valor);

        if (valorRecebido == null) {
            throw new IllegalArgumentException(
                    "O valor recebido é obrigatório."
            );
        }

        if (valorRecebido.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "O valor recebido não pode ser negativo."
            );
        }

        this.valorRecebido = valorRecebido;
    }

    @Override
    public boolean processar(BigDecimal valor) {

        if (valor == null || getValor().compareTo(valor) != 0) {
            return false;
        }

        if (valorRecebido.compareTo(valor) < 0) {
            return false;
        }

        setSituacao("PAGO");

        return true;
    }

    @Override
    public String getComprovante() {
        return "DINHEIRO-" + System.currentTimeMillis();
    }

    @Override
    public String getDescricao() {
        return "Dinheiro - Recebido: R$ " + valorRecebido
                + " - Troco: R$ " + calcularTroco();
    }

    @Override
    public String getResumo() {
        return "Pagamento em Dinheiro"
                + " - Valor: R$ " + getValor()
                + " - Recebido: R$ " + valorRecebido
                + " - Troco: R$ " + calcularTroco()
                + " - Situação: " + getSituacao();
    }

    @Override
    public String getTipo() {
        return "DINHEIRO";
    }

    @Override
    public String getDetalhe() {
        return "Recebido: R$ " + valorRecebido
                + " - Troco: R$ " + calcularTroco();
    }

    public BigDecimal calcularTroco() {
        return valorRecebido.subtract(getValor());
    }

    public BigDecimal getValorRecebido() {
        return valorRecebido;
    }
}
