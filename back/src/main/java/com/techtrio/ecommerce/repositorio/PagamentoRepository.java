package com.techtrio.ecommerce.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techtrio.ecommerce.entidade.PagamentoEntity;

public interface PagamentoRepository extends JpaRepository<PagamentoEntity, Long> {

    Optional<PagamentoEntity> findByPedidoId(Long pedidoId);

}