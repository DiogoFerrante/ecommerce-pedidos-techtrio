package com.techtrio.ecommerce.servico;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public ProdutoEntity cadastrar(Produto produto) {

        if (produto == null) {
            throw new IllegalArgumentException("Produto é obrigatório");
        }

        if (produtoRepository.findByCodigo(produto.getCodigo()).isPresent()) {
            throw new IllegalArgumentException(
                    "Já existe um produto com este código"
            );
        }

        ProdutoEntity entidade = new ProdutoEntity(produto);

        return produtoRepository.save(entidade);
    }

    @Transactional(readOnly = true)
    public List<ProdutoEntity> listar() {
        return produtoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ProdutoEntity buscarPorCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código é obrigatório");
        }

        return produtoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Produto não encontrado: " + codigo
                ));
    }
}