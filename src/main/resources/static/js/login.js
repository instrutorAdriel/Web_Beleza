
/**
 * Script de comportamento da tela de Login.
 * Bloqueia espaços no e-mail e na senha.
 * Também mantém a função de mostrar/esconder senha.
 */

document.addEventListener("DOMContentLoaded", function () {

    const btnToggle = document.getElementById("btnToggleLogin");
    const passwordInput = document.getElementById("password");
    const emailInput = document.getElementById("email");

    const loginForm = document.querySelector('form[action$="/login"]') ||
        (passwordInput ? passwordInput.closest("form") : null);

    function bloquearEspacos(campo) {
        if (!campo) return;

        // Bloqueia a tecla de espaço.
        campo.addEventListener("keydown", function (event) {
            if (event.key === " " ||
                (event.key && event.key.length === 1 && /\s/.test(event.key))) {
                event.preventDefault();
            }
        });

        // Bloqueia inserções de espaços.
        campo.addEventListener("beforeinput", function (event) {
            if (typeof event.data === "string" && /\s/.test(event.data)) {
                event.preventDefault();
            }
        });

        // Impede espaços ao colar textos.
        campo.addEventListener("paste", function (event) {
            const textoColado = event.clipboardData
                ? event.clipboardData.getData("text")
                : "";

            if (!/\s/.test(textoColado)) return;

            event.preventDefault();

            const textoSemEspacos = textoColado.replace(/\s/g, "");

            if (!textoSemEspacos) return;

            let inicio = campo.value.length;
            let fim = campo.value.length;

            try {
                if (typeof campo.selectionStart === "number") {
                    inicio = campo.selectionStart;
                    fim = campo.selectionEnd;
                }
            } catch (erro) {
                // Compatibilidade com input type=email.
            }

            try {
                campo.setRangeText(textoSemEspacos, inicio, fim, "end");
            } catch (erro) {
                campo.value = campo.value.substring(0, inicio) +
                    textoSemEspacos + campo.value.substring(fim);
            }

            campo.dispatchEvent(new Event("input", { bubbles: true }));
        });

        // Remove qualquer espaço que ainda consiga entrar no campo.
        campo.addEventListener("input", function () {
            const valorOriginal = campo.value;
            const valorSemEspacos = valorOriginal.replace(/\s/g, "");

            if (valorOriginal !== valorSemEspacos) {
                let cursorNovo = valorSemEspacos.length;

                try {
                    if (typeof campo.selectionStart === "number") {
                        cursorNovo = valorOriginal.substring(0, campo.selectionStart)
                            .replace(/\s/g, "").length;
                    }
                } catch (erro) {
                    // Compatibilidade com navegadores.
                }

                campo.value = valorSemEspacos;

                try {
                    campo.setSelectionRange(cursorNovo, cursorNovo);
                } catch (erro) {
                    // Alguns tipos de input não permitem controlar o cursor.
                }
            }
        });
    }

    // Aplica o bloqueio aos dois campos.
    bloquearEspacos(emailInput);
    bloquearEspacos(passwordInput);

    // Verificação adicional antes de enviar o formulário.
    if (loginForm) {
        loginForm.addEventListener("submit", function (event) {

            const campoComEspaco = [emailInput, passwordInput]
                .find(campo => campo && /\s/.test(campo.value));

            if (campoComEspaco) {
                event.preventDefault();

                campoComEspaco.setCustomValidity(
                    "Não são permitidos espaços em branco neste campo."
                );

                campoComEspaco.reportValidity();
                campoComEspaco.focus();
            }
        });
    }

    // Mostrar ou esconder senha.
    if (btnToggle && passwordInput) {

        btnToggle.addEventListener("click", function () {
            const icon = document.getElementById("eyeIcon1");

            if (passwordInput.type === "password") {
                passwordInput.type = "text";

                if (icon) {
                    icon.classList.replace("fa-eye", "fa-eye-slash");
                }
            } else {
                passwordInput.type = "password";

                if (icon) {
                    icon.classList.replace("fa-eye-slash", "fa-eye");
                }
            }
        });
    }

});
