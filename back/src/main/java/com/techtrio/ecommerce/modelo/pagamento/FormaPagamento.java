
package com.techtrio.ecommerce.modelo.pagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class FormaPagamento implements ProcessadorPagamento {

    private BigDecimal valor;
    private LocalDate dataDoPagamento;
    private String situacao;

    public FormaPagamento(BigDecimal valor) {

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O valor deve ser maior que zero."
            );
        }

        this.valor = valor;
        this.dataDoPagamento = LocalDate.now();
        this.situacao = "PENDENTE";
    }

    public abstract String getResumo();

    @Override
    public BigDecimal getValor() {
        return valor;
    }

    @Override
    public LocalDate getDataDoPagamento() {
        return dataDoPagamento;
    }

    @Override
    public String getSituacao() {
        return situacao;
    }

    protected void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    @Override
    public abstract String getTipo();

    @Override
    public abstract String getDetalhe();
}
