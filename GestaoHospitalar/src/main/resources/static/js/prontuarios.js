carregarSidebar();

const tabela = document.querySelector("#tabelaProntuarios tbody");
const listagem = document.getElementById("listagem-prontuarios");
const avisoListagem = document.getElementById("listagem-status");
const pesquisa = document.getElementById("pesquisa-paciente");
const modalProntuario = document.getElementById("modal-prontuario");
const avisoHistorico = document.getElementById("historico-status");
const conteudoHistorico = document.getElementById("historico-conteudo");
const tiposConsulta = { ROTINA: "Consulta de rotina", ESPECIALIZADA: "Consulta especializada", EMERGENCIA: "Emergência" };
const situacoesInternacao = { ATIVA: "Internado", ALTA_PREVISTA: "Alta prevista", ENCERRADA: "Encerrada" };
let carregamentoHistorico;

carregarPacientes();
pesquisa.addEventListener("input", pesquisarPaciente);
tabela.addEventListener("click", evento => {
    const botao = evento.target.closest("button");
    if (botao) abrirProntuario(botao.closest("tr").paciente);
});
modalProntuario.addEventListener("close", () => {
    carregamentoHistorico?.abort();
    document.body.classList.remove("cadastro-aberto");
});

async function carregarPacientes() {
    pesquisa.disabled = true;
    try {
        const pacientes = await requisitarCadastro("/pacientes");
        pacientes.sort((a, b) => a.nome.localeCompare(b.nome, "pt-BR"));
        for (const paciente of pacientes) {
            const linha = tabela.insertRow();
            linha.paciente = paciente;
            adicionarCelula(linha, paciente.nome);
            adicionarCelula(linha, paciente.cpf ?? "—");
            adicionarCelula(linha, dataOuTraco(paciente.nascimento));
            adicionarBotao(linha.insertCell(), "Ver prontuário", "action-button");
        }
        pesquisa.disabled = false;
        pesquisarPaciente();
    } catch (erro) {
        avisoListagem.textContent = erro.message;
    }
}

function pesquisarPaciente() {
    const termo = pesquisa.value.trim().toLocaleLowerCase("pt-BR");
    const cpf = termo.replace(/\D/g, "");
    const buscaPorCpf = cpf !== "" && /^[\d.\-\s]+$/.test(termo);
    let correspondencias = 0;
    for (const linha of tabela.rows) {
        const paciente = linha.paciente;
        const nome = paciente.nome.toLocaleLowerCase("pt-BR");
        const documento = (paciente.cpf ?? "").replace(/\D/g, "");
        linha.hidden = !nome.includes(termo) && !(buscaPorCpf && documento.includes(cpf));
        if (!linha.hidden) correspondencias++;
    }
    avisoListagem.textContent = tabela.rows.length ? "Nenhum paciente encontrado." : "Nenhum paciente cadastrado.";
    avisoListagem.hidden = correspondencias > 0;
    listagem.hidden = correspondencias === 0;
}

async function abrirProntuario(paciente) {
    const requisicao = new AbortController();
    carregamentoHistorico = requisicao;
    document.getElementById("titulo-prontuario").textContent = "Prontuário de " + paciente.nome;
    avisoHistorico.textContent = "Carregando histórico…";
    avisoHistorico.hidden = false;
    conteudoHistorico.hidden = true;
    modalProntuario.showModal();
    document.body.classList.add("cadastro-aberto");

    try {
        const historico = await requisitarCadastro(`/pacientes/${paciente.id}/historico`, { signal: requisicao.signal });
        if (requisicao.signal.aborted) return;
        renderizarHistorico(historico);
        avisoHistorico.hidden = true;
        conteudoHistorico.hidden = false;
    } catch (erro) {
        if (!requisicao.signal.aborted) avisoHistorico.textContent = erro.message;
    }
}

function renderizarHistorico(historico) {
    const consultas = document.getElementById("historico-consultas");
    consultas.replaceChildren();
    if (!historico.consultas.length) consultas.textContent = "Nenhuma consulta concluída.";
    for (const consulta of historico.consultas) {
        adicionarRegistroHistorico(consultas, tiposConsulta[consulta.tipo], [
            ["Data e horário", `${formatarData(consulta.data)} às ${consulta.horario.slice(0, 5)}`],
            ["Profissional", consulta.profissional],
            ["Motivo", consulta.motivo],
            ["Observações médicas", consulta.observacoes],
        ]);
    }

    const internacoes = document.getElementById("historico-internacoes");
    internacoes.replaceChildren();
    if (!historico.internacoes.length) internacoes.textContent = "Nenhuma internação registrada.";
    for (const internacao of historico.internacoes) {
        adicionarRegistroHistorico(internacoes, `Entrada em ${formatarData(internacao.dataEntrada)}`, [
            ["Situação", situacoesInternacao[internacao.status]],
            ["Médico responsável", internacao.profissional],
            ["Quarto", internacao.quarto],
            ["Andar", internacao.andar],
            ["Leito", internacao.leito],
            ["Alta prevista", dataOuTraco(internacao.dataPrevistaAlta)],
            ["Alta efetiva", dataOuTraco(internacao.dataSaida)],
            ["Motivo", internacao.motivo],
            ["Observações", internacao.observacoes],
        ]);
    }
}

function adicionarRegistroHistorico(secao, titulo, campos) {
    const artigo = document.createElement("article");
    artigo.className = "historico-registro";
    const cabecalho = document.createElement("h4");
    cabecalho.textContent = titulo;
    const detalhes = document.createElement("dl");
    detalhes.className = "detalhes-grid";
    for (const [rotulo, valor] of campos) {
        const item = document.createElement("div");
        const termo = document.createElement("dt");
        const descricao = document.createElement("dd");
        termo.textContent = rotulo;
        descricao.textContent = valor == null || valor === "" ? "—" : valor;
        item.append(termo, descricao);
        detalhes.append(item);
    }
    artigo.append(cabecalho, detalhes);
    secao.append(artigo);
}

function dataOuTraco(data) {
    return data ? formatarData(data) : "—";
}
