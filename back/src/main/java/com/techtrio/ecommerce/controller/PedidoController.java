package com.techtrio.ecommerce.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.techtrio.ecommerce.dto.ItemPedidoRequest;
import com.techtrio.ecommerce.dto.PedidoRequest;
import com.techtrio.ecommerce.dto.PedidoResponse;
import com.techtrio.ecommerce.entidade.ClienteEntity;
import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.excecao.ECommerceException;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.repositorio.ClienteRepository;
import com.techtrio.ecommerce.repositorio.PedidoRepository;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;
import com.techtrio.ecommerce.servico.PedidoService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public PedidoController(
            PedidoService pedidoService,
            ClienteRepository clienteRepository,
            ProdutoRepository produtoRepository,
            PedidoRepository pedidoRepository) {

        this.pedidoService = pedidoService;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAll()
                .stream()
                .map(PedidoResponse::de)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse cadastrar(@RequestBody PedidoRequest request)
            throws ECommerceException {

        List<ItemPedidoRequest> itens = request.itens();

        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException(
                    "Adicione pelo menos um produto ao pedido."
            );
        }

        if (request.documentoCliente() == null
                || request.documentoCliente().isBlank()) {
            throw new IllegalArgumentException("Selecione um cliente.");
        }

        if (request.data() == null || request.data().isBlank()) {
            throw new IllegalArgumentException(
                    "A data do pedido é obrigatória."
            );
        }

        ClienteEntity clienteEntity = clienteRepository
                .findByDocumento(request.documentoCliente())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente não encontrado."
                ));

        Cliente cliente = new Cliente(
                clienteEntity.getNome(),
                clienteEntity.getDocumento(),
                clienteEntity.getEmail(),
                clienteEntity.getTelefone(),
                clienteEntity.getEndereco()
        );

        String dataFormatada = LocalDate.parse(request.data())
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        Pedido pedido = new Pedido(
                request.numero(),
                cliente,
                dataFormatada,
                "PENDENTE"
        );

        for (ItemPedidoRequest item : itens) {

            String codigoProduto = item.codigoProduto();
            Integer quantidade = item.quantidade();

            if (codigoProduto == null || codigoProduto.isBlank()) {
                throw new IllegalArgumentException(
                        "Selecione todos os produtos."
                );
            }

            if (quantidade == null || quantidade <= 0) {
                throw new IllegalArgumentException(
                        "As quantidades devem ser maiores que zero."
                );
            }

            ProdutoEntity produtoEntity = produtoRepository
                    .findByCodigo(codigoProduto)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Produto não encontrado: " + codigoProduto
                    ));

            Produto produto = new Produto(
                    produtoEntity.getCodigo(),
                    produtoEntity.getNome(),
                    produtoEntity.getPreco(),
                    produtoEntity.getQuantidadeEmEstoque()
            );

            pedido.adicionarItem(produto, quantidade);
        }

        PedidoEntity salvo = pedidoService.cadastrar(pedido);

        return PedidoResponse.de(salvo);
    }
}
