carregarSidebar();

const tabelaConsulta = document.querySelector("#tabelaConsultas tbody");
let registroSelecionado = null;
let profissionais = [];

const TIPOS = {
    ROTINA: "Consulta de rotina",
    ESPECIALIZADA: "Consulta especializada",
    EMERGENCIA: "Emergência",
    CIRURGIA: "Cirurgia",
};
const SITUACOES = {
    AGENDADO: "Aguardando",
    CONFIRMADO: "Confirmada",
    EM_ATENDIMENTO: "Em atendimento",
    CONCLUIDO: "Concluída",
    CANCELADO: "Cancelada",
    NAO_COMPARECEU: "Não compareceu",
};
const PRIORIDADES = { CRITICA: "Crítica", ALTA: "Alta", MODERADA: "Moderada", BAIXA: "Baixa" };

const campoTipo = document.getElementById("tipo");
const campoMedico = document.getElementById("medico");
const pesquisaConsulta = document.querySelector(".search-box input");
const filtroPrioridade = document.getElementById("filtro-prioridade");
let ordenarPorPrioridade = false;

campoTipo.addEventListener("change", ajustarCamposPorTipo);
campoMedico.addEventListener("change", preencherEspecialidade);
formulario.addEventListener("submit", cadastrarConsulta);
tabelaConsulta.addEventListener("click", selecionarConsulta);
document.getElementById("editar-detalhes").addEventListener("click", editarConsulta);
pesquisaConsulta.addEventListener("input", pesquisarConsulta);
modal.addEventListener("close", function () {
    campoTipo.disabled = false;
    ajustarCamposPorTipo();
});

for (const id of ["filtro-paciente", "filtro-profissional", "filtro-situacao", "filtro-tipo"]) {
    document.getElementById(id).addEventListener("change", recarregar);
}
filtroPrioridade.addEventListener("click", function () {
    ordenarPorPrioridade = !ordenarPorPrioridade;
    filtroPrioridade.setAttribute("aria-pressed", String(ordenarPorPrioridade));
    recarregar();
});
document.getElementById("filtro-limpar").addEventListener("click", function () {
    for (const id of ["filtro-paciente", "filtro-profissional", "filtro-situacao", "filtro-tipo"]) {
        document.getElementById(id).value = "";
    }
    ordenarPorPrioridade = false;
    filtroPrioridade.setAttribute("aria-pressed", "false");
    recarregar();
});

iniciarListagem(async function () {
    const pacientes = await requisitarCadastro("/pacientes");
    profissionais = await requisitarCadastro("/profissionais");
    preencherOpcoes(document.getElementById("paciente"), pacientes, function (p) { return p.nome; });
    preencherOpcoes(campoMedico, profissionais, function (p) { return p.nome + " - " + especialidadeProfissional(p); });
    preencherOpcoes(document.getElementById("filtro-paciente"), pacientes, function (p) { return p.nome; });
    preencherOpcoes(document.getElementById("filtro-profissional"), profissionais, function (p) { return p.nome; });
    await carregarAtendimentos();
});

function recarregar() {
    carregarAtendimentos().catch(function (erro) {
        console.error(erro);
        const aviso = document.getElementById("listagem-erro");
        aviso.textContent = erro.message;
        aviso.hidden = false;
    });
}

async function carregarAtendimentos() {
    const parametros = new URLSearchParams();
    const filtros = {
        pacienteId: document.getElementById("filtro-paciente").value,
        profissionalId: document.getElementById("filtro-profissional").value,
        situacao: document.getElementById("filtro-situacao").value,
        tipo: document.getElementById("filtro-tipo").value,
    };
    if (ordenarPorPrioridade) delete filtros.tipo;
    for (const [nome, valor] of Object.entries(filtros)) {
        if (valor) parametros.set(nome, valor);
    }
    const rota = ordenarPorPrioridade ? "/atendimentos/emergencias" : "/atendimentos";
    const consulta = parametros.toString();
    const atendimentos = await requisitarCadastro(rota + (consulta ? "?" + consulta : ""));

    document.getElementById("titulo-listagem").textContent =
        ordenarPorPrioridade ? "Emergências por prioridade" : "Atendimentos agendados";
    document.getElementById("listagem-erro").hidden = true;
    tabelaConsulta.replaceChildren();
    for (const atendimento of atendimentos) {
        preencherLinhaConsulta(tabelaConsulta.insertRow(), atendimento);
    }
    pesquisarConsulta();
}

function hora(valor) {
    return valor ? valor.slice(0, 5) : "";
}

function rotuloTipo(dados) {
    let texto = TIPOS[dados.tipo] || dados.tipo;
    if (dados.prioridade) texto += " (" + PRIORIDADES[dados.prioridade] + ")";
    return texto;
}

function preencherLinhaConsulta(linha, dados) {
    linha.registro = dados;
    linha.replaceChildren();
    adicionarCelula(linha, dados.pacienteNome);
    adicionarCelula(linha, dados.profissionalNome);
    adicionarCelula(linha, rotuloTipo(dados));
    adicionarCelula(linha, formatarData(dados.data));
    adicionarCelula(linha, hora(dados.horarioInicio) + " - " + hora(dados.horarioFim));
    adicionarStatus(linha, SITUACOES[dados.situacao] || dados.situacao);

    const acoes = linha.insertCell();
    adicionarBotao(acoes, "Visualizar", "action-button");
    adicionarBotao(acoes, "Editar", "action-button");
}

