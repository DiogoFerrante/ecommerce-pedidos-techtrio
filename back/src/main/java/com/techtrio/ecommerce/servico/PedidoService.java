package com.techtrio.ecommerce.servico;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.entidade.ItemPedidoEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.ItemPedido;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.ItemPedidoRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            ProdutoRepository produtoRepository,
            ItemPedidoRepository itemPedidoRepository) {

        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
    }

    @Transactional
    public PedidoEntity cadastrar(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException("Pedido é obrigatório");
        }

        if (pedidoRepository.findByNumero(pedido.getNumero()).isPresent()) {
            throw new IllegalArgumentException(
                    "Já existe um pedido com este número"
            );
        }

        ClienteEntity cliente = clienteRepository
                .findByDocumento(pedido.getCliente().getDocumento())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente não encontrado no banco de dados"
                ));

        PedidoEntity entidade = new PedidoEntity();

        entidade.setNumero(pedido.getNumero());
        entidade.setCliente(cliente);
        entidade.setData(
                LocalDate.parse(pedido.getData(), FORMATO_DATA)
        );
        entidade.setSituacao(pedido.getSituacao());

        PedidoEntity pedidoSalvo = pedidoRepository.save(entidade);

        Map<String, ProdutoEntity> produtosAtualizados = new HashMap<>();

        for (ItemPedido item : pedido.getItens()) {

            String codigo = item.getProduto().getCodigo();

            ProdutoEntity produto = produtosAtualizados.get(codigo);

            if (produto == null) {
                produto = produtoRepository
                        .findByCodigo(codigo)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Produto não encontrado: " + codigo
                        ));

                produtosAtualizados.put(codigo, produto);
            }

            if (produto.getQuantidadeEmEstoque() < item.getQuantidade()) {
                throw new IllegalArgumentException(
                        "Estoque insuficiente para o produto: " + codigo
                );
            }

            produto.setQuantidadeEmEstoque(
                    produto.getQuantidadeEmEstoque() - item.getQuantidade()
            );

            ItemPedidoEntity itemEntidade = new ItemPedidoEntity();

            itemEntidade.setPedido(pedidoSalvo);
            itemEntidade.setProduto(produto);
            itemEntidade.setQuantidade(item.getQuantidade());
            itemEntidade.setPreco(item.getPreco());

            itemPedidoRepository.save(itemEntidade);
        }

        produtoRepository.saveAll(produtosAtualizados.values());

        return pedidoSalvo;
    }
}