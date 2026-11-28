// підтвердження перед видаленням запису (форми з атрибутом data-confirm)
document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll("form[data-confirm]").forEach(form => {
        form.addEventListener("submit", event => {
            if (!confirm(form.dataset.confirm)) {
                event.preventDefault();
            }
        });
    });
});
