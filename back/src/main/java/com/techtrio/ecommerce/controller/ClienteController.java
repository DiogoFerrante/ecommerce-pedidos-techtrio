package com.techtrio.ecommerce.controller;

import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.servico.ClienteService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/clientes")
    public String listar(Model model) {
        model.addAttribute("clientes", clienteService.listar());
        return "clientes";
    }

    @PostMapping("/clientes")
    public String cadastrar(
            @RequestParam String nome,
            @RequestParam String documento,
            @RequestParam String email,
            @RequestParam String telefone,
            @RequestParam String endereco,
            RedirectAttributes redirectAttributes) {

        try {
            Cliente cliente = new Cliente(
                    nome,
                    documento,
                    email,
                    telefone,
                    endereco
            );

            clienteService.cadastrar(cliente);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Cliente cadastrado com sucesso!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Não foi possível cadastrar o cliente: " + e.getMessage()
            );
        }

        return "redirect:/clientes";
    }
}