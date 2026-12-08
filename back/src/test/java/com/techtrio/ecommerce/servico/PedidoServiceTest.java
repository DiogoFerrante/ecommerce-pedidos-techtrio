package com.techtrio.ecommerce.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.ItemPedidoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ItemPedidoRepository itemPedidoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    private Cliente cliente;
    private Produto produto;
    private Pedido pedido;
    private ClienteEntity clienteEntity;
    private ProdutoEntity produtoEntity;

    @BeforeEach
	void preparar() throws Exception {

        cliente = new Cliente(
                "Diogo",
                "12345678901",
                "diogo@email.com",
                "16999999999",
                "Rua Teste, 100"
        );

        produto = new Produto(
                "PROD-001",
                "Teclado",
                new BigDecimal("150.00"),
                100
        );

        pedido = new Pedido(
                "PED-001",
                cliente,
                "08/12/2026",
                "PENDENTE"
        );

        pedido.adicionarItem(produto, 2);

        clienteEntity = new ClienteEntity(cliente);
        produtoEntity = new ProdutoEntity(produto);
    }

    @Test
    void deveCadastrarPedidoEAtualizarEstoque() {

        when(pedidoRepository.findByNumero("PED-001"))
                .thenReturn(Optional.empty());

        when(clienteRepository.findByDocumento("12345678901"))
                .thenReturn(Optional.of(clienteEntity));

        when(pedidoRepository.save(any(PedidoEntity.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        when(produtoRepository.findByCodigo("PROD-001"))
                .thenReturn(Optional.of(produtoEntity));

        PedidoEntity resultado = pedidoService.cadastrar(pedido);

        assertNotNull(resultado);

        assertEquals(98, produtoEntity.getQuantidadeEmEstoque());

        verify(pedidoRepository).save(any(PedidoEntity.class));
        verify(itemPedidoRepository).save(any());
        verify(produtoRepository).saveAll(any());
    }

    @Test
    void naoDeveCadastrarPedidoNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.cadastrar(null)
        );

        verify(pedidoRepository, never()).save(any(PedidoEntity.class));
    }

    @Test
    void naoDeveCadastrarPedidoDuplicado() {

        when(pedidoRepository.findByNumero("PED-001"))
                .thenReturn(Optional.of(new PedidoEntity()));

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.cadastrar(pedido)
        );

        verify(pedidoRepository, never()).save(any(PedidoEntity.class));
    }

    @Test
    void deveGerarErroQuandoClienteNaoExistir() {

        when(pedidoRepository.findByNumero("PED-001"))
                .thenReturn(Optional.empty());

        when(clienteRepository.findByDocumento("12345678901"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.cadastrar(pedido)
        );

        verify(pedidoRepository, never()).save(any(PedidoEntity.class));
    }

    @Test
    void deveGerarErroQuandoProdutoNaoExistir() {

        when(pedidoRepository.findByNumero("PED-001"))
                .thenReturn(Optional.empty());

        when(clienteRepository.findByDocumento("12345678901"))
                .thenReturn(Optional.of(clienteEntity));

        when(pedidoRepository.save(any(PedidoEntity.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        when(produtoRepository.findByCodigo("PROD-001"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.cadastrar(pedido)
        );
    }

    @Test
    void naoDeveCadastrarPedidoComEstoqueInsuficiente() {

        produtoEntity.setQuantidadeEmEstoque(1);

        when(pedidoRepository.findByNumero("PED-001"))
                .thenReturn(Optional.empty());

        when(clienteRepository.findByDocumento("12345678901"))
                .thenReturn(Optional.of(clienteEntity));

        when(pedidoRepository.save(any(PedidoEntity.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        when(produtoRepository.findByCodigo("PROD-001"))
                .thenReturn(Optional.of(produtoEntity));

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.cadastrar(pedido)
        );
    }

    @Test
    void deveSalvarOsItensDoPedido() {

        when(pedidoRepository.findByNumero("PED-001"))
                .thenReturn(Optional.empty());

        when(clienteRepository.findByDocumento("12345678901"))
                .thenReturn(Optional.of(clienteEntity));

        when(pedidoRepository.save(any(PedidoEntity.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        when(produtoRepository.findByCodigo("PROD-001"))
                .thenReturn(Optional.of(produtoEntity));

        pedidoService.cadastrar(pedido);

        verify(itemPedidoRepository).save(any());
    }
}