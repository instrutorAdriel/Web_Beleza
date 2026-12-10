document.addEventListener("DOMContentLoaded", function () {
    const formulariosExclusao = document.querySelectorAll(".form-confirmar-exclusao");

    formulariosExclusao.forEach(function (form) {
        form.addEventListener("submit", function (event) {
            const confirmado = confirm("Deseja realmente excluir este depoimento?");
            if (!confirmado) {
                event.preventDefault();
            }
        });
    });
});