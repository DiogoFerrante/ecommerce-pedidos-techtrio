async function carregarPedidosPendentes() {
    const pedidos = await apiGet("/pedidos");
    const select = document.getElementById("pedidoId");

    select.replaceChildren();

    const vazio = document.createElement("option");
    vazio.value = "";
    vazio.textContent = "Selecione um pedido";
    select.appendChild(vazio);

    pedidos
        .filter((p) => p.situacao !== "PAGO")
        .forEach((p) => {
            const opcao = document.createElement("option");
            opcao.value = p.id;
            opcao.textContent = p.numero + " - " + p.situacao;
            select.appendChild(opcao);
        });
}

async function carregarPagamentos() {
    const pagamentos = await apiGet("/pagamentos");

    preencherTabela(
        "tabela-pagamentos",
        pagamentos.map((p) => criarLinha([
            p.tipo,
            formatarMoeda(p.valor),
            formatarData(p.dataDoPagamento),
            p.situacao,
            p.comprovante,
            p.detalhe
        ])),
        6,
        "Nenhum pagamento registrado."
    );
}

async function iniciar() {
    try {
        await Promise.all([carregarPedidosPendentes(), carregarPagamentos()]);
    } catch (e) {
        mostrarErro(e.message);
    }
}

// Converte "" em null e campos numéricos em número.
const texto = (v) => (v === undefined || v === "" ? null : v);
const numero = (v) => (v === undefined || v === "" ? null : Number(v));

document.getElementById("form-pagamento").addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const form = evento.target;
    const d = lerFormulario(form);

    try {
        const pagamento = await apiPost("/pagamentos", {
            pedidoId: numero(d.pedidoId),
            tipo: d.tipo,
            chavePix: texto(d.chavePix),
            codigoBarras: texto(d.codigoBarras),
            numeroCartao: texto(d.numeroCartao),
            nomeTitular: texto(d.nomeTitular),
            bandeira: texto(d.bandeira),
            parcelas: numero(d.parcelas),
            valorRecebido: numero(d.valorRecebido)
        });

        mostrarSucesso("Pagamento registrado! Situação: " + pagamento.situacao);
        form.reset();
        await Promise.all([carregarPedidosPendentes(), carregarPagamentos()]);
    } catch (e) {
        mostrarErro("Não foi possível processar o pagamento: " + e.message);
    }
});

iniciar();
