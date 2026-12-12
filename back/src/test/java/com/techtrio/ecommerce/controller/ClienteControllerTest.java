package com.techtrio.ecommerce.controller;

import java.util.List;

import com.techtrio.ecommerce.dto.ClienteRequest;
import com.techtrio.ecommerce.dto.ClienteResponse;
import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.servico.ClienteService;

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
class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteController clienteController;

    private ClienteEntity criarEntidade() {
        ClienteEntity c = new ClienteEntity();
        c.setId(1L);
        c.setNome("Diogo Ferrante");
        c.setDocumento("12345678900");
        c.setEmail("diogo@email.com");
        c.setTelefone("16999999999");
        c.setEndereco("Rua das Flores");
        return c;
    }

    @Test
    void deveListarClientes() {

        when(clienteService.listar()).thenReturn(List.of(criarEntidade()));

        List<ClienteResponse> resposta = clienteController.listar();

        assertEquals(1, resposta.size());
        assertEquals("Diogo Ferrante", resposta.get(0).nome());
        assertEquals("12345678900", resposta.get(0).documento());

        verify(clienteService).listar();
    }

    @Test
    void deveListarClientesVazio() {

        when(clienteService.listar()).thenReturn(List.of());

        assertEquals(List.of(), clienteController.listar());
    }

    @Test
    void deveCadastrarClienteComSucesso() {

        when(clienteService.cadastrar(any(Cliente.class)))
                .thenReturn(criarEntidade());

        ClienteResponse resposta = clienteController.cadastrar(
                new ClienteRequest(
                        "Diogo Ferrante",
                        "12345678900",
                        "diogo@email.com",
                        "16999999999",
                        "Rua das Flores"
                )
        );

        assertEquals(1L, resposta.id());
        assertEquals("diogo@email.com", resposta.email());

        verify(clienteService).cadastrar(any(Cliente.class));
    }

    @Test
    void devePropagarErroDoServicoAoCadastrarCliente() {

        when(clienteService.cadastrar(any(Cliente.class)))
                .thenThrow(new IllegalArgumentException("Erro de cadastro"));

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> clienteController.cadastrar(new ClienteRequest(
                        "Ana",
                        "98765432100",
                        "ana@email.com",
                        "16988888888",
                        "Rua Central"
                ))
        );

        assertEquals("Erro de cadastro", e.getMessage());
    }

    @Test
    void deveRejeitarClienteSemTelefone() {

        assertThrows(
                IllegalArgumentException.class,
                () -> clienteController.cadastrar(new ClienteRequest(
                        "Ana",
                        "98765432100",
                        "ana@email.com",
                        "",
                        "Rua Central"
                ))
        );

        verify(clienteService, never()).cadastrar(any());
    }
}
