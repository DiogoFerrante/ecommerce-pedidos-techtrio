package com.techtrio.ecommerce.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private Produto produto;

    @BeforeEach
    void preparar() {
        produto = new Produto(
                "PROD-001",
                "Teclado",
                new BigDecimal("150.00"),
                100
        );
    }

    @Test
    void deveCadastrarProduto() {

        when(produtoRepository.findByCodigo(produto.getCodigo()))
                .thenReturn(Optional.empty());

        when(produtoRepository.save(any(ProdutoEntity.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        ProdutoEntity resultado = produtoService.cadastrar(produto);

        assertNotNull(resultado);

        verify(produtoRepository).save(any(ProdutoEntity.class));
    }

    @Test
    void naoDeveCadastrarProdutoNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.cadastrar(null)
        );

        verify(produtoRepository, never()).save(any(ProdutoEntity.class));
    }

    @Test
    void naoDeveCadastrarProdutoDuplicado() {

        when(produtoRepository.findByCodigo(produto.getCodigo()))
                .thenReturn(Optional.of(new ProdutoEntity(produto)));

        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.cadastrar(produto)
        );

        verify(produtoRepository, never()).save(any(ProdutoEntity.class));
    }

    @Test
    void deveListarProdutos() {

        when(produtoRepository.findAll())
                .thenReturn(List.of(new ProdutoEntity(produto)));

        List<ProdutoEntity> resultado = produtoService.listar();

        assertEquals(1, resultado.size());

        verify(produtoRepository).findAll();
    }

    @Test
    void deveBuscarProdutoPorCodigo() {

        when(produtoRepository.findByCodigo(produto.getCodigo()))
                .thenReturn(Optional.of(new ProdutoEntity(produto)));

        ProdutoEntity resultado =
                produtoService.buscarPorCodigo(produto.getCodigo());

        assertNotNull(resultado);

        verify(produtoRepository).findByCodigo(produto.getCodigo());
    }

    @Test
    void naoDeveBuscarComCodigoNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.buscarPorCodigo(null)
        );
    }

    @Test
    void naoDeveBuscarComCodigoVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.buscarPorCodigo(" ")
        );
    }

    @Test
    void deveGerarErroQuandoProdutoNaoExistir() {

        when(produtoRepository.findByCodigo("PROD-999"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.buscarPorCodigo("PROD-999")
        );
    }
}