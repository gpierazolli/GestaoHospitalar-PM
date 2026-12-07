const formLogin = document.getElementById("form-login");
const formUsuario = document.getElementById("form-usuario");
const alternarLogin = document.getElementById("alternar-login");
const mensagemLogin = document.getElementById("login-mensagem");
const entrar = formLogin.querySelector("button[type=submit]");
const cadastrar = formUsuario.querySelector("button[type=submit]");

if (new URLSearchParams(window.location.search).has("erro")) {
    mostrarMensagem("Usuário ou senha inválidos.", true);
}

alternarLogin.addEventListener("click", () => mostrarFormulario(formUsuario.hidden));

formLogin.addEventListener("submit", async evento => {
    evento.preventDefault();
    if (entrar.disabled) return;

    mensagemLogin.hidden = true;
    entrar.disabled = true;
    alternarLogin.disabled = true;
    try {
        await enviarFormularioSeguro(formLogin);
    } catch (erro) {
        mostrarMensagem(erro.message, true);
        entrar.disabled = false;
        alternarLogin.disabled = false;
    }
});

formUsuario.addEventListener("submit", async evento => {
    evento.preventDefault();
    if (cadastrar.disabled) return;

    const dados = new FormData(formUsuario);
    if (dados.get("senha") !== dados.get("confirmacao")) {
        mostrarMensagem("As senhas precisam ser iguais.", true);
        formUsuario.elements.confirmacao.focus();
        return;
    }

    mensagemLogin.hidden = true;
    cadastrar.disabled = true;
    alternarLogin.disabled = true;
    try {
        const conta = await requisitarCadastro("/cadastro", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ usuario: dados.get("usuario"), senha: dados.get("senha") }),
        });
        formUsuario.reset();
        formLogin.elements.username.value = conta.usuario;
        mostrarFormulario(false);
        formLogin.elements.password.focus();
        mostrarMensagem("Conta criada. Entre com sua senha.");
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    } finally {
        cadastrar.disabled = false;
        alternarLogin.disabled = false;
    }
});

function mostrarFormulario(cadastrando) {
    formLogin.hidden = cadastrando;
    formUsuario.hidden = !cadastrando;
    mensagemLogin.hidden = true;
    document.getElementById("login-instrucao").textContent = cadastrando
        ? "Crie sua conta de acesso."
        : "Entre para acessar o sistema.";
    alternarLogin.textContent = cadastrando ? "Voltar para o login" : "Criar conta";
    (cadastrando ? formUsuario.elements.usuario : formLogin.elements.username).focus();
}

function mostrarMensagem(texto, erro = false) {
    mensagemLogin.textContent = texto;
    mensagemLogin.dataset.erro = String(erro);
    mensagemLogin.hidden = false;
}
