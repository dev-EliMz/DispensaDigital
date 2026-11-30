
document.addEventListener("DOMContentLoaded", () => {

    const navItems = document.querySelectorAll("[data-page]");
    const pages = document.querySelectorAll(".page");

    const pageTitles = {
        dashboard: "Visão geral",
        itens: "Meus itens",
        categorias: "Categorias",
        validade: "Validade",
        consumo: "Consumo"
    };

    // ELEMENTOS DO CADASTRO DE ITEM
    const modalItem = document.getElementById("modal-cadastro-item");
    const formItem = document.getElementById("form-cadastro-item");
    const btnNovoItem = document.getElementById("btn-cadastrar-item");
    const btnCancelarItem = document.getElementById("btn-cancelar-item");
    const selectCategoria = document.getElementById("item-categoria");

    // ELEMENTOS DO CONSUMO
    const formConsumo = document.getElementById("form-consumo");
    const selectConsumoItem = document.getElementById("consumo-item");
    const inputConsumoQuantidade = document.getElementById("consumo-quantidade");
    const estoqueConsumoAtual = document.getElementById("consumo-estoque-atual");

    let categorias = [];
    let itensDisponiveis = [];
    let itemEmEdicao = null;

    // EXIBIR NOTIFICAÇÃO
    let temporizadorNotificacao;

    function mostrarNotificacao(titulo, mensagem, tipo = "error") {

        const notificacao = document.getElementById("notificacao");
        const tituloElemento = document.getElementById("notificacao-titulo");
        const mensagemElemento = document.getElementById("notificacao-mensagem");
        const iconeElemento = notificacao.querySelector(".notification-icon");

        clearTimeout(temporizadorNotificacao);

        tituloElemento.textContent = titulo;
        mensagemElemento.textContent = mensagem;

        notificacao.classList.remove("success", "error");
        notificacao.classList.add(tipo);

        iconeElemento.textContent = tipo === "success" ? "✓" : "⚠";

        notificacao.classList.add("active");

        temporizadorNotificacao = setTimeout(() => {
            notificacao.classList.remove("active");
        }, 5000);
    }

    function navegarPara(nomePagina) {

        const paginaSelecionada = document.getElementById(
            `${nomePagina}-page`
        );

        if (!paginaSelecionada) {
            return;
        }

        pages.forEach(page => {
            page.classList.remove("active");
        });

        paginaSelecionada.classList.add("active");

        document.querySelectorAll(".nav-item").forEach(item => {
            item.classList.toggle(
                "active",
                item.dataset.page === nomePagina
            );
        });

        const titulo = pageTitles[nomePagina];

        document.getElementById("page-title").textContent = titulo;
        document.getElementById("page-name").textContent = titulo;
    }

    // NAVEGAÇÃO
    navItems.forEach(item => {
        item.addEventListener("click", () => {
            navegarPara(item.dataset.page);
        });
    });

    // BUSCA AS CATEGORIAS DISPONÍVEIS
    function carregarCategorias() {

        const resposta = api.listarCategorias();

        if (!resposta.success) {
            mostrarNotificacao(
                "Erro ao carregar categorias",
                resposta.error || "Não foi possível carregar as categorias."
            );
            return false;
        }

        categorias = resposta.data || [];

        selectCategoria.innerHTML =
            '<option value="">Selecione uma categoria</option>';

        categorias.forEach(categoria => {
            const option = document.createElement("option");

            option.value = categoria.id;
            option.textContent = categoria.nome;

            selectCategoria.appendChild(option);
        });

        return true;
    }

    // ATUALIZA O ESTOQUE EXIBIDO NA TELA DE CONSUMO
    function atualizarEstoqueConsumo() {

        const idSelecionado = selectConsumoItem.value;

        const itemSelecionado = itensDisponiveis.find(
            item => String(item.id) === idSelecionado
        );

        if (!itemSelecionado) {
            estoqueConsumoAtual.textContent = "Selecione um produto";
            return;
        }

        const quantidade = itemSelecionado.estoque.quantidadeAtual;
        const unidade = itemSelecionado.unidadeMedida;

        estoqueConsumoAtual.textContent =
            `${quantidade} ${unidade}`;
    }

    // CARREGA OS PRODUTOS NO SELETOR DE CONSUMO
    function carregarItensConsumo(itens) {

        itensDisponiveis = itens;

        selectConsumoItem.innerHTML =
            '<option value="">Selecione um produto</option>';

        if (itens.length === 0) {
            const option = document.createElement("option");

            option.value = "";
            option.textContent = "Nenhum produto cadastrado";
            option.disabled = true;

            selectConsumoItem.appendChild(option);

            atualizarEstoqueConsumo();
            return;
        }

        itens.forEach(item => {

            const option = document.createElement("option");

            option.value = item.id;

            option.textContent =
                `${item.name} — ${item.estoque.quantidadeAtual} ${item.unidadeMedida}`;

            selectConsumoItem.appendChild(option);
        });

        atualizarEstoqueConsumo();
    }

    // ATUALIZA O ESTOQUE AO SELECIONAR UM PRODUTO
    selectConsumoItem.addEventListener("change", () => {
        atualizarEstoqueConsumo();
    });

    // REGISTRA O CONSUMO
    formConsumo.addEventListener("submit", event => {

        event.preventDefault();

        const id = selectConsumoItem.value;
        const quantidade = Number(inputConsumoQuantidade.value);

        if (!id) {
            mostrarNotificacao(
                "Produto não selecionado",
                "Selecione um produto para registrar o consumo."
            );
            return;
        }

        if (!Number.isInteger(quantidade) || quantidade <= 0) {
            mostrarNotificacao(
                "Quantidade inválida",
                "Informe uma quantidade inteira maior que zero."
            );
            return;
        }

        const resposta = api.registrarSaida(id, quantidade);

        if (!resposta.success) {
            mostrarNotificacao(
                "Não foi possível registrar o consumo",
                resposta.error || "Ocorreu um erro ao atualizar o estoque."
            );
            return;
        }

        mostrarNotificacao(
            "Consumo registrado",
            "O estoque do produto foi atualizado com sucesso.",
            "success"
        );

        formConsumo.reset();

        carregarDados();

    });

    // CARREGA OS DADOS DA APLICAÇÃO
    function carregarDados() {

        const respostaCategorias = api.listarCategorias();

        if (!respostaCategorias.success) {
            mostrarNotificacao(
                "Erro ao carregar categorias",
                respostaCategorias.error || "Não foi possível carregar as categorias."
            );
            return;
        }

        categorias = respostaCategorias.data || [];

        ui.renderizarCategorias(categorias);
        carregarCategorias();

        const respostaItens = api.listarItens();

        if (!respostaItens.success) {
            mostrarNotificacao(
                "Erro ao carregar itens",
                respostaItens.error || "Não foi possível carregar os itens."
            );
            return;
        }

        const itens = respostaItens.data || [];

        // ATUALIZA A LISTA DE ITENS
        ui.renderizarItens(itens);

        // ATUALIZA OS CINCO ITENS MAIS RECENTES DO DASHBOARD
        ui.renderizarItensRecentes(itens);

        // ATUALIZA OS PRODUTOS DISPONÍVEIS PARA CONSUMO
        carregarItensConsumo(itens);

        // BUSCA OS ITENS VENCIDOS
        const respostaExpirados = api.listarExpirados();

        if (!respostaExpirados.success) {
            mostrarNotificacao(
                "Erro ao carregar itens vencidos",
                respostaExpirados.error || "Não foi possível carregar os itens vencidos."
            );
            return;
        }

        const itensExpirados = respostaExpirados.data || [];

        // BUSCA OS ITENS PRÓXIMOS DO VENCIMENTO
        const respostaProximos = api.listarProximosAExpirar(7);

        if (!respostaProximos.success) {
            mostrarNotificacao(
                "Erro ao carregar validades",
                respostaProximos.error || "Não foi possível carregar as próximas validades."
            );
            return;
        }

        const itensProximos = respostaProximos.data || [];

        // ATUALIZA A TELA DE VALIDADE
        ui.renderizarValidade(itensExpirados, itensProximos);

        // ATUALIZA O DASHBOARD
        ui.atualizarDashboard(itens, categorias, itensProximos);
    }

    // FECHA E REINICIA O MODAL DE ITEM
    function fecharModal() {

        modalItem.classList.remove("active");
        formItem.reset();

        itemEmEdicao = null;

        document.getElementById("modal-item-titulo").textContent =
            "Novo item";

        document.getElementById("btn-salvar-item").textContent =
            "Cadastrar";
    }

    // ABRE O MODAL DE ITEM
    btnNovoItem.addEventListener("click", () => {

        if (!carregarCategorias()) {
            return;
        }

        fecharModal();
        modalItem.classList.add("active");
    });

    // FECHA O MODAL DE ITEM
    btnCancelarItem.addEventListener("click", fecharModal);

    // CADASTRA OU ATUALIZA ITEM
    formItem.addEventListener("submit", event => {

        event.preventDefault();

        const categoriaId = Number(selectCategoria.value);

        const categoriaSelecionada = categorias.find(
            categoria => categoria.id === categoriaId
        );

        if (!categoriaSelecionada) {
            mostrarNotificacao(
                "Categoria inválida",
                "Selecione uma categoria válida."
            );
            return;
        }

        const item = {
            name: document.getElementById("item-name").value.trim(),

            prazoValidade: document.getElementById("item-validade").value,

            unidadeMedida: document.getElementById("item-unidade").value.trim(),

            estoque: {
                quantidadeAtual: Number(
                    document.getElementById("item-quantidade").value
                ),

                quantidadeMinima: Number(
                    document.getElementById("item-quantidade-minima").value
                )
            },

            categoria: categoriaSelecionada
        };

        // PRESERVA O ID DURANTE A EDIÇÃO
        if (itemEmEdicao !== null) {
            item.id = itemEmEdicao;
        }

        const editando = itemEmEdicao !== null;

        const resposta = editando
            ? api.atualizarItem(item)
            : api.cadastrarItem(item);

        if (!resposta.success) {
            mostrarNotificacao(
                editando ? "Erro ao atualizar item" : "Erro ao cadastrar item",
                resposta.error || "Não foi possível salvar o item."
            );
            return;
        }

        mostrarNotificacao(
            editando ? "Item atualizado" : "Item cadastrado",
            editando
                ? "O item foi atualizado com sucesso."
                : "O item foi cadastrado com sucesso.",
            "success"
        );

        fecharModal();
        carregarDados();

    });

    // LISTA DE ITENS
    const listaItens = document.getElementById("lista-itens");

    // EXCLUIR ITEM
    listaItens.addEventListener("click", event => {

        const botao = event.target.closest(
            'button[data-action="excluir"]'
        );

        if (!botao) {
            return;
        }

        const id = botao.dataset.itemId;

        const resposta = api.removerItem(id);

        if (!resposta.success) {
            mostrarNotificacao(
                "Erro ao excluir item",
                resposta.error || "Não foi possível excluir o item."
            );
            return;
        }

        mostrarNotificacao(
            "Item excluído",
            "O item foi excluído com sucesso.",
            "success"
        );

        carregarDados();

    });

    // EDITAR ITEM
    listaItens.addEventListener("click", event => {

        const botao = event.target.closest(
            'button[data-action="editar"]'
        );

        if (!botao) {
            return;
        }

        const id = botao.dataset.itemId;

        if (!carregarCategorias()) {
            return;
        }

        const resposta = api.buscarItem(id);

        if (!resposta.success) {
            mostrarNotificacao(
                "Erro ao buscar item",
                resposta.error || "Não foi possível buscar o item."
            );
            return;
        }

        const item = resposta.data;

        // GUARDA O ID ORIGINAL
        itemEmEdicao = item.id;

        // PREENCHE OS CAMPOS DO FORMULÁRIO
        document.getElementById("item-name").value = item.name;

        document.getElementById("item-validade").value =
            item.prazoValidade;

        document.getElementById("item-unidade").value =
            item.unidadeMedida;

        document.getElementById("item-categoria").value =
            item.categoria.id;

        document.getElementById("item-quantidade").value =
            item.estoque.quantidadeAtual;

        document.getElementById("item-quantidade-minima").value =
            item.estoque.quantidadeMinima;

        // ALTERA O TÍTULO E O BOTÃO
        document.getElementById("modal-item-titulo").textContent =
            "Editar item";

        document.getElementById("btn-salvar-item").textContent =
            "Salvar alterações";

        modalItem.classList.add("active");

    });

    // ELEMENTOS DO CADASTRO DE CATEGORIA
    const modalCategoria = document.getElementById("modal-cadastro-categoria");
    const formCategoria = document.getElementById("form-cadastro-categoria");
    const btnNovaCategoria = document.getElementById("btn-cadastrar-categoria");
    const btnCancelarCategoria = document.getElementById("btn-cancelar-categoria");

    // ABRE O MODAL DE CATEGORIA
    btnNovaCategoria.addEventListener("click", () => {
        modalCategoria.classList.add("active");
    });

    // FECHA O MODAL DE CATEGORIA
    function fecharModalCategoria() {
        modalCategoria.classList.remove("active");
        formCategoria.reset();
    }

    btnCancelarCategoria.addEventListener("click", fecharModalCategoria);

    // CADASTRA A CATEGORIA
    formCategoria.addEventListener("submit", event => {

        event.preventDefault();

        const categoria = {
            nome: document.getElementById("categoria-nome").value.trim()
        };

        if (!categoria.nome) {
            mostrarNotificacao(
                "Nome obrigatório",
                "Informe o nome da categoria."
            );
            return;
        }

        const resposta = api.cadastrarCategoria(categoria);

        if (!resposta.success) {
            mostrarNotificacao(
                "Erro ao cadastrar categoria",
                resposta.error || "Não foi possível cadastrar a categoria."
            );
            return;
        }

        mostrarNotificacao(
            "Categoria cadastrada",
            "A categoria foi cadastrada com sucesso.",
            "success"
        );

        fecharModalCategoria();
        carregarDados();

    });

    // LISTA DE CATEGORIAS
    const listaCategorias = document.getElementById("lista-categorias");

    // EXCLUIR CATEGORIA
    listaCategorias.addEventListener("click", event => {

        const botao = event.target.closest(
            'button[data-action="excluir-categoria"]'
        );

        if (!botao) {
            return;
        }

        const id = botao.dataset.categoriaId;

        const resposta = api.removerCategoria(id);

        if (!resposta.success) {

            const erro = resposta.error || "";

            if (erro.toLowerCase().includes("associad")) {
                mostrarNotificacao(
                    "Não foi possível excluir a categoria",
                    "Esta categoria possui itens associados. Remova ou altere esses itens antes de excluí-la."
                );
            } else {
                mostrarNotificacao(
                    "Erro ao excluir categoria",
                    erro || "Ocorreu um erro inesperado."
                );
            }

            return;
        }

        mostrarNotificacao(
            "Categoria excluída",
            "A categoria foi excluída com sucesso.",
            "success"
        );

        carregarDados();

    });

    // DISPONIBILIZA O CARREGAMENTO PARA O JAVA
    window.carregarDados = carregarDados;

});
