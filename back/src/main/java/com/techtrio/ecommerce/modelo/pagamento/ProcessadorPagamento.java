
package com.techtrio.ecommerce.modelo.pagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.techtrio.ecommerce.excecao.PagamentoRecusadoException;

public interface ProcessadorPagamento {

    boolean processar(BigDecimal valor) throws PagamentoRecusadoException;

    String getComprovante();

    String getDescricao();

    BigDecimal getValor();

    LocalDate getDataDoPagamento();

    String getSituacao();

    String getTipo();

    String getDetalhe();
}
