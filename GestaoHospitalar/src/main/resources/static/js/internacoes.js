carregarSidebar();

const tabelaInternacao = document.querySelector("#tabelaInternacoes tbody");
const tabelaQuartos = document.querySelector("#tabelaQuartos tbody");
const pacienteCampo = document.getElementById("paciente");
const medicoCampo = document.getElementById("medico");
const quartoCampo = document.getElementById("quarto");
const entradaCampo = document.getElementById("entrada");
const previsaoCampo = document.getElementById("data-prevista-alta");
const situacaoCampo = document.getElementById("status");
const observacoesCampo = document.getElementById("observacoes");
const novaInternacao = document.getElementById("nova-internacao");
const editarDetalhes = document.getElementById("editar-detalhes");
const formQuarto = document.getElementById("form-quarto");
const cadastroQuarto = document.getElementById("cadastro-quarto");
const cancelarQuarto = document.getElementById("cancelar-quarto");
const salvarQuarto = formQuarto.querySelector("button[type=submit]");
const erroQuarto = document.getElementById("quarto-erro");

const modalAlta = document.getElementById("modal-alta");
const formAlta = document.getElementById("form-alta");
const confirmarAlta = formAlta.querySelector("button[type=submit]");
const cancelarAlta = document.getElementById("cancelar-alta");
const saidaCampo = document.getElementById("saida");
const erroAlta = document.getElementById("alta-erro");

const statusInternacao = { ATIVA: "Internado", ALTA_PREVISTA: "Alta prevista", ENCERRADA: "Encerrada" };
const tiposQuarto = { ENFERMARIA: "Enfermaria", APARTAMENTO: "Apartamento", UTI: "UTI" };
let medicos = new Map();
let quartos = [];
let registroSelecionado = null;
let quartoEmEdicao = null;

novaInternacao.addEventListener("click", abrirNovaInternacao);
formulario.addEventListener("submit", cadastrarInternacao);
entradaCampo.addEventListener("input", ajustarPrevisao);
situacaoCampo.addEventListener("change", ajustarPrevisao);
tabelaInternacao.addEventListener("click", selecionarInternacao);
editarDetalhes.addEventListener("click", editarInternacao);
formQuarto.addEventListener("submit", gravarQuarto);
tabelaQuartos.addEventListener("click", selecionarQuarto);
cancelarQuarto.addEventListener("click", limparFormularioQuarto);
formAlta.addEventListener("submit", registrarAlta);
cancelarAlta.addEventListener("click", () => modalAlta.close());
modalAlta.addEventListener("cancel", evento => {
    if (confirmarAlta.disabled) evento.preventDefault();
});

iniciarListagem(async () => {
    const [internacoes, pacientes, profissionais, quartosCadastrados] = await Promise.all([
        requisitarCadastro("/internacoes"),
        requisitarCadastro("/pacientes"),
        requisitarCadastro("/profissionais"),
        requisitarCadastro("/quartos"),
    ]);
    medicos = new Map(profissionais.map(profissional => [String(profissional.id), profissional]));
    preencherOpcoes(pacienteCampo, pacientes, paciente => paciente.nome);
    preencherOpcoes(medicoCampo, profissionais, profissional => profissional.nome);
    quartos = quartosCadastrados;

    for (const internacao of internacoes) {
        preencherLinhaInternacao(tabelaInternacao.insertRow(), internacao);
    }
    renderizarQuartos();
    atualizarContadores();
});

function preencherLinhaInternacao(linha, dados) {
    linha.registro = dados;
    linha.replaceChildren();
    adicionarCelula(linha, dados.paciente.nome);
    adicionarCelula(linha, dados.quarto.numero);
    adicionarCelula(linha, dados.leito);
    adicionarCelula(linha, formatarData(dados.dataEntrada));
    adicionarCelula(linha, dados.dataPrevistaAlta ? formatarData(dados.dataPrevistaAlta) : "—");
    adicionarCelula(linha, dados.dataSaida ? formatarData(dados.dataSaida) : "—");
    adicionarCelula(linha, dados.medicoResponsavel?.nome || "—");
    adicionarStatus(linha, statusInternacao[dados.status]);

    const acoes = linha.insertCell();
    adicionarBotao(acoes, "Visualizar", "action-button").dataset.acao = "visualizar";
    if (dados.status !== "ENCERRADA") {
        adicionarBotao(acoes, "Editar", "action-button").dataset.acao = "editar";
        adicionarBotao(acoes, "Registrar alta", "action-button").dataset.acao = "alta";
    }
}

