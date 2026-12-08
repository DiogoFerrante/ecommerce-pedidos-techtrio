package com.techtrio.ecommerce.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.repositorio.ClienteRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente;

    @BeforeEach
    void preparar() {
        cliente = new Cliente(
                "Diogo",
                "12345678901",
                "diogo@email.com",
                "16999999999",
                "Rua Teste, 100"
        );
    }

    @Test
    void deveCadastrarCliente() {

        when(clienteRepository.findByDocumento(cliente.getDocumento()))
                .thenReturn(Optional.empty());

        when(clienteRepository.save(any(ClienteEntity.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        ClienteEntity resultado = clienteService.cadastrar(cliente);

        assertNotNull(resultado);

        verify(clienteRepository).save(any(ClienteEntity.class));
    }

    @Test
    void naoDeveCadastrarClienteNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> clienteService.cadastrar(null)
        );

        verify(clienteRepository, never()).save(any(ClienteEntity.class));
    }

    @Test
    void naoDeveCadastrarClienteDuplicado() {

        when(clienteRepository.findByDocumento(cliente.getDocumento()))
                .thenReturn(Optional.of(new ClienteEntity(cliente)));

        assertThrows(
                IllegalArgumentException.class,
                () -> clienteService.cadastrar(cliente)
        );

        verify(clienteRepository, never()).save(any(ClienteEntity.class));
    }

    @Test
    void deveListarClientes() {

        when(clienteRepository.findAll())
                .thenReturn(List.of(new ClienteEntity(cliente)));

        List<ClienteEntity> resultado = clienteService.listar();

        assertEquals(1, resultado.size());

        verify(clienteRepository).findAll();
    }

    @Test
    void deveBuscarClientePorDocumento() {

        when(clienteRepository.findByDocumento(cliente.getDocumento()))
                .thenReturn(Optional.of(new ClienteEntity(cliente)));

        ClienteEntity resultado =
                clienteService.buscarPorDocumento(cliente.getDocumento());

        assertNotNull(resultado);

        verify(clienteRepository).findByDocumento(cliente.getDocumento());
    }

    @Test
    void naoDeveBuscarComDocumentoNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> clienteService.buscarPorDocumento(null)
        );
    }

    @Test
    void naoDeveBuscarComDocumentoVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> clienteService.buscarPorDocumento(" ")
        );
    }

    @Test
    void deveGerarErroQuandoClienteNaoExistir() {

        when(clienteRepository.findByDocumento("99999999999"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> clienteService.buscarPorDocumento("99999999999")
        );
    }
}