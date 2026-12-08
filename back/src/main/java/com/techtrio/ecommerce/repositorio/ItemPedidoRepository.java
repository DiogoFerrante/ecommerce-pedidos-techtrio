package com.techtrio.ecommerce.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techtrio.ecommerce.entidade.ItemPedidoEntity;

public interface ItemPedidoRepository extends JpaRepository<ItemPedidoEntity, Long> {

    List<ItemPedidoEntity> findByPedidoId(Long pedidoId);

}