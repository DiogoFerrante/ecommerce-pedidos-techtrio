
package com.techtrio.ecommerce.controller;

import java.util.List;

import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.servico.ClienteService;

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
class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    @InjectMocks
    private ClienteController clienteController;

    @Test
    void deveListarClientes() {

        when(clienteService.listar()).thenReturn(List.of());

        String pagina = clienteController.listar(model);

        assertEquals("clientes", pagina);

        verify(clienteService).listar();
        verify(model).addAttribute("clientes", List.of());
    }

    @Test
    void deveCadastrarClienteComSucesso() {

        String resultado = clienteController.cadastrar(
                "Diogo Ferrante",
                "12345678900",
                "diogo@email.com",
                "16999999999",
                "Rua das Flores",
                redirectAttributes
        );

        assertEquals("redirect:/clientes", resultado);

        verify(clienteService).cadastrar(any(Cliente.class));

        verify(redirectAttributes).addFlashAttribute(
                "sucesso",
                "Cliente cadastrado com sucesso!"
        );
    }

    @Test
    void deveTratarErroAoCadastrarCliente() {

        doThrow(new RuntimeException("Erro de cadastro"))
                .when(clienteService)
                .cadastrar(any(Cliente.class));

        String resultado = clienteController.cadastrar(
                "Ana",
                "98765432100",
                "ana@email.com",
                "16988888888",
                "Rua Central",
                redirectAttributes
        );

        assertEquals("redirect:/clientes", resultado);

        verify(redirectAttributes).addFlashAttribute(
                eq("erro"),
                contains("Erro de cadastro")
        );
    }
}
