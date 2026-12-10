
package com.techtrio.ecommerce.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.servico.PedidoService;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PedidoController {

    private final PedidoService pedidoService;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public PedidoController(
            PedidoService pedidoService,
            ClienteRepository clienteRepository,
            ProdutoRepository produtoRepository,
            PedidoRepository pedidoRepository) {

        this.pedidoService = pedidoService;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping("/pedidos")
    public String listar(Model model) {

        model.addAttribute("pedidos", pedidoRepository.findAll());
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("produtos", produtoRepository.findAll());

        return "pedidos";
    }

    // Cadastro compatível com os testes e chamadas antigas.
    @PostMapping(value = "/pedidos", params = "codigoProduto")
    public String cadastrar(
            @RequestParam String numero,
            @RequestParam String documentoCliente,
            @RequestParam String codigoProduto,
            @RequestParam int quantidade,
            @RequestParam String data,
            RedirectAttributes redirectAttributes) {

        return cadastrarPedido(
                numero,
                documentoCliente,
                List.of(codigoProduto),
                List.of(quantidade),
                data,
                redirectAttributes
        );
    }

    // Cadastro de pedido com vários produtos.
    @PostMapping(value = "/pedidos", params = "codigosProdutos")
    public String cadastrarVariosProdutos(
            @RequestParam String numero,
            @RequestParam String documentoCliente,
            @RequestParam List<String> codigosProdutos,
            @RequestParam List<Integer> quantidades,
            @RequestParam String data,
            RedirectAttributes redirectAttributes) {

        return cadastrarPedido(
                numero,
                documentoCliente,
                codigosProdutos,
                quantidades,
                data,
                redirectAttributes
        );
    }

    private String cadastrarPedido(
            String numero,
            String documentoCliente,
            List<String> codigosProdutos,
            List<Integer> quantidades,
            String data,
            RedirectAttributes redirectAttributes) {

        try {

            if (codigosProdutos == null || codigosProdutos.isEmpty()) {
                throw new IllegalArgumentException(
                        "Adicione pelo menos um produto ao pedido."
                );
            }

            if (quantidades == null ||
                    codigosProdutos.size() != quantidades.size()) {
                throw new IllegalArgumentException(
                        "Confira os produtos e suas quantidades."
                );
            }

            ClienteEntity clienteEntity = clienteRepository
                    .findByDocumento(documentoCliente)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Cliente não encontrado."
                    ));

            Cliente cliente = new Cliente(
                    clienteEntity.getNome(),
                    clienteEntity.getDocumento(),
                    clienteEntity.getEmail(),
                    clienteEntity.getTelefone(),
                    clienteEntity.getEndereco()
            );

            String dataFormatada = LocalDate.parse(data)
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            Pedido pedido = new Pedido(
                    numero,
                    cliente,
                    dataFormatada,
                    "PENDENTE"
            );

            for (int i = 0; i < codigosProdutos.size(); i++) {

                String codigoProduto = codigosProdutos.get(i);
                Integer quantidade = quantidades.get(i);

                if (codigoProduto == null || codigoProduto.isBlank()) {
                    throw new IllegalArgumentException(
                            "Selecione todos os produtos."
                    );
                }

                if (quantidade == null || quantidade <= 0) {
                    throw new IllegalArgumentException(
                            "As quantidades devem ser maiores que zero."
                    );
                }

                ProdutoEntity produtoEntity = produtoRepository
                        .findByCodigo(codigoProduto)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Produto não encontrado: " + codigoProduto
                        ));

                Produto produto = new Produto(
                        produtoEntity.getCodigo(),
                        produtoEntity.getNome(),
                        produtoEntity.getPreco(),
                        produtoEntity.getQuantidadeEmEstoque()
                );

                pedido.adicionarItem(produto, quantidade);
            }

            pedidoService.cadastrar(pedido);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Pedido cadastrado com sucesso!"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Não foi possível cadastrar o pedido: " + e.getMessage()
            );
        }

        return "redirect:/pedidos";
    }
}
