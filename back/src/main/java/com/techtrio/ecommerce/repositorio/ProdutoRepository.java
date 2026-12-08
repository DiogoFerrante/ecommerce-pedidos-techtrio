package com.techtrio.ecommerce.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techtrio.ecommerce.entidade.ProdutoEntity;

public interface ProdutoRepository extends JpaRepository<ProdutoEntity, Long> {

    Optional<ProdutoEntity> findByCodigo(String codigo);

}