function selecionarConsulta(evento) {
    const botao = evento.target.closest("button");
    if (!botao) return;

    registroSelecionado = botao.closest("tr");
    if (botao.textContent.trim() === "Editar") {
        editarConsulta();
    } else {
        visualizarConsulta();
    }
}

async function visualizarConsulta() {
    const dados = registroSelecionado.registro;
    abrirDetalhes("Detalhes do atendimento");
    adicionarDetalhe("Paciente", dados.pacienteNome);
    adicionarDetalhe("Profissional", dados.profissionalNome);
    adicionarDetalhe("Tipo", TIPOS[dados.tipo]);
    if (dados.prioridade) adicionarDetalhe("Prioridade", PRIORIDADES[dados.prioridade]);
    if (dados.sala) adicionarDetalhe("Sala cirúrgica", dados.sala);
    adicionarDetalhe("Data", formatarData(dados.data));
    adicionarDetalhe("Horário", hora(dados.horarioInicio) + " às " + hora(dados.horarioFim));
    adicionarDetalhe("Situação", SITUACOES[dados.situacao]);
    if (dados.categoria === "CIRURGIA") return;

    const motivo = adicionarDetalhe("Motivo", "Carregando…");
    const observacoes = adicionarDetalhe("Observações médicas", "Carregando…");
    try {
        const consulta = await requisitarCadastro("/consultas/" + dados.id);
        motivo.textContent = consulta.motivo || "Não informado";
        observacoes.textContent = consulta.observacoes || "Nenhuma observação registrada";
    } catch (erro) {
        motivo.textContent = erro.message;
        observacoes.parentElement.remove();
    }
}

async function editarConsulta() {
    const resumo = registroSelecionado.registro;
    if (resumo.categoria === "CIRURGIA") {
        window.location.href = "cirurgias.html";
        return;
    }
    let consulta;
    try {
        consulta = await requisitarCadastro("/consultas/" + resumo.id);
    } catch (erro) {
        fecharDetalhes();
        const aviso = document.getElementById("listagem-erro");
        aviso.textContent = erro.message;
        aviso.hidden = false;
        return;
    }
    campoTipo.value = consulta.tipo;
    campoTipo.disabled = true;
    document.getElementById("prioridade").value = consulta.prioridade || "";
    document.getElementById("paciente").value = consulta.paciente.id;
    campoMedico.value = consulta.profissional.id;
    document.getElementById("especialidade").value = consulta.especialidade || especialidadeDoMedico();
    document.getElementById("status").value = consulta.status;
    document.getElementById("data").value = consulta.data;
    document.getElementById("horario").value = hora(consulta.horario);
    document.getElementById("duracao").value = consulta.duracaoMinutos;
    document.getElementById("motivo").value = consulta.motivo || "";
    document.getElementById("observacoes").value = consulta.observacoes || "";
    ajustarCamposPorTipo();
    prepararEdicao(registroSelecionado, "Editar consulta");
}

function ajustarCamposPorTipo() {
    const emergencia = campoTipo.value === "emergencia";
    document.getElementById("grupo-prioridade").hidden = !emergencia;
    document.getElementById("prioridade").required = emergencia;
}

function profissionalSelecionado() {
    return profissionais.find(function (p) { return String(p.id) === campoMedico.value; });
}

function especialidadeDoMedico() {
    const profissional = profissionalSelecionado();
    return profissional ? especialidadeProfissional(profissional) : "";
}

function preencherEspecialidade() {
    document.getElementById("especialidade").value = especialidadeDoMedico();
}

async function cadastrarConsulta(evento) {
    evento.preventDefault();
    if (!validarFormulario()) return;
    if (botaoSalvar.disabled) return;

    const tipo = campoTipo.value;
    const profissional = profissionalSelecionado();
    const dados = {
        tipo: tipo,
        paciente: { id: Number(document.getElementById("paciente").value) },
        profissional: { id: profissional.id, tipo: profissional.tipo },
        data: document.getElementById("data").value,
        horario: document.getElementById("horario").value,
        status: document.getElementById("status").value,
        motivo: document.getElementById("motivo").value.trim(),
        observacoes: document.getElementById("observacoes").value.trim(),
    };
    const duracao = document.getElementById("duracao").value;
    if (duracao) dados.duracaoMinutos = Number(duracao);
    if (tipo === "especializada") dados.especialidade = document.getElementById("especialidade").value;
    if (tipo === "emergencia") dados.prioridade = document.getElementById("prioridade").value;

    const emEdicao = registroEmEdicao;
    botaoSalvar.disabled = true;
    try {
        await requisitarCadastro(emEdicao ? "/consultas/" + emEdicao.registro.id : "/consultas", {
            method: emEdicao ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(dados),
        });
    } catch (erro) {
        mostrarErro(erro.message);
        return;
    } finally {
        botaoSalvar.disabled = false;
    }
    await carregarAtendimentos().catch(console.error);
    mostrarSucesso(emEdicao ? "Alterações salvas com sucesso." : "Agendamento realizado com sucesso.");
}

function pesquisarConsulta() {
    const texto = pesquisaConsulta.value.toLowerCase();
    for (const linha of tabelaConsulta.rows) {
        const dados = linha.registro;
        const corresponde = (dados.pacienteNome + " " + dados.profissionalNome).toLowerCase().includes(texto);
        linha.hidden = !corresponde;
    }
}
