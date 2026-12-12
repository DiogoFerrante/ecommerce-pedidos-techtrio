async function carregarDashboard() {
    try {
        const d = await apiGet("/dashboard");

        document.getElementById("totalProdutos").textContent = d.totalProdutos;
        document.getElementById("totalClientes").textContent = d.totalClientes;
        document.getElementById("totalPedidos").textContent = d.totalPedidos;
        document.getElementById("totalPagamentos").textContent = d.totalPagamentos;
    } catch (e) {
        mostrarErro(e.message);
    }
}

carregarDashboard();
