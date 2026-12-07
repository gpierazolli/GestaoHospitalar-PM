carregarSidebar();

const formIndicadores = document.getElementById("form-indicadores");
const inicio = document.getElementById("inicio");
const fim = document.getElementById("fim");
const botaoPeriodo = formIndicadores.querySelector("button[type=submit]");
const erroDashboard = document.getElementById("dashboard-erro");

const modalidades = {
    ROTINA: "Consulta de rotina",
    ESPECIALIZADA: "Consulta especializada",
    EMERGENCIA: "Emergência",
    CIRURGIA: "Cirurgia",
};
const situacoes = {
    AGENDADO: "Agendada",
    CONFIRMADO: "Confirmada",
    EM_ATENDIMENTO: "Em atendimento",
    CONCLUIDO: "Concluída",
    CANCELADO: "Cancelada",
    NAO_COMPARECEU: "Não compareceu",
};

fim.value = dataHoje();
inicio.value = fim.value.slice(0, 7) + "-01";
formIndicadores.addEventListener("submit", evento => {
    evento.preventDefault();
    carregarIndicadores();
});
carregarIndicadores();

async function carregarIndicadores() {
    const periodo = new URLSearchParams(new FormData(formIndicadores));
    botaoPeriodo.disabled = true;
    erroDashboard.hidden = true;

    try {
        const dados = await requisitarCadastro("/indicadores?" + periodo);
        renderizarIndicadores(dados);
    } catch (erro) {
        erroDashboard.textContent = erro.message;
        erroDashboard.hidden = false;
    } finally {
        botaoPeriodo.disabled = false;
    }
}

function renderizarIndicadores(dados) {
    document.getElementById("resumo-pacientes").textContent = dados.pacientesCadastrados;
    document.getElementById("resumo-consultas").textContent = dados.consultasHoje.length;
    document.getElementById("resumo-medicos").textContent = dados.profissionaisCadastrados;
    document.getElementById("resumo-internados").textContent = dados.pacientesInternados;
    document.getElementById("resumo-altas").textContent = dados.altasPrevistas;
    document.getElementById("resumo-entradas").textContent = dados.novasInternacoesHoje;
    document.getElementById("quartos-disponiveis").textContent = dados.quartosDisponiveis;
    document.getElementById("quartos-ocupados").textContent = dados.quartosOcupados;
    document.getElementById("consultas-realizadas").textContent = dados.consultasRealizadas;

    const tabelaModalidades = document.getElementById("atendimentos-modalidade");
    tabelaModalidades.replaceChildren();
    for (const [modalidade, rotulo] of Object.entries(modalidades)) {
        const linha = tabelaModalidades.insertRow();
        adicionarCelula(linha, rotulo);
        adicionarCelula(linha, dados.atendimentosPorModalidade[modalidade]);
    }

    const tabelaProfissionais = document.getElementById("atendimentos-profissional");
    tabelaProfissionais.replaceChildren();
    for (const profissional of dados.atendimentosPorProfissional) {
        const linha = tabelaProfissionais.insertRow();
        adicionarCelula(linha, profissional.nome);
        adicionarCelula(linha, profissional.total);
    }
    document.getElementById("sem-profissionais").hidden = dados.atendimentosPorProfissional.length > 0;

    const tabelaConsultas = document.getElementById("consultas-hoje");
    tabelaConsultas.replaceChildren();
    for (const consulta of dados.consultasHoje) {
        const linha = tabelaConsultas.insertRow();
        adicionarCelula(linha, consulta.horarioInicio?.slice(0, 5) || "—");
        adicionarCelula(linha, consulta.pacienteNome);
        adicionarCelula(linha, consulta.profissionalNome);
        adicionarStatus(linha, situacoes[consulta.situacao]);
    }
    document.getElementById("sem-consultas").hidden = dados.consultasHoje.length > 0;
}
