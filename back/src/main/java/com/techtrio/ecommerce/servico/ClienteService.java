package com.techtrio.ecommerce.servico;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.repositorio.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public ClienteEntity cadastrar(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException("Cliente é obrigatório");
        }

        if (clienteRepository.findByDocumento(cliente.getDocumento()).isPresent()) {
            throw new IllegalArgumentException(
                    "Já existe um cliente com este documento"
            );
        }

        ClienteEntity entidade = new ClienteEntity(cliente);

        return clienteRepository.save(entidade);
    }

    @Transactional(readOnly = true)
    public List<ClienteEntity> listar() {
        return clienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ClienteEntity buscarPorDocumento(String documento) {

        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("Documento é obrigatório");
        }

        return clienteRepository.findByDocumento(documento)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente não encontrado: " + documento
                ));
    }
}