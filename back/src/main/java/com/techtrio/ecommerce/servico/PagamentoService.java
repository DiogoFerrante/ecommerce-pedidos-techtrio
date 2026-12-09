
package com.techtrio.ecommerce.servico;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techtrio.ecommerce.entidade.PagamentoEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.excecao.ECommerceException;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.modelo.pagamento.ProcessadorPagamento;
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
                    "Processador de pagamento é obrigatório"
            );
        }

        if (pagamentoRepository.findByPedidoId(pedidoEntity.getId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Este pedido já possui um pagamento registrado"
            );
        }

        // Processa o pagamento usando a interface
        pedido.pagar(processador);

        // Cria o registro do pagamento
        PagamentoEntity entidade = new PagamentoEntity();

        entidade.setPedido(pedidoEntity);
        entidade.setValor(processador.getValor());
        entidade.setDataDoPagamento(processador.getDataDoPagamento());
        entidade.setSituacao(processador.getSituacao());
        entidade.setComprovante(processador.getComprovante());
        entidade.setTipo(processador.getTipo());
        entidade.setDetalhe(processador.getDetalhe());

        // Atualiza a situação do pedido quando o pagamento é aprovado
        if ("PAGO".equals(processador.getSituacao())) {
            pedidoEntity.setSituacao("PAGO");
            pedidoRepository.save(pedidoEntity);
        }

        return pagamentoRepository.save(entidade);
    }
}
