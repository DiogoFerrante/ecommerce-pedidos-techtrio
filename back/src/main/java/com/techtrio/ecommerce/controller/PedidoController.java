package com.techtrio.ecommerce.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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

    @PostMapping("/pedidos")
    public String cadastrar(
            @RequestParam String numero,
            @RequestParam String documentoCliente,
            @RequestParam String codigoProduto,
            @RequestParam int quantidade,
            @RequestParam String data,
            RedirectAttributes redirectAttributes) {

        try {

            ClienteEntity clienteEntity = clienteRepository
                    .findByDocumento(documentoCliente)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Cliente não encontrado."
                    ));

            ProdutoEntity produtoEntity = produtoRepository
                    .findByCodigo(codigoProduto)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Produto não encontrado."
                    ));

            Cliente cliente = new Cliente(
                    clienteEntity.getNome(),
                    clienteEntity.getDocumento(),
                    clienteEntity.getEmail(),
                    clienteEntity.getTelefone(),
                    clienteEntity.getEndereco()
            );

            Produto produto = new Produto(
                    produtoEntity.getCodigo(),
                    produtoEntity.getNome(),
                    produtoEntity.getPreco(),
                    produtoEntity.getQuantidadeEmEstoque()
            );

            String dataFormatada = LocalDate.parse(data)
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            Pedido pedido = new Pedido(
                    numero,
                    cliente,
                    dataFormatada,
                    "PENDENTE"
            );

            pedido.adicionarItem(produto, quantidade);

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