
document.addEventListener("DOMContentLoaded", () => {

    const navItems = document.querySelectorAll("[data-page]");
    const pages = document.querySelectorAll(".page");

    const pageTitles = {
        dashboard: "Visão geral",
        itens: "Meus itens",
        categorias: "Categorias",
        validade: "Validade"
    };

    function navegarPara(nomePagina) {

        const paginaSelecionada = document.getElementById(
            `${nomePagina}-page`
        );

        if (!paginaSelecionada) {
            return;
        }

        // Esconde todas as páginas
        pages.forEach(page => {
            page.classList.remove("active");
        });

        // Exibe a página selecionada
        paginaSelecionada.classList.add("active");

        // Atualiza o menu lateral
        document.querySelectorAll(".nav-item").forEach(item => {
            item.classList.toggle(
                "active",
                item.dataset.page === nomePagina
            );
        });

        // Atualiza o cabeçalho
        const titulo = pageTitles[nomePagina];

        document.getElementById("page-title").textContent = titulo;
        document.getElementById("page-name").textContent = titulo;
    }

    // Configura os cliques de navegação
    navItems.forEach(item => {
        item.addEventListener("click", () => {
            navegarPara(item.dataset.page);
        });
    });

});
