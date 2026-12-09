package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.techtrio.ecommerce.entidade.ItemPedidoEntity;
import com.techtrio.ecommerce.entidade.PagamentoEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;

import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.modelo.Pedido;

import com.techtrio.ecommerce.modelo.pagamento.Pix;
import com.techtrio.ecommerce.modelo.pagamento.Boleto;
import com.techtrio.ecommerce.modelo.pagamento.CartaoCredito;
import com.techtrio.ecommerce.modelo.pagamento.Dinheiro;
import com.techtrio.ecommerce.modelo.pagamento.ProcessadorPagamento;

import com.techtrio.ecommerce.repositorio.ItemPedidoRepository;
import com.techtrio.ecommerce.repositorio.PagamentoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;

import com.techtrio.ecommerce.servico.PagamentoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;

@Controller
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

    @GetMapping("/pagamentos")
    public String listar(Model model) {

        model.addAttribute("pagamentos", pagamentoRepository.findAll());
        model.addAttribute("pedidos", pedidoRepository.findAll());

        return "pagamentos";
    }

    @PostMapping("/pagamentos")
    @Transactional
    public String processar(
            @RequestParam Long pedidoId,
            @RequestParam String tipo,
            @RequestParam(required = false) String chavePix,
            @RequestParam(required = false) String codigoBarras,
            @RequestParam(required = false) String numeroCartao,
            @RequestParam(required = false) String nomeTitular,
            @RequestParam(required = false) String bandeira,
            @RequestParam(required = false) Integer parcelas,
            @RequestParam(required = false) BigDecimal valorRecebido,
            RedirectAttributes redirectAttributes) {

        try {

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

            ProcessadorPagamento processador;

            switch (tipo) {

                case "PIX":
                    processador = new Pix(valor, chavePix);
                    break;

                case "BOLETO":
                    processador = new Boleto(valor, codigoBarras);
                    break;

                case "CARTAO":
                    processador = new CartaoCredito(
                            valor,
                            numeroCartao,
                            nomeTitular,
                            bandeira,
                            parcelas
                    );
                    break;

                case "DINHEIRO":
                    processador = new Dinheiro(valor, valorRecebido);
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Forma de pagamento inválida."
                    );
            }

            PagamentoEntity pagamento =
                    pagamentoService.processarPagamento(
                            pedido,
                            pedidoEntity,
                            processador
                    );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Pagamento registrado! Situação: "
                            + pagamento.getSituacao()
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Não foi possível processar o pagamento: "
                            + e.getMessage()
            );
        }

        return "redirect:/pagamentos";
    }
}