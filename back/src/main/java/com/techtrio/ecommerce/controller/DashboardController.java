package com.techtrio.ecommerce.controller;

import com.techtrio.ecommerce.repositorio.ProdutoRepository;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.repositorio.PagamentoRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final PagamentoRepository pagamentoRepository;

    public DashboardController(
            ProdutoRepository produtoRepository,
            ClienteRepository clienteRepository,
            PedidoRepository pedidoRepository,
            PagamentoRepository pagamentoRepository) {

        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {

        model.addAttribute("totalProdutos", produtoRepository.count());
        model.addAttribute("totalClientes", clienteRepository.count());
        model.addAttribute("totalPedidos", pedidoRepository.count());
        model.addAttribute("totalPagamentos", pagamentoRepository.count());

        return "dashboard";
    }
}