async function carregarProdutos() {
    try {
        const produtos = await apiGet("/produtos");

        preencherTabela(
            "tabela-produtos",
            produtos.map((p) => criarLinha([
                p.codigo,
                p.nome,
                formatarMoeda(p.preco),
                p.quantidadeEmEstoque
            ])),
            4,
            "Nenhum produto cadastrado."
        );
    } catch (e) {
        mostrarErro(e.message);
    }
}

document.getElementById("form-produto").addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const form = evento.target;
    const dados = lerFormulario(form);

    try {
        await apiPost("/produtos", {
            codigo: dados.codigo,
            nome: dados.nome,
            preco: Number(dados.preco),
            quantidadeEmEstoque: Number(dados.quantidadeEmEstoque)
        });

        mostrarSucesso("Produto cadastrado com sucesso!");
        form.reset();
        carregarProdutos();
    } catch (e) {
        mostrarErro("Não foi possível cadastrar o produto: " + e.message);
    }
});

carregarProdutos();
