package com.techtrio.ecommerce.servico;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techtrio.ecommerce.entidade.PagamentoEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.excecao.ECommerceException;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.modelo.pagamento.*;
import com.techtrio.ecommerce.repositorio.PagamentoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;

    public PagamentoService(
            PagamentoRepository pagamentoRepository,
            PedidoRepository pedidoRepository) {

        this.pagamentoRepository = pagamentoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public PagamentoEntity processarPagamento(
            Pedido pedido,
            PedidoEntity pedidoEntity,
            ProcessadorPagamento processador) throws ECommerceException {

        if (pedido == null || pedidoEntity == null) {
            throw new IllegalArgumentException("Pedido é obrigatório");
        }

        if (processador == null) {
            throw new IllegalArgumentException(
                    "Processador de pagamento é obrigatório");
        }

        if (pagamentoRepository.findByPedidoId(pedidoEntity.getId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Este pedido já possui um pagamento registrado");
        }

        // Processa o pagamento
        pedido.pagar(processador);

        if (!(processador instanceof FormaPagamento pagamento)) {
            throw new IllegalArgumentException("Forma de pagamento inválida");
        }

        // Cria o registro do pagamento
        PagamentoEntity entidade = new PagamentoEntity();

        entidade.setPedido(pedidoEntity);
        entidade.setValor(pagamento.getValor());
        entidade.setDataDoPagamento(pagamento.getDataDoPagamento());
        entidade.setSituacao(pagamento.getSituacao());
        entidade.setComprovante(processador.getComprovante());
        entidade.setTipo(identificarTipo(pagamento));
        entidade.setDetalhe(obterDetalhe(pagamento));

        // Atualiza a situação do pedido quando o pagamento é aprovado
        if ("PAGO".equals(pagamento.getSituacao())) {
            pedidoEntity.setSituacao("PAGO");
            pedidoRepository.save(pedidoEntity);
        }

        return pagamentoRepository.save(entidade);
    }

    private String identificarTipo(FormaPagamento pagamento) {

        if (pagamento instanceof Pix) {
            return "PIX";
        }

        if (pagamento instanceof CartaoCredito) {
            return "CARTAO";
        }

        if (pagamento instanceof Dinheiro) {
            return "DINHEIRO";
        }

        if (pagamento instanceof Boleto) {
            return "BOLETO";
        }

        return "OUTRO";
    }

    private String obterDetalhe(FormaPagamento pagamento) {

        if (pagamento instanceof CartaoCredito cartao) {
            return cartao.getBandeira()
                    + " - "
                    + cartao.getParcelas()
                    + " parcelas";
        }

        if (pagamento instanceof Dinheiro dinheiro) {

            BigDecimal recebido = dinheiro.getValorRecebido();

            return "Recebido: R$ " + recebido
                    + " - Troco: R$ " + dinheiro.calcularTroco();
        }

        if (pagamento instanceof Pix) {
            return "Pagamento via PIX";
        }

        if (pagamento instanceof Boleto) {
            return "Boleto gerado - aguardando pagamento";
        }

        return pagamento.getResumo();
    }
}