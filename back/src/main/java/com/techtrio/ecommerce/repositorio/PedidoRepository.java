package com.techtrio.ecommerce.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.techtrio.ecommerce.entidade.PedidoEntity;

public interface PedidoRepository extends JpaRepository<PedidoEntity, Long> {

    Optional<PedidoEntity> findByNumero(String numero);

    List<PedidoEntity> findByClienteId(Long clienteId);

    @Override
    @EntityGraph(attributePaths = "cliente")
    List<PedidoEntity> findAll();
}