carregarSidebar();

const tabelaMedicos = document.querySelector("#tabelaMedicos tbody");
let medicoSelecionado = null;

const campoTipo = document.getElementById("tipo");
const campoEspecialidade = document.getElementById("especialidade");
const campoAreas = document.getElementById("areas");
const TIPOS_PROFISSIONAL = { clinico: "Médico clínico", especialista: "Médico especialista", cirurgiao: "Cirurgião" };

document.getElementById("telefone").addEventListener("input", aplicarMascaraTelefone);
formulario.addEventListener("submit", cadastrarMedico);
tabelaMedicos.addEventListener("click", selecionarMedico);
document.getElementById("editar-detalhes").addEventListener("click", editarMedico);
campoTipo.addEventListener("change", ajustarCamposPorTipo);
// roda depois do limparFormulario() do cadastro.js (que também escuta o "close")
modal.addEventListener("close", function () {
    campoTipo.disabled = false;
    ajustarCamposPorTipo();
});

iniciarListagem(async function () {
    await carregarAreas();
    await carregarMedicos();
});

async function carregarMedicos() {
    const profissionais = await requisitarCadastro("/profissionais");
    tabelaMedicos.replaceChildren();
    for (const profissional of profissionais) {
        preencherLinhaMedico(tabelaMedicos.insertRow(), profissional);
    }
}

async function carregarAreas() {
    const areas = await requisitarCadastro("/areas-cirurgicas");
    const lista = document.getElementById("lista-areas");
    lista.replaceChildren();
    for (const area of areas) lista.appendChild(new Option(area.nome));
}

// Cada tipo de profissional pede campos diferentes: especialista -> especialidade; cirurgião -> áreas cirúrgicas.
function ajustarCamposPorTipo() {
    const tipo = campoTipo.value;
    document.getElementById("grupo-especialidade").hidden = tipo !== "especialista";
    document.getElementById("grupo-areas").hidden = tipo !== "cirurgiao";
    campoEspecialidade.required = tipo === "especialista";
    campoAreas.required = tipo === "cirurgiao";
}

function preencherLinhaMedico(linha, dados) {
    linha.registro = dados;
    linha.replaceChildren();
    adicionarCelula(linha, dados.nome);

    let crm = dados.registroProfissional;
    if (dados.uf) crm += " / " + dados.uf;
    adicionarCelula(linha, crm);
    adicionarCelula(linha, especialidadeProfissional(dados));

    const acoes = linha.insertCell();
    adicionarBotao(acoes, "Ver perfil", "action-button");
    adicionarBotao(acoes, "Editar", "action-button");
}

function selecionarMedico(evento) {
    const botao = evento.target.closest("button");
    if (!botao) return;
    medicoSelecionado = botao.closest("tr");
    if (botao.textContent === "Editar") {
        editarMedico();
    } else {
        visualizarMedico();
    }
}

function visualizarMedico() {
    const dados = medicoSelecionado.registro;
    abrirDetalhes("Perfil do médico");
    adicionarDetalhe("Nome completo", dados.nome);
    adicionarDetalhe("Tipo", TIPOS_PROFISSIONAL[dados.tipo]);
    adicionarDetalhe("Registro profissional", dados.registroProfissional);
    adicionarDetalhe("UF do registro", dados.uf);
    adicionarDetalhe(dados.tipo === "cirurgiao" ? "Áreas cirúrgicas" : "Especialidade", especialidadeProfissional(dados));
    adicionarDetalhe("Telefone", dados.telefone);
    adicionarDetalhe("E-mail", dados.email);
}

function editarMedico() {
    const dados = medicoSelecionado.registro;
    document.getElementById("nome").value = dados.nome;
    document.getElementById("crm").value = dados.registroProfissional;
    document.getElementById("uf").value = dados.uf || "";
    campoTipo.value = dados.tipo;
    campoTipo.disabled = true; // o tipo não muda depois de cadastrado
    campoEspecialidade.value = dados.tipo === "especialista" ? dados.especialidade : "";
    campoAreas.value = dados.tipo === "cirurgiao" ? (dados.areasCirurgicas || []).join(", ") : "";
    document.getElementById("telefone").value = dados.telefone || "";
    document.getElementById("email").value = dados.email || "";
    ajustarCamposPorTipo();
    prepararEdicao(medicoSelecionado, "Editar médico");
}

function cadastrarMedico(evento) {
    evento.preventDefault();
    if (!validarFormulario()) return;

    const tipo = campoTipo.value;
    const dados = {
        tipo: tipo,
        nome: document.getElementById("nome").value.trim(),
        registroProfissional: document.getElementById("crm").value,
        uf: document.getElementById("uf").value,
        telefone: document.getElementById("telefone").value,
        email: document.getElementById("email").value.trim()
    };
    if (tipo === "especialista") {
        dados.especialidade = campoEspecialidade.value;
    }
    if (tipo === "cirurgiao") {
        dados.areasCirurgicas = campoAreas.value.split(",").map(function (area) { return area.trim(); }).filter(Boolean);
    }

    // Grava na API (e portanto no banco); a linha da tabela é montada com a resposta do servidor.
    salvarRegistro("/profissionais", dados, tabelaMedicos, preencherLinhaMedico, function () {
        pesquisarMedico();
        carregarAreas().catch(console.error);
    });
}

const pesquisaMedico = document.getElementById("pesquisaMedico");
pesquisaMedico.addEventListener("input", pesquisarMedico);

function pesquisarMedico() {
    const texto = pesquisaMedico.value.toLowerCase();
    for (const linha of tabelaMedicos.rows) {
        const dados = linha.registro;
        const informacoes = dados.nome + " " + dados.registroProfissional + " " + (dados.uf || "") + " " + especialidadeProfissional(dados);
        linha.hidden = !informacoes.toLowerCase().includes(texto);
    }
}
