package com.techtrio.ecommerce.controller;

import java.util.List;

import com.techtrio.ecommerce.dto.ProdutoRequest;
import com.techtrio.ecommerce.dto.ProdutoResponse;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.servico.ProdutoService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping
    public List<ProdutoResponse> listar() {
        return produtoService.listar()
                .stream()
                .map(ProdutoResponse::de)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponse cadastrar(@RequestBody ProdutoRequest request) {

        if (request.preco() == null) {
            throw new IllegalArgumentException("O preço é obrigatório.");
        }

        if (request.quantidadeEmEstoque() == null) {
            throw new IllegalArgumentException(
                    "A quantidade em estoque é obrigatória.");
        }

        Produto produto = new Produto(
                request.codigo(),
                request.nome(),
                request.preco(),
                request.quantidadeEmEstoque()
        );

        ProdutoEntity salvo = produtoService.cadastrar(produto);

        return ProdutoResponse.de(salvo);
    }
}
