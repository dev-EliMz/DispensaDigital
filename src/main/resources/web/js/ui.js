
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
                        <span class="category-icon">▦</span>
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


    atualizarDashboard(itens, categorias) {

        // Total de itens e categorias
        document.getElementById("total-itens").textContent =
            itens.length;

        document.getElementById("total-categorias").textContent =
            categorias.length;

        // Itens com estoque baixo
        const estoqueBaixo = itens.filter(item =>
            item.estoque.quantidadeAtual <= item.estoque.quantidadeMinima
        );

        document.getElementById("estoque-baixo").textContent =
            estoqueBaixo.length;

        // Itens próximos do vencimento (até 7 dias)
        const hoje = new Date();
        hoje.setHours(0, 0, 0, 0);

        const proximosVencer = itens.filter(item => {
            const validade = new Date(item.prazoValidade + "T00:00:00");

            const diferenca = validade - hoje;
            const diasRestantes = Math.ceil(
                diferenca / (1000 * 60 * 60 * 24)
            );

            return diasRestantes >= 0 && diasRestantes <= 7;
        });

        document.getElementById("proximos-vencer").textContent =
            proximosVencer.length;
    }


};
