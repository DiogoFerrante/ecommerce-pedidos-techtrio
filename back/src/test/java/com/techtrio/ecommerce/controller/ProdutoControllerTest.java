package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;
import java.util.List;

import com.techtrio.ecommerce.dto.ProdutoRequest;
import com.techtrio.ecommerce.dto.ProdutoResponse;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.servico.ProdutoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoControllerTest {

    @Mock
    private ProdutoService produtoService;

    @InjectMocks
    private ProdutoController produtoController;

    private ProdutoEntity criarEntidade() {
        ProdutoEntity p = new ProdutoEntity();
        p.setId(1L);
        p.setCodigo("PROD001");
        p.setNome("Teclado");
        p.setPreco(new BigDecimal("100.00"));
        p.setQuantidadeEmEstoque(10);
        return p;
    }

    @Test
    void deveListarProdutos() {

        when(produtoService.listar()).thenReturn(List.of(criarEntidade()));

        List<ProdutoResponse> resposta = produtoController.listar();

        assertEquals(1, resposta.size());
        assertEquals("PROD001", resposta.get(0).codigo());
        assertEquals(10, resposta.get(0).quantidadeEmEstoque());

        verify(produtoService).listar();
    }

    @Test
    void deveCadastrarProdutoComSucesso() {

        when(produtoService.cadastrar(any(Produto.class)))
                .thenReturn(criarEntidade());

        ProdutoResponse resposta = produtoController.cadastrar(
                new ProdutoRequest(
                        "PROD001",
                        "Teclado",
                        new BigDecimal("100.00"),
                        10
                )
        );

        assertEquals("Teclado", resposta.nome());
        assertEquals(new BigDecimal("100.00"), resposta.preco());

        verify(produtoService).cadastrar(any(Produto.class));
    }

    @Test
    void devePropagarErroDoServicoAoCadastrarProduto() {

        when(produtoService.cadastrar(any(Produto.class)))
                .thenThrow(new IllegalArgumentException("Erro de cadastro"));

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> produtoController.cadastrar(new ProdutoRequest(
                        "PROD002",
                        "Mouse",
                        new BigDecimal("50.00"),
                        5
                ))
        );

        assertEquals("Erro de cadastro", e.getMessage());
    }

    @Test
    void deveExigirPreco() {

        assertThrows(
                IllegalArgumentException.class,
                () -> produtoController.cadastrar(
                        new ProdutoRequest("PROD003", "Mouse", null, 5))
        );

        verify(produtoService, never()).cadastrar(any());
    }

    @Test
    void deveExigirQuantidadeEmEstoque() {

        assertThrows(
                IllegalArgumentException.class,
                () -> produtoController.cadastrar(new ProdutoRequest(
                        "PROD003", "Mouse", new BigDecimal("50.00"), null))
        );

        verify(produtoService, never()).cadastrar(any());
    }
}
