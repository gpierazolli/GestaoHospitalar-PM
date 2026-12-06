carregarSidebar();

const tabelaCirurgia = document.querySelector("#tabelaCirurgias tbody");
let registroSelecionado = null;

const SITUACOES_CIRURGIA = {
    AGENDADO: "Aguardando",
    EM_ANDAMENTO: "Em andamento",
    CONCLUIDO: "Concluída",
    CANCELADO: "Cancelada",
};

const pesquisaCirurgia = document.querySelector(".search-box input");

formulario.addEventListener("submit", cadastrarCirurgia);
tabelaCirurgia.addEventListener("click", selecionarCirurgia);
document.getElementById("editar-detalhes").addEventListener("click", editarCirurgia);
pesquisaCirurgia.addEventListener("input", pesquisarCirurgia);

iniciarListagem(async function () {
    const pacientes = await requisitarCadastro("/pacientes");
    const profissionais = await requisitarCadastro("/profissionais");
    const cirurgioes = profissionais.filter(function (p) { return p.tipo === "cirurgiao"; });
    preencherOpcoes(document.getElementById("paciente"), pacientes, function (p) { return p.nome; });
    preencherOpcoes(document.getElementById("cirurgiao"), cirurgioes, function (p) {
        return p.nome + " - " + especialidadeProfissional(p);
    });
    await carregarCatalogo();
    await carregarCirurgias();
});

// Áreas cirúrgicas e salas já cadastradas (a sala nova é criada ao agendar).
async function carregarCatalogo() {
    const areas = await requisitarCadastro("/areas-cirurgicas");
    const salas = await requisitarCadastro("/salas-cirurgicas");
    const campoArea = document.getElementById("area");
    campoArea.options.length = 1;
    for (const area of areas) campoArea.add(new Option(area.nome, area.nome));
    const lista = document.getElementById("lista-salas");
    lista.replaceChildren();
    for (const sala of salas) lista.appendChild(new Option(sala.nome));
}

async function carregarCirurgias() {
    const cirurgias = await requisitarCadastro("/cirurgias");
    tabelaCirurgia.replaceChildren();
    for (const cirurgia of cirurgias) {
        preencherLinhaCirurgia(tabelaCirurgia.insertRow(), cirurgia);
    }
}

function hora(valor) {
    return valor ? valor.slice(0, 5) : "";
}

function preencherLinhaCirurgia(linha, dados) {
    linha.registro = dados;
    linha.replaceChildren();
    adicionarCelula(linha, dados.paciente.nome);
    adicionarCelula(linha, dados.cirurgiao.nome);
    adicionarCelula(linha, dados.salaCirurgica.nome);
    adicionarCelula(linha, formatarData(dados.dataPrevista));
    adicionarCelula(linha, hora(dados.horarioPrevisto) + " - " + hora(dados.horarioFim));
    adicionarStatus(linha, SITUACOES_CIRURGIA[dados.status] || dados.status);

    const acoes = linha.insertCell();
    adicionarBotao(acoes, "Visualizar", "action-button");
    adicionarBotao(acoes, "Editar", "action-button");
}

function selecionarCirurgia(evento) {
    const botao = evento.target.closest("button");
    if (!botao) return;

    registroSelecionado = botao.closest("tr");
    if (botao.textContent.trim() === "Editar") {
        editarCirurgia();
    } else {
        visualizarCirurgia();
    }
}

function visualizarCirurgia() {
    const dados = registroSelecionado.registro;
    abrirDetalhes("Detalhes da cirurgia");
    adicionarDetalhe("Paciente", dados.paciente.nome);
    adicionarDetalhe("Cirurgião", dados.cirurgiao.nome);
    adicionarDetalhe("Procedimento", dados.descricao);
    adicionarDetalhe("Área cirúrgica", dados.areaCirurgica);
    adicionarDetalhe("Sala cirúrgica", dados.salaCirurgica.nome);
    adicionarDetalhe("Data", formatarData(dados.dataPrevista));
    adicionarDetalhe("Horário", hora(dados.horarioPrevisto) + " às " + hora(dados.horarioFim));
    adicionarDetalhe("Status", SITUACOES_CIRURGIA[dados.status]);
}

function editarCirurgia() {
    const dados = registroSelecionado.registro;
    document.getElementById("paciente").value = dados.paciente.id;
    document.getElementById("cirurgiao").value = dados.cirurgiao.id;
    document.getElementById("area").value = dados.areaCirurgica;
    document.getElementById("procedimento").value = dados.descricao || "";
    document.getElementById("sala").value = dados.salaCirurgica.nome;
    document.getElementById("status").value = dados.status;
    document.getElementById("data").value = dados.dataPrevista;
    document.getElementById("horario").value = hora(dados.horarioPrevisto);
    document.getElementById("duracao").value = dados.duracaoMinutos;
    prepararEdicao(registroSelecionado, "Editar cirurgia");
}

function cadastrarCirurgia(evento) {
    evento.preventDefault();
    if (!validarFormulario()) return;

    const procedimento = document.getElementById("procedimento").value.trim();
    const dados = {
        descricao: procedimento,
        tipoCirurgia: procedimento,
        areaCirurgica: document.getElementById("area").value,
        paciente: { id: Number(document.getElementById("paciente").value) },
        cirurgiao: { id: Number(document.getElementById("cirurgiao").value), tipo: "cirurgiao" },
        salaCirurgica: { nome: document.getElementById("sala").value.trim() },
        dataPrevista: document.getElementById("data").value,
        horarioPrevisto: document.getElementById("horario").value,
        duracaoMinutos: Number(document.getElementById("duracao").value),
        status: document.getElementById("status").value,
    };

    // A API valida sala, cirurgião, paciente e habilitação antes de gravar no banco.
    salvarRegistro("/cirurgias", dados, tabelaCirurgia, preencherLinhaCirurgia, function () {
        pesquisarCirurgia();
        carregarCatalogo().catch(console.error);
    });
}

function pesquisarCirurgia() {
    const texto = pesquisaCirurgia.value.toLowerCase();
    for (const linha of tabelaCirurgia.rows) {
        const dados = linha.registro;
        const informacoes = dados.paciente.nome + " " + dados.cirurgiao.nome + " " + dados.salaCirurgica.nome;
        linha.hidden = !informacoes.toLowerCase().includes(texto);
    }
}
