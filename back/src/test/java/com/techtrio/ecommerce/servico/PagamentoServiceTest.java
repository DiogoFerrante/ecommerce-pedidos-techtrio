
package com.techtrio.ecommerce.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techtrio.ecommerce.entidade.PagamentoEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.modelo.pagamento.Pix;
import com.techtrio.ecommerce.modelo.pagamento.ProcessadorPagamento;
import com.techtrio.ecommerce.repositorio.PagamentoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private PagamentoService pagamentoService;

    private Pedido pedido;
    private PedidoEntity pedidoEntity;
    private Pix pix;

    @BeforeEach
    void preparar() throws Exception {

        Cliente cliente = new Cliente(
                "Diogo",
                "12345678901",
                "diogo@email.com",
                "16999999999",
                "Rua Teste"
        );

        Produto produto = new Produto(
                "PROD-001",
                "Teclado",
                new BigDecimal("100.00"),
                10
        );

        pedido = new Pedido(
                "PED-001",
                cliente,
                "08/12/2026",
                "PENDENTE"
        );

        pedido.adicionarItem(produto, 1);

        pedidoEntity = new PedidoEntity();
        pedidoEntity.setSituacao("PENDENTE");

        pix = new Pix(
                new BigDecimal("100.00"),
                "diogo@email.com"
        );
    }

    @Test
    void deveProcessarPagamentoPixComSucesso() throws Exception {

        when(pagamentoRepository.findByPedidoId(pedidoEntity.getId()))
                .thenReturn(Optional.empty());

        when(pagamentoRepository.save(any(PagamentoEntity.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        PagamentoEntity resultado = pagamentoService.processarPagamento(
                pedido,
                pedidoEntity,
                pix
        );

        assertNotNull(resultado);
        assertEquals("PAGO", pedido.getSituacao());
        assertEquals("PAGO", pedidoEntity.getSituacao());

        verify(pedidoRepository).save(pedidoEntity);
        verify(pagamentoRepository).save(any(PagamentoEntity.class));
    }

    @Test
    void naoDeveProcessarPagamentoComPedidoNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoService.processarPagamento(
                        null,
                        pedidoEntity,
                        pix
                )
        );

        verify(pagamentoRepository, never()).save(any());
    }

    @Test
    void naoDeveProcessarPagamentoComEntidadeNula() {

        assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoService.processarPagamento(
                        pedido,
                        null,
                        pix
                )
        );

        verify(pagamentoRepository, never()).save(any());
    }

    @Test
    void naoDeveProcessarPagamentoComProcessadorNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoService.processarPagamento(
                        pedido,
                        pedidoEntity,
                        null
                )
        );

        verify(pagamentoRepository, never()).save(any());
    }

    @Test
    void naoDevePermitirPagamentoDuplicado() {

        when(pagamentoRepository.findByPedidoId(pedidoEntity.getId()))
                .thenReturn(Optional.of(new PagamentoEntity()));

        assertThrows(
                IllegalArgumentException.class,
                () -> pagamentoService.processarPagamento(
                        pedido,
                        pedidoEntity,
                        pix
                )
        );

        verify(pagamentoRepository, never()).save(any());
    }

    @Test
    void deveAceitarQualquerImplementacaoDeProcessadorPagamento()
            throws Exception {

        ProcessadorPagamento processador =
                org.mockito.Mockito.mock(ProcessadorPagamento.class);

        when(pagamentoRepository.findByPedidoId(pedidoEntity.getId()))
                .thenReturn(Optional.empty());

        when(processador.getValor())
                .thenReturn(new BigDecimal("100.00"));

        when(processador.processar(any(BigDecimal.class)))
                .thenReturn(false);

        when(processador.getDataDoPagamento())
                .thenReturn(LocalDate.now());

        when(processador.getSituacao())
                .thenReturn("PENDENTE");

        when(processador.getComprovante())
                .thenReturn("TESTE-001");

        when(processador.getTipo())
                .thenReturn("OUTRO");

        when(processador.getDetalhe())
                .thenReturn("Pagamento de teste");

        when(pagamentoRepository.save(any(PagamentoEntity.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        PagamentoEntity resultado = pagamentoService.processarPagamento(
                pedido,
                pedidoEntity,
                processador
        );

        assertNotNull(resultado);
        assertEquals("PENDENTE", resultado.getSituacao());
        assertEquals("OUTRO", resultado.getTipo());

        verify(pagamentoRepository).save(any(PagamentoEntity.class));
    }
}
