package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;

import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.servico.ProdutoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/produtos")
    public String listar(Model model) {
        model.addAttribute("produtos", produtoService.listar());
        return "produtos";
    }

    @PostMapping("/produtos")
    public String cadastrar(
            @RequestParam String codigo,
            @RequestParam String nome,
            @RequestParam BigDecimal preco,
            @RequestParam int quantidadeEmEstoque,
            RedirectAttributes redirectAttributes) {

        try {
            Produto produto = new Produto(
                    codigo,
                    nome,
                    preco,
                    quantidadeEmEstoque
            );

            produtoService.cadastrar(produto);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Produto cadastrado com sucesso!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Não foi possível cadastrar o produto: " + e.getMessage()
            );
        }

        return "redirect:/produtos";
    }
}