function selecionarInternacao(evento) {
    const botao = evento.target.closest("button[data-acao]");
    if (!botao) return;

    registroSelecionado = botao.closest("tr");
    if (botao.dataset.acao === "alta") {
        abrirAlta();
    } else if (botao.dataset.acao === "editar") {
        editarInternacao();
    } else {
        visualizarInternacao();
    }
}

function visualizarInternacao() {
    const dados = registroSelecionado.registro;
    abrirDetalhes("Detalhes da internação");
    adicionarDetalhe("Paciente", dados.paciente.nome);
    adicionarDetalhe("Quarto", dados.quarto.numero);
    adicionarDetalhe("Andar", dados.quarto.andar?.toString());
    adicionarDetalhe("Leito", dados.leito);
    adicionarDetalhe("Data de entrada", formatarData(dados.dataEntrada));
    adicionarDetalhe("Data prevista de alta", dados.dataPrevistaAlta ? formatarData(dados.dataPrevistaAlta) : "—");
    adicionarDetalhe("Data efetiva de alta", dados.dataSaida ? formatarData(dados.dataSaida) : "—");
    adicionarDetalhe("Médico responsável", dados.medicoResponsavel?.nome);
    adicionarDetalhe("Situação", statusInternacao[dados.status]);
    adicionarDetalhe("Observações", dados.observacoes);
    editarDetalhes.hidden = dados.status === "ENCERRADA";
}

function preencherQuartos(quartoAtual) {
    const opcoes = quartos.filter(quarto => quarto.disponivel || quarto.id === quartoAtual);
    preencherOpcoes(quartoCampo, opcoes, quarto => {
        const unidade = quarto.vagas === 1 ? " vaga" : " vagas";
        return quarto.numero + " · " + quarto.vagas + unidade;
    });
    quartoCampo.options[0].text = opcoes.length ? "Selecione" : "Nenhum quarto com vagas";
    quartoCampo.value = quartoAtual ?? "";
}

function abrirNovaInternacao() {
    preencherQuartos();
    entradaCampo.value = dataHoje();
    ajustarPrevisao();
    abrirModal();
}

function ajustarPrevisao() {
    previsaoCampo.min = entradaCampo.value;
    previsaoCampo.required = situacaoCampo.value === "ALTA_PREVISTA";
}

function editarInternacao() {
    const dados = registroSelecionado.registro;
    pacienteCampo.value = dados.paciente.id;
    medicoCampo.value = dados.medicoResponsavel?.id ?? "";
    preencherQuartos(dados.quarto.id);
    document.getElementById("leito").value = dados.leito;
    entradaCampo.value = dados.dataEntrada;
    previsaoCampo.value = dados.dataPrevistaAlta ?? "";
    situacaoCampo.value = dados.status;
    observacoesCampo.value = dados.observacoes ?? "";
    ajustarPrevisao();
    prepararEdicao(registroSelecionado, "Editar internação");
}

function cadastrarInternacao(evento) {
    evento.preventDefault();
    if (!validarFormulario()) return;

    const medico = medicos.get(medicoCampo.value);
    const dados = {
        paciente: { id: Number(pacienteCampo.value) },
        quarto: { id: Number(quartoCampo.value) },
        medicoResponsavel: { id: medico.id, tipo: medico.tipo },
        leito: document.getElementById("leito").value.trim(),
        dataEntrada: entradaCampo.value,
        dataPrevistaAlta: previsaoCampo.value || null,
        status: situacaoCampo.value,
        observacoes: observacoesCampo.value.trim(),
    };
    if (registroEmEdicao) {
        dados.motivo = registroEmEdicao.registro.motivo;
    }

    salvarRegistro("/internacoes", dados, tabelaInternacao, preencherLinhaInternacao, atualizarAposInternacao);
}

function abrirAlta() {
    const dados = registroSelecionado.registro;
    document.getElementById("paciente-alta").textContent = dados.paciente.nome;
    saidaCampo.min = dados.dataEntrada;
    saidaCampo.max = dataHoje();
    saidaCampo.value = saidaCampo.max;
    erroAlta.hidden = true;
    modalAlta.showModal();
}

async function registrarAlta(evento) {
    evento.preventDefault();
    const linha = registroSelecionado;
    confirmarAlta.disabled = true;
    cancelarAlta.disabled = true;
    erroAlta.hidden = true;
    try {
        const dados = await requisitarCadastro("/internacoes/" + linha.registro.id + "/alta", {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ dataSaida: saidaCampo.value }),
        });
        preencherLinhaInternacao(linha, dados);
        modalAlta.close();
        atualizarAposInternacao();
        mostrarSucesso("Alta registrada.");
    } catch (erro) {
        erroAlta.textContent = erro.message;
        erroAlta.hidden = false;
    } finally {
        confirmarAlta.disabled = false;
        cancelarAlta.disabled = false;
    }
}

