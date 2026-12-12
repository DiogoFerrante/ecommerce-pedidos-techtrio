package com.techtrio.ecommerce.dto;

import com.techtrio.ecommerce.entidade.ClienteEntity;

public record ClienteResponse(
        Long id,
        String nome,
        String documento,
        String email,
        String telefone,
        String endereco) {

    public static ClienteResponse de(ClienteEntity c) {
        return new ClienteResponse(
                c.getId(),
                c.getNome(),
                c.getDocumento(),
                c.getEmail(),
                c.getTelefone(),
                c.getEndereco());
    }
}
