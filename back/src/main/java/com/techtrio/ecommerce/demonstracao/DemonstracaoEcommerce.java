package com.techtrio.ecommerce.demonstracao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.techtrio.ecommerce.entidade.PedidoEntity;
import com.techtrio.ecommerce.entidade.ProdutoEntity;
import com.techtrio.ecommerce.modelo.Cliente;
import com.techtrio.ecommerce.modelo.Pedido;
import com.techtrio.ecommerce.modelo.Produto;
import com.techtrio.ecommerce.modelo.pagamento.Pix;
import com.techtrio.ecommerce.servico.ClienteService;
import com.techtrio.ecommerce.servico.PedidoService;
import com.techtrio.ecommerce.servico.PagamentoService;
import com.techtrio.ecommerce.servico.ProdutoService;
import com.techtrio.ecommerce.repositorio.ProdutoRepository;

@Component
@ConditionalOnProperty(
        name = "app.demonstracao.ativa",
        havingValue = "true"
)
public class DemonstracaoEcommerce implements CommandLineRunner {

    private final ClienteService clienteService;
    private final ProdutoService produtoService;
    private final PedidoService pedidoService;
    private final PagamentoService pagamentoService;
    private final ProdutoRepository produtoRepository;

    public DemonstracaoEcommerce(
            ClienteService clienteService,
            ProdutoService produtoService,
            PedidoService pedidoService,
            PagamentoService pagamentoService,
            ProdutoRepository produtoRepository) {

        this.clienteService = clienteService;
        this.produtoService = produtoService;
        this.pedidoService = pedidoService;
        this.pagamentoService = pagamentoService;
        this.produtoRepository = produtoRepository;
    }

    @Override
    public void run(String... args) {

        System.out.println("\n========================================");
        System.out.println("       E-COMMERCE TECHTRIO");
        System.out.println("========================================");

        try {
            String identificador = String.valueOf(System.currentTimeMillis());

            // 1. Cadastro do cliente
            Cliente cliente = new Cliente(
                    "Cliente Demonstracao",
                    String.format("%011d",
                            System.currentTimeMillis() % 100_000_000_000L),
                    "demonstracao" + identificador + "@email.com",
                    "16999999999",
                    "Rua da Demonstracao, 100"
            );

            clienteService.cadastrar(cliente);

            System.out.println("\n1. CLIENTE CADASTRADO");
            System.out.println(cliente.getIdentificacao());

            // 2. Cadastro dos produtos
            Produto produto1 = new Produto(
                    "PROD-" + identificador + "-1",
                    "Teclado",
                    new BigDecimal("150.00"),
                    100
            );

            Produto produto2 = new Produto(
                    "PROD-" + identificador + "-2",
                    "Mouse",
                    new BigDecimal("80.00"),
                    100
            );

            produtoService.cadastrar(produto1);
            produtoService.cadastrar(produto2);

            System.out.println("\n2. PRODUTOS CADASTRADOS");
            System.out.println(produto1);
            System.out.println(produto2);

            // 3. Criação do pedido
            String numeroPedido = "PED-" + identificador;

            Pedido pedido = new Pedido(
                    numeroPedido,
                    cliente,
                    LocalDate.now().format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    "PENDENTE"
            );

            pedido.adicionarItem(produto1, 2);
            pedido.adicionarItem(produto2, 1);

            PedidoEntity pedidoEntity = pedidoService.cadastrar(pedido);

            System.out.println("\n3. PEDIDO CRIADO");
            System.out.println("Número: " + pedido.getNumero());
            System.out.println("Quantidade de itens: " + pedido.getItens().size());
            System.out.println("Valor total: R$ " + pedido.calcularValorTotal());

            // 4. Pagamento via PIX
            Pix pix = new Pix(
                    pedido.calcularValorTotal(),
                    "demonstracao@techtrio.com"
            );

            pagamentoService.processarPagamento(
                    pedido,
                    pedidoEntity,
                    pix
            );

            System.out.println("\n4. PAGAMENTO PROCESSADO");
            System.out.println("Tipo: PIX");
            System.out.println("Situação: " + pix.getSituacao());

            // 5. Consulta do estoque atualizado
            ProdutoEntity produtoAtualizado1 =
                    produtoRepository.findByCodigo(produto1.getCodigo())
                            .orElseThrow();

            ProdutoEntity produtoAtualizado2 =
                    produtoRepository.findByCodigo(produto2.getCodigo())
                            .orElseThrow();

            System.out.println("\n5. ESTOQUE APÓS A VENDA");

            System.out.println(
                    produto1.getNome() + ": "
                            + produtoAtualizado1.getQuantidadeEmEstoque()
                            + " unidades"
            );

            System.out.println(
                    produto2.getNome() + ": "
                            + produtoAtualizado2.getQuantidadeEmEstoque()
                            + " unidades"
            );

            System.out.println("\n========================================");
            System.out.println(" DEMONSTRACAO FINALIZADA COM SUCESSO");
            System.out.println("========================================");

        } catch (Exception e) {
            System.out.println("\nERRO NA DEMONSTRACAO: " + e.getMessage());
        }
    }
}