function renderizarQuartos() {
    tabelaQuartos.replaceChildren();
    for (const quarto of quartos) {
        const linha = tabelaQuartos.insertRow();
        adicionarCelula(linha, quarto.numero);
        adicionarCelula(linha, quarto.andar ?? "—");
        adicionarCelula(linha, tiposQuarto[quarto.tipo]);
        adicionarCelula(linha, quarto.capacidade);
        adicionarCelula(linha, quarto.ocupados);
        adicionarCelula(linha, quarto.vagas);
        adicionarBotao(linha.insertCell(), "Editar quarto", "action-button").dataset.quartoId = quarto.id;
    }
    document.getElementById("sem-quartos").hidden = quartos.length > 0;
}

function selecionarQuarto(evento) {
    const botao = evento.target.closest("button[data-quarto-id]");
    if (!botao || salvarQuarto.disabled) return;

    quartoEmEdicao = quartos.find(quarto => String(quarto.id) === botao.dataset.quartoId);
    formQuarto.elements.numero.value = quartoEmEdicao.numero;
    formQuarto.elements.andar.value = quartoEmEdicao.andar ?? "";
    formQuarto.elements.tipo.value = quartoEmEdicao.tipo;
    formQuarto.elements.capacidade.value = quartoEmEdicao.capacidade;
    document.getElementById("titulo-quarto").textContent = "Editar quarto";
    erroQuarto.hidden = true;
    cancelarQuarto.hidden = false;
    cadastroQuarto.open = true;
    formQuarto.elements.numero.focus();
}

function limparFormularioQuarto() {
    quartoEmEdicao = null;
    formQuarto.reset();
    document.getElementById("titulo-quarto").textContent = "Cadastrar quarto";
    erroQuarto.hidden = true;
    cancelarQuarto.hidden = true;
}

async function gravarQuarto(evento) {
    evento.preventDefault();
    if (salvarQuarto.disabled) return;
    const editando = quartoEmEdicao !== null;
    const rota = editando ? "/quartos/" + quartoEmEdicao.id : "/quartos";
    const valores = new FormData(formQuarto);
    salvarQuarto.disabled = true;
    cancelarQuarto.disabled = true;
    erroQuarto.hidden = true;
    try {
        const quarto = await requisitarCadastro(rota, {
            method: editando ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                numero: valores.get("numero").trim(),
                andar: Number(valores.get("andar")),
                tipo: valores.get("tipo"),
                capacidade: Number(valores.get("capacidade")),
            }),
        });
        quartos = quartos.filter(atual => atual.id !== quarto.id);
        quartos.push(quarto);
        for (const linha of tabelaInternacao.rows) {
            const internacao = linha.registro;
            if (internacao.quarto.id === quarto.id) {
                preencherLinhaInternacao(linha, { ...internacao, quarto });
            }
        }
        quartos.sort((a, b) => a.numero.localeCompare(b.numero, "pt-BR", { numeric: true }));
        renderizarQuartos();
        limparFormularioQuarto();
        mostrarSucesso(editando ? "Quarto atualizado." : "Quarto cadastrado.");
    } catch (erro) {
        erroQuarto.textContent = erro.message;
        erroQuarto.hidden = false;
    } finally {
        salvarQuarto.disabled = false;
        cancelarQuarto.disabled = false;
    }
}

function atualizarContadores() {
    const internacoes = Array.from(tabelaInternacao.rows, linha => linha.registro);
    const hoje = dataHoje();
    document.getElementById("total-internados").textContent =
        internacoes.filter(internacao => internacao.status !== "ENCERRADA").length;
    document.getElementById("total-altas-previstas").textContent =
        internacoes.filter(internacao => internacao.status === "ALTA_PREVISTA").length;
    document.getElementById("total-entradas-hoje").textContent =
        internacoes.filter(internacao => internacao.dataEntrada === hoje).length;
    document.getElementById("sem-internacoes").hidden = internacoes.length > 0;
}

async function atualizarAposInternacao() {
    atualizarContadores();
    const aviso = document.getElementById("listagem-erro");
    try {
        quartos = await requisitarCadastro("/quartos");
        renderizarQuartos();
        aviso.hidden = true;
    } catch (erro) {
        aviso.textContent = "Não foi possível atualizar as vagas. Recarregue a página.";
        aviso.hidden = false;
    }
}
