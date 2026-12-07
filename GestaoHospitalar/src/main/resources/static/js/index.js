async function requisitarCadastro(recurso, opcoes) {
    if (["POST", "PUT", "PATCH", "DELETE"].includes(opcoes?.method)) {
        const csrf = await obterTokenCsrf();
        const headers = new Headers(opcoes.headers);
        headers.set(csrf.headerName, csrf.token);
        opcoes = { ...opcoes, headers };
    }
    const resposta = await fetch(recurso, opcoes).catch(() => {
        throw new Error("Não foi possível conectar ao servidor. Tente novamente.");
    });
    if (resposta.redirected && new URL(resposta.url).pathname === "/index.html") {
        window.location.replace("/index.html");
        throw new Error("Entre novamente para acessar o sistema.");
    }
    if (!resposta.ok) {
        const problema = await resposta.json().catch(() => null);
        throw new Error(problema?.detail || "Não foi possível concluir a operação. Confira os dados e tente novamente.");
    }
    return resposta.json();
}

function obterTokenCsrf() {
    return requisitarCadastro("/csrf", { cache: "no-store" });
}

async function enviarFormularioSeguro(formulario) {
    const csrf = await obterTokenCsrf();
    const campo = document.createElement("input");
    campo.type = "hidden";
    campo.name = csrf.parameterName;
    campo.value = csrf.token;
    formulario.appendChild(campo);
    formulario.submit();
}

function carregarSidebar() {

    const sidebar = document.getElementById("sidebar");

    if (!sidebar) {
        return;
    }

    fetch("components/sidebar.html")
        .then(response => {

            if (!response.ok) {
                throw new Error("Não foi possível carregar a sidebar.");
            }

            return response.text();

        })
        .then(data => {

            sidebar.innerHTML = data;

            destacarPagina();
            sidebar.querySelector("#form-sair").addEventListener("submit", sair);

        })
        .catch(error => {

            console.error("Erro ao carregar a sidebar:", error);

        });

}

async function sair(evento) {
    evento.preventDefault();
    const formulario = evento.currentTarget;
    const botao = formulario.querySelector("button");
    if (botao.disabled) return;

    const aviso = document.getElementById("sair-erro");
    aviso.hidden = true;
    botao.disabled = true;
    try {
        await enviarFormularioSeguro(formulario);
    } catch (erro) {
        aviso.textContent = erro.message;
        aviso.hidden = false;
        botao.disabled = false;
    }
}

function destacarPagina() {

    const paginaAtual = window.location.pathname.split("/").pop();

    const links = document.querySelectorAll(".menu-item[href]");

    links.forEach(link => {

        const paginaLink = link.getAttribute("href");

        if (paginaLink === paginaAtual) {

            link.classList.add("active");
            link.setAttribute("aria-current", "page");

        }

    });

}

async function carregarUsuario() {
    const cabecalho = document.querySelector(".page-header");
    if (!cabecalho) return;

    try {
        const { usuario } = await requisitarCadastro("/usuario-atual", { cache: "no-store" });
        const perfil = document.createElement("div");
        perfil.className = "usuario";

        const avatar = document.createElement("span");
        avatar.className = "avatar";
        avatar.setAttribute("aria-hidden", "true");
        avatar.textContent = usuario[0].toUpperCase();

        const nome = document.createElement("strong");
        nome.textContent = usuario;

        perfil.append(avatar, nome);
        cabecalho.append(perfil);
    } catch (erro) {
        console.error("Erro ao carregar o usuário da sessão:", erro);
    }
}

carregarUsuario();

function formatarData(data) {
    return data.split("-").reverse().join("/");
}

function dataHoje() {
    const hoje = new Date();
    return [hoje.getFullYear(), String(hoje.getMonth() + 1).padStart(2, "0"), String(hoje.getDate()).padStart(2, "0")].join("-");
}

function adicionarCelula(linha, texto) {
    const celula = linha.insertCell();
    celula.textContent = texto;
    return celula;
}

function adicionarStatus(linha, texto) {
    const celula = linha.insertCell();
    const status = document.createElement("span");
    status.textContent = texto;
    status.className = "status confirmado";

    if (texto === "Aguardando" || texto === "Alta prevista") {
        status.className = "status aguardando";
    }

    if (texto === "Cancelada") {
        status.className = "status cancelada";
    }

    celula.appendChild(status);
}

function adicionarBotao(celula, texto, classe) {
    const botao = document.createElement("button");
    botao.type = "button";
    botao.textContent = texto;
    botao.className = classe;
    celula.appendChild(botao);
    return botao;
}

function dataParaFormulario(data) {
    return data.split("/").reverse().join("-");
}
