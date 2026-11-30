
const ui = {

    renderizarItens(itens) {
        const lista = document.getElementById("lista-itens");

        if (!itens || itens.length === 0) {
            lista.className = "empty-state";
            lista.innerHTML = `
                <h3>Nenhum item cadastrado</h3>
                <p>Cadastre seus primeiros produtos.</p>
            `;
            return;
        }

        lista.className = "items-list";
        lista.innerHTML = "";

        itens.forEach(item => {
            const elemento = document.createElement("article");
            elemento.className = "item-card";

            const validade = item.prazoValidade
                ? item.prazoValidade.split("-").reverse().join("/")
                : "Não informada";

            elemento.innerHTML = `
                <div class="item-info">
                    <div class="item-header">
                        <div>
                            <h3>${item.name}</h3>
                            <p class="item-category">
                                ${item.categoria?.nome ?? "Sem categoria"}
                            </p>
                        </div>

                        <div class="item-actions">
                            <button
                                class="edit-button"
                                data-action="editar"
                                data-item-id="${item.id}"
                                title="Editar item"
                                aria-label="Editar ${item.name}">
                                ✏️
                            </button>

                            <button
                                class="delete-button"
                                data-action="excluir"
                                data-item-id="${item.id}"
                                title="Excluir item"
                                aria-label="Excluir ${item.name}">
                                🗑️
                            </button>
                        </div>
                    </div>

                    <div class="item-details">
                        <div class="item-detail">
                            <span>Quantidade atual</span>
                            <strong>
                                ${item.estoque.quantidadeAtual}
                                ${item.unidadeMedida}
                            </strong>
                        </div>

                        <div class="item-detail">
                            <span>Estoque mínimo</span>
                            <strong>
                                ${item.estoque.quantidadeMinima}
                                ${item.unidadeMedida}
                            </strong>
                        </div>

                        <div class="item-detail">
                            <span>Validade</span>
                            <strong>${validade}</strong>
                        </div>
                    </div>
                </div>
            `;

            lista.appendChild(elemento);
        });
    },

    renderizarItensRecentes(itens) {
        const lista = document.getElementById("dashboard-items");

        if (!itens || itens.length === 0) {
            lista.className = "empty-state";
            lista.innerHTML = `
                <span class="empty-icon">▤</span>
                <h3>Sua despensa está esperando por você</h3>
                <p>Cadastre seus primeiros produtos para começar.</p>
            `;
            return;
        }

        // Seleciona os cinco itens mais recentes pelo ID.
        const itensRecentes = [...itens]
            .sort((a, b) => Number(b.id) - Number(a.id))
            .slice(0, 5);

        lista.className = "dashboard-items-list";
        lista.innerHTML = "";

        itensRecentes.forEach(item => {
            const quantidade = item.estoque?.quantidadeAtual ?? 0;
            const quantidadeMinima = item.estoque?.quantidadeMinima ?? 0;

            const estoqueBaixo = quantidade <= quantidadeMinima;

            const elemento = document.createElement("article");
            elemento.className = "dashboard-item";

            elemento.innerHTML = `
                <div class="dashboard-item-info">
                    <div>
                        <h3>${item.name}</h3>
                        <p>${item.categoria?.nome ?? "Sem categoria"}</p>
                    </div>
                </div>

                <div class="dashboard-item-stock">
                    <strong>
                        ${quantidade} ${item.unidadeMedida ?? ""}
                    </strong>

                    <span class="dashboard-stock-status ${estoqueBaixo ? "low" : "normal"}">
                        ${estoqueBaixo ? "Estoque baixo" : "Normal"}
                    </span>
                </div>
            `;

            lista.appendChild(elemento);
        });
    },

    renderizarCategorias(categorias) {
        const lista = document.getElementById("lista-categorias");

        if (!categorias || categorias.length === 0) {
            lista.className = "empty-state";
            lista.innerHTML = `
                <h3>Nenhuma categoria cadastrada</h3>
                <p>Cadastre categorias para organizar seus produtos.</p>
            `;
            return;
        }

        lista.className = "categories-list";
        lista.innerHTML = "";

        categorias.forEach(categoria => {
            const elemento = document.createElement("article");
            elemento.className = "category-card";

            elemento.innerHTML = `
                <div class="item-info">
                    <div class="item-header">
                        <div class="category-info">
                            <span class="category-icon">⚫</span>
                            <h3>${categoria.nome}</h3>
                        </div>

                        <div class="item-actions">
                            <button
                                class="edit-button"
                                data-action="editar-categoria"
                                data-categoria-id="${categoria.id}"
                                title="Editar categoria"
                                aria-label="Editar ${categoria.nome}">
                                ✏️
                            </button>

                            <button
                                class="delete-button"
                                data-action="excluir-categoria"
                                data-categoria-id="${categoria.id}"
                                title="Excluir categoria"
                                aria-label="Excluir ${categoria.nome}">
                                🗑️
                            </button>
                        </div>
                    </div>
                </div>
            `;

            lista.appendChild(elemento);
        });
    },

    renderizarValidade(itensExpirados, itensProximos) {
        const lista = document.getElementById("lista-validade");

        const expirados = itensExpirados || [];
        const proximos = itensProximos || [];

        const idsExpirados = new Set(
            expirados.map(item => String(item.id))
        );

        const todosItens = [
            ...expirados.map(item => ({
                ...item,
                status: "Vencido",
                classeStatus: "expired"
            })),

            ...proximos
                .filter(item => !idsExpirados.has(String(item.id)))
                .map(item => ({
                    ...item,
                    status: "Próximo do vencimento",
                    classeStatus: "warning"
                }))
        ];

        if (todosItens.length === 0) {
            lista.className = "empty-state";
            lista.innerHTML = `
                <h3>Nenhum produto com alerta de validade</h3>
                <p>Não existem produtos vencidos ou próximos do vencimento.</p>
            `;
            return;
        }

        todosItens.sort((a, b) =>
            a.prazoValidade.localeCompare(b.prazoValidade)
        );

        lista.className = "validity-container";

        lista.innerHTML = `
            <div class="validity-summary">
                <div class="validity-summary-card expired">
                    <span>Vencidos</span>
                    <strong>${expirados.length}</strong>
                </div>

                <div class="validity-summary-card warning">
                    <span>Próximos do vencimento</span>
                    <strong>${proximos.length}</strong>
                </div>
            </div>

            <div class="validity-list">
                ${todosItens.map(item => {
            const validade = item.prazoValidade
                ? item.prazoValidade.split("-").reverse().join("/")
                : "Não informada";

            return `
                        <article class="validity-item">
                            <div class="validity-info">
                                <div>
                                    <h3>${item.name}</h3>
                                    <p class="item-category">
                                        ${item.categoria?.nome ?? "Sem categoria"}
                                    </p>
                                </div>

                                <span class="validity-status ${item.classeStatus}">
                                    ${item.status}
                                </span>
                            </div>

                            <div class="validity-details">
                                <div class="item-detail">
                                    <span>Quantidade</span>
                                    <strong>
                                        ${item.estoque?.quantidadeAtual ?? 0}
                                        ${item.unidadeMedida ?? ""}
                                    </strong>
                                </div>

                                <div class="item-detail">
                                    <span>Data de validade</span>
                                    <strong>${validade}</strong>
                                </div>
                            </div>
                        </article>
                    `;
        }).join("")}
            </div>
        `;
    },

    atualizarDashboard(itens, categorias, proximosVencer) {

        document.getElementById("total-itens").textContent =
            itens.length;

        document.getElementById("total-categorias").textContent =
            categorias.length;

        const estoqueBaixo = itens.filter(item =>
            item.estoque.quantidadeAtual <= item.estoque.quantidadeMinima
        );

        document.getElementById("estoque-baixo").textContent =
            estoqueBaixo.length;

        document.getElementById("proximos-vencer").textContent =
            proximosVencer.length;
    }

};
