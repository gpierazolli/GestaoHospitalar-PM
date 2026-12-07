carregarSidebar();

const tabelaPaciente = document.querySelector("#tabelaPacientes tbody");
let registroSelecionado = null;

document.getElementById("nascimento").max = dataHoje();
document.getElementById("cpf").addEventListener("input", aplicarMascaraCPF);
document.getElementById("telefone").addEventListener("input", aplicarMascaraTelefone);
formulario.addEventListener("submit", cadastrarPaciente);
document.getElementById("pesquisaPaciente").addEventListener("input", pesquisarPaciente);
tabelaPaciente.addEventListener("click", selecionarPaciente);
document.getElementById("editar-detalhes").addEventListener("click", editarPaciente);

iniciarListagem(async function () {
    const pacientes = await requisitarCadastro("/pacientes");
    tabelaPaciente.replaceChildren();
    for (const paciente of pacientes) {
        preencherLinhaPaciente(tabelaPaciente.insertRow(), paciente);
    }
});

function preencherLinhaPaciente(linha, dados) {
    linha.registro = dados;
    linha.replaceChildren();
    adicionarCelula(linha, dados.nome);
    adicionarCelula(linha, dados.cpf);
    adicionarCelula(linha, dados.nascimento ? formatarData(dados.nascimento) : "");
    adicionarCelula(linha, dados.telefone);

    const acoes = linha.insertCell();
    adicionarBotao(acoes, "Visualizar", "action-button");
    adicionarBotao(acoes, "Editar", "action-button");
}

function selecionarPaciente(evento) {
    const botao = evento.target.closest("button");
    if (!botao) return;

    registroSelecionado = botao.closest("tr");
    if (botao.textContent.trim() === "Editar") {
        editarPaciente();
    } else {
        visualizarPaciente();
    }
}

function visualizarPaciente() {
    const dados = registroSelecionado.registro;
    abrirDetalhes("Detalhes do paciente");
    adicionarDetalhe("Nome completo", dados.nome);
    adicionarDetalhe("CPF", dados.cpf);
    adicionarDetalhe("Data de nascimento", dados.nascimento ? formatarData(dados.nascimento) : "");
    adicionarDetalhe("Telefone", dados.telefone);
    adicionarDetalhe("E-mail", dados.email);
    adicionarDetalhe("Endereço", dados.endereco);
}

function editarPaciente() {
    const dados = registroSelecionado.registro;
    document.getElementById("nome").value = dados.nome;
    document.getElementById("cpf").value = dados.cpf;
    document.getElementById("nascimento").value = dados.nascimento || "";
    document.getElementById("telefone").value = dados.telefone;
    document.getElementById("email").value = dados.email ?? "";
    document.getElementById("endereco").value = dados.endereco ?? "";
    prepararEdicao(registroSelecionado, "Editar paciente");
}

function cadastrarPaciente(evento) {
    evento.preventDefault();
    if (!validarFormulario()) return;

    const dados = {
        nome: document.getElementById("nome").value.trim(),
        cpf: document.getElementById("cpf").value.trim(),
        nascimento: document.getElementById("nascimento").value.trim(),
        telefone: document.getElementById("telefone").value.trim(),
        email: document.getElementById("email").value.trim(),
        endereco: document.getElementById("endereco").value.trim(),
    };

    if (!dados.nascimento) dados.nascimento = null;
    salvarRegistro("/pacientes", dados, tabelaPaciente, preencherLinhaPaciente, pesquisarPaciente);
}

function pesquisarPaciente() {
    const pesquisa = document.getElementById("pesquisaPaciente").value.toLowerCase();
    const linhas = document.querySelectorAll("#tabelaPacientes tbody tr");

    for (const linha of linhas) {
        const nome = linha.cells[0].textContent.toLowerCase();
        if (nome.includes(pesquisa)) {
            linha.style.display = "";
        } else {
            linha.style.display = "none";
        }
    }
}
