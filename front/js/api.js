// Configuração e funções compartilhadas pelas páginas.
// Se a API estiver em outro endereço, altere somente a linha abaixo.
const API_URL = "http://localhost:8080/api";

/**
 * Faz uma requisição à API e devolve o JSON da resposta.
 * Em caso de erro HTTP, lança um Error com a mensagem enviada pelo back-end.
 */
async function api(caminho, opcoes = {}) {
    let resposta;

    try {
        resposta = await fetch(API_URL + caminho, {
            headers: { "Content-Type": "application/json" },
            ...opcoes
        });
    } catch (e) {
        throw new Error(
            "Não foi possível conectar à API. Verifique se o back-end está em execução."
        );
    }

    let corpo = null;
    try {
        corpo = await resposta.json();
    } catch (e) {
        // resposta sem corpo
    }

    if (!resposta.ok) {
        throw new Error(
            (corpo && corpo.erro) || "Erro inesperado (HTTP " + resposta.status + ")."
        );
    }

    return corpo;
}

function apiGet(caminho) {
    return api(caminho);
}

function apiPost(caminho, dados) {
    return api(caminho, { method: "POST", body: JSON.stringify(dados) });
}

// Mensagens de sucesso/erro no topo da página.
function mostrarMensagem(tipo, texto) {
    const area = document.getElementById("mensagens");
    area.replaceChildren();

    const div = document.createElement("div");
    div.className = "message " + tipo;
    div.textContent = texto;
    area.appendChild(div);

    window.scrollTo({ top: 0, behavior: "smooth" });
}

const mostrarSucesso = (texto) => mostrarMensagem("success", texto);
const mostrarErro = (texto) => mostrarMensagem("error", texto);

function formatarMoeda(valor) {
    return Number(valor).toLocaleString("pt-BR", {
        style: "currency",
        currency: "BRL"
    });
}

// "2026-12-10" -> "10/12/2026"
function formatarData(iso) {
    if (!iso) return "";
    const [ano, mes, dia] = iso.split("-");
    return dia + "/" + mes + "/" + ano;
}

// Cria uma <tr> com células de texto (textContent evita injeção de HTML).
function criarLinha(valores) {
    const tr = document.createElement("tr");

    valores.forEach((valor) => {
        const td = document.createElement("td");
        td.textContent = valor ?? "";
        tr.appendChild(td);
    });

    return tr;
}

// Preenche o <tbody> com as linhas, ou com a mensagem de lista vazia.
function preencherTabela(idTbody, linhas, colunas, textoVazio) {
    const tbody = document.getElementById(idTbody);
    tbody.replaceChildren();

    if (linhas.length === 0) {
        const tr = document.createElement("tr");
        const td = document.createElement("td");
        td.colSpan = colunas;
        td.className = "empty-message";
        td.textContent = textoVazio;
        tr.appendChild(td);
        tbody.appendChild(tr);
        return;
    }

    linhas.forEach((linha) => tbody.appendChild(linha));
}

// Lê um <form> como objeto { name: value }.
function lerFormulario(form) {
    return Object.fromEntries(new FormData(form).entries());
}
