package com.techtrio.ecommerce.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techtrio.ecommerce.entidade.ClienteEntity;

public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {

    Optional<ClienteEntity> findByDocumento(String documento);

}