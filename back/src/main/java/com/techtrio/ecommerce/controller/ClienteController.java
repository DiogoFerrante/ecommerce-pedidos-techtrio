package com.techtrio.ecommerce.controller;

import java.util.List;

import com.techtrio.ecommerce.dto.ClienteRequest;
import com.techtrio.ecommerce.dto.ClienteResponse;
import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.servico.ClienteService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return clienteService.listar()
                .stream()
                .map(ClienteResponse::de)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse cadastrar(@RequestBody ClienteRequest request) {

        Cliente cliente = new Cliente(
                request.nome(),
                request.documento(),
                request.email(),
                request.telefone(),
                request.endereco()
        );

        ClienteEntity salvo = clienteService.cadastrar(cliente);

        return ClienteResponse.de(salvo);
    }
}
