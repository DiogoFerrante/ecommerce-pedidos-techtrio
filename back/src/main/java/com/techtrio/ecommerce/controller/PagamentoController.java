package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.techtrio.ecommerce.dto.PagamentoRequest;
import com.techtrio.ecommerce.dto.PagamentoResponse;
import com.techtrio.ecommerce.entidade.ItemPedidoEntity;
import com.techtrio.ecommerce.entidade.PagamentoEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.excecao.ECommerceException;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.modelo.pagamento.Boleto;
import com.techtrio.ecommerce.modelo.pagamento.CartaoCredito;
import com.techtrio.ecommerce.modelo.pagamento.Dinheiro;
import com.techtrio.ecommerce.modelo.pagamento.Pix;
import com.techtrio.ecommerce.modelo.pagamento.ProcessadorPagamento;
import com.techtrio.ecommerce.repositorio.ItemPedidoRepository;
import com.techtrio.ecommerce.repositorio.PagamentoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.servico.PagamentoService;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;
    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    public PagamentoController(
            PagamentoService pagamentoService,
            PagamentoRepository pagamentoRepository,
            PedidoRepository pedidoRepository,
            ItemPedidoRepository itemPedidoRepository) {

        this.pagamentoService = pagamentoService;
        this.pagamentoRepository = pagamentoRepository;
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
    }

    @GetMapping
    public List<PagamentoResponse> listar() {
        return pagamentoRepository.findAll()
                .stream()
                .map(PagamentoResponse::de)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional(rollbackFor = Exception.class)
    public PagamentoResponse processar(@RequestBody PagamentoRequest request)
            throws ECommerceException {

        if (request.pedidoId() == null) {
            throw new IllegalArgumentException("Selecione um pedido.");
        }

        if (request.tipo() == null || request.tipo().isBlank()) {
            throw new IllegalArgumentException(
                    "Selecione a forma de pagamento."
            );
        }

        Long pedidoId = request.pedidoId();

        PedidoEntity pedidoEntity = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pedido não encontrado."));

        List<ItemPedidoEntity> itens =
                itemPedidoRepository.findByPedidoId(pedidoId);

        if (itens.isEmpty()) {
            throw new IllegalArgumentException(
                    "O pedido não possui itens."
            );
        }

        Cliente cliente = new Cliente(
                pedidoEntity.getCliente().getNome(),
                pedidoEntity.getCliente().getDocumento(),
                pedidoEntity.getCliente().getEmail(),
                pedidoEntity.getCliente().getTelefone(),
                pedidoEntity.getCliente().getEndereco()
        );

        String data = pedidoEntity.getData()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        Pedido pedido = new Pedido(
                pedidoEntity.getNumero(),
                cliente,
                data,
                pedidoEntity.getSituacao()
        );

        for (ItemPedidoEntity item : itens) {

            ProdutoEntity produtoEntity = item.getProduto();

            Produto produto = new Produto(
                    produtoEntity.getCodigo(),
                    produtoEntity.getNome(),
                    item.getPreco(),
                    item.getQuantidade()
            );

            pedido.adicionarItem(produto, item.getQuantidade());
        }

        BigDecimal valor = pedido.calcularValorTotal();

        ProcessadorPagamento processador = criarProcessador(request, valor);

        PagamentoEntity pagamento = pagamentoService.processarPagamento(
                pedido,
                pedidoEntity,
                processador
        );

        return PagamentoResponse.de(pagamento);
    }

    private ProcessadorPagamento criarProcessador(
            PagamentoRequest request,
            BigDecimal valor) {

        switch (request.tipo()) {

            case "PIX":
                return new Pix(valor, request.chavePix());

            case "BOLETO":
                return new Boleto(valor, request.codigoBarras());

            case "CARTAO":
                return new CartaoCredito(
                        valor,
                        request.numeroCartao(),
                        request.nomeTitular(),
                        request.bandeira(),
                        request.parcelas() != null ? request.parcelas() : 1
                );

            case "DINHEIRO":
                return new Dinheiro(valor, request.valorRecebido());

            default:
                throw new IllegalArgumentException(
                        "Forma de pagamento inválida."
                );
        }
    }
}
