package com.techtrio.ecommerce.repositorio;

import java.util.Optional;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.techtrio.ecommerce.entidade.PagamentoEntity;

public interface PagamentoRepository extends JpaRepository<PagamentoEntity, Long> {

    Optional<PagamentoEntity> findByPedidoId(Long pedidoId);

    @Override
    @EntityGraph(attributePaths = "pedido")
    List<PagamentoEntity> findAll();

}