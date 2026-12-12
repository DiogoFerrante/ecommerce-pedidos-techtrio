async function carregarClientes() {
    try {
        const clientes = await apiGet("/clientes");

        preencherTabela(
            "tabela-clientes",
            clientes.map((c) => criarLinha([
                c.nome,
                c.documento,
                c.email,
                c.telefone,
                c.endereco
            ])),
            5,
            "Nenhum cliente cadastrado."
        );
    } catch (e) {
        mostrarErro(e.message);
    }
}

document.getElementById("form-cliente").addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const form = evento.target;

    try {
        await apiPost("/clientes", lerFormulario(form));

        mostrarSucesso("Cliente cadastrado com sucesso!");
        form.reset();
        carregarClientes();
    } catch (e) {
        mostrarErro("Não foi possível cadastrar o cliente: " + e.message);
    }
});

carregarClientes();
