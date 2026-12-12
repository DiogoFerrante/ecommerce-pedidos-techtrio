let produtosDisponiveis = [];

function criarSelectProdutos() {
    const select = document.createElement("select");
    select.name = "codigoProduto";
    select.required = true;

    const vazio = document.createElement("option");
    vazio.value = "";
    vazio.textContent = "Selecione um produto";
    select.appendChild(vazio);

    produtosDisponiveis.forEach((p) => {
        const opcao = document.createElement("option");
        opcao.value = p.codigo;
        opcao.textContent = p.nome + " - Estoque: " + p.quantidadeEmEstoque;
        opcao.disabled = p.quantidadeEmEstoque <= 0;
        select.appendChild(opcao);
    });

    return select;
}

function adicionarProduto() {
    const item = document.createElement("div");
    item.className = "form-grid produto-item";
    item.style.marginTop = "15px";

    const grupoProduto = document.createElement("div");
    grupoProduto.className = "form-group";
    const labelProduto = document.createElement("label");
    labelProduto.textContent = "Produto";
    grupoProduto.append(labelProduto, criarSelectProdutos());

    const grupoQtd = document.createElement("div");
    grupoQtd.className = "form-group";
    const labelQtd = document.createElement("label");
    labelQtd.textContent = "Quantidade";
    const inputQtd = document.createElement("input");
    inputQtd.type = "number";
    inputQtd.name = "quantidade";
    inputQtd.min = "1";
    inputQtd.value = "1";
    inputQtd.required = true;
    grupoQtd.append(labelQtd, inputQtd);

    const grupoRemover = document.createElement("div");
    grupoRemover.className = "form-group";
    grupoRemover.style.justifyContent = "end";
    const botao = document.createElement("button");
    botao.type = "button";
    botao.className = "primary-button";
    botao.style.background = "#dc3545";
    botao.textContent = "Remover";
    botao.addEventListener("click", () => removerProduto(item));
    grupoRemover.appendChild(botao);

    item.append(grupoProduto, grupoQtd, grupoRemover);
    document.getElementById("lista-produtos").appendChild(item);
}

function removerProduto(item) {
    const itens = document.querySelectorAll("#lista-produtos .produto-item");

    if (itens.length === 1) {
        alert("O pedido precisa ter pelo menos um produto.");
        return;
    }

    item.remove();
}

function reiniciarListaProdutos() {
    document.getElementById("lista-produtos").replaceChildren();
    adicionarProduto();
}

async function carregarClientes() {
    const clientes = await apiGet("/clientes");
    const select = document.getElementById("documentoCliente");

    select.replaceChildren();

    const vazio = document.createElement("option");
    vazio.value = "";
    vazio.textContent = "Selecione um cliente";
    select.appendChild(vazio);

    clientes.forEach((c) => {
        const opcao = document.createElement("option");
        opcao.value = c.documento;
        opcao.textContent = c.nome + " - " + c.documento;
        select.appendChild(opcao);
    });
}

async function carregarPedidos() {
    const pedidos = await apiGet("/pedidos");

    preencherTabela(
        "tabela-pedidos",
        pedidos.map((p) => criarLinha([
            p.numero,
            p.clienteNome,
            formatarData(p.data),
            p.situacao
        ])),
        4,
        "Nenhum pedido registrado."
    );
}

async function carregarProdutosDoPedido() {
    produtosDisponiveis = await apiGet("/produtos");
    reiniciarListaProdutos();
}

async function iniciar() {
    try {
        await Promise.all([
            carregarClientes(),
            carregarProdutosDoPedido(),
            carregarPedidos()
        ]);
    } catch (e) {
        mostrarErro(e.message);
    }
}

document.getElementById("btn-adicionar-produto")
    .addEventListener("click", adicionarProduto);

document.getElementById("form-pedido").addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const form = evento.target;
    const dados = lerFormulario(form);

    const itens = [...document.querySelectorAll("#lista-produtos .produto-item")]
        .map((item) => ({
            codigoProduto: item.querySelector("select").value,
            quantidade: Number(item.querySelector("input").value)
        }));

    try {
        await apiPost("/pedidos", {
            numero: dados.numero,
            documentoCliente: dados.documentoCliente,
            data: dados.data,
            itens: itens
        });

        mostrarSucesso("Pedido cadastrado com sucesso!");
        form.reset();
        await Promise.all([carregarProdutosDoPedido(), carregarPedidos()]);
    } catch (e) {
        mostrarErro("Não foi possível cadastrar o pedido: " + e.message);
    }
});

iniciar();
