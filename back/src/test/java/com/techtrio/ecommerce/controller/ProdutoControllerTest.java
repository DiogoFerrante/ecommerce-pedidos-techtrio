
package com.techtrio.ecommerce.controller;

import java.math.BigDecimal;
import java.util.List;

import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.servico.ProdutoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoControllerTest {

    @Mock
    private ProdutoService produtoService;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    @InjectMocks
    private ProdutoController produtoController;

    @Test
    void deveListarProdutos() {

        when(produtoService.listar()).thenReturn(List.of());

        String pagina = produtoController.listar(model);

        assertEquals("produtos", pagina);

        verify(produtoService).listar();
        verify(model).addAttribute("produtos", List.of());
    }

    @Test
    void deveCadastrarProdutoComSucesso() {

        String resultado = produtoController.cadastrar(
                "PROD001",
                "Teclado",
                new BigDecimal("100.00"),
                10,
                redirectAttributes
        );

        assertEquals("redirect:/produtos", resultado);

        verify(produtoService).cadastrar(any(Produto.class));

        verify(redirectAttributes).addFlashAttribute(
                "sucesso",
                "Produto cadastrado com sucesso!"
        );
    }

    @Test
    void deveTratarErroAoCadastrarProduto() {

        doThrow(new RuntimeException("Erro de cadastro"))
                .when(produtoService)
                .cadastrar(any(Produto.class));

        String resultado = produtoController.cadastrar(
                "PROD002",
                "Mouse",
                new BigDecimal("50.00"),
                5,
                redirectAttributes
        );

        assertEquals("redirect:/produtos", resultado);

        verify(redirectAttributes).addFlashAttribute(
                eq("erro"),
                contains("Erro de cadastro")
        );
    }
}
