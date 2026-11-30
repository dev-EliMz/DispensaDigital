



function executarChamada(nomeMetodo, ...argumentos) {
    try {
        if (!window.javaBridge) {
            return {
                success: false,
                error: "Comunicação com Java não disponível."
            };
        }

        if (typeof window.javaBridge[nomeMetodo] !== "function") {
            return {
                success: false,
                error: `Método ${nomeMetodo} não encontrado na JavaBridge.`
            };
        }

        const json = window.javaBridge[nomeMetodo](...argumentos);

        return JSON.parse(json);

    } catch (erro) {
        console.error(`Erro ao executar ${nomeMetodo}:`, erro);

        return {
            success: false,
            error: "Não foi possível comunicar com o sistema."
        };
    }
}

// Converte objetos JavaScript em JSON para enviar ao Java
function serializar(objeto) {
    return JSON.stringify(objeto);
}

const api = {

    // =========================
    // OPERAÇÕES COM ITENS
    // =========================

    cadastrarItem(item) {
        return executarChamada(
            "cadastrarItem",
            serializar(item)
        );
    },

    listarItens() {
        return executarChamada("listarItens");
    },

    buscarItem(id) {
        return executarChamada("buscarItem", String(id));
    },

    atualizarItem(item) {
        return executarChamada(
            "atualizarItem",
            serializar(item)
        );
    },

    removerItem(id) {
        return executarChamada("removerItem", String(id));
    },

    listarExpirados() {
        return executarChamada("listarExpirados");
    },

    listarProximosAExpirar(prazo) {
        return executarChamada(
            "listarProximosAExpirar",
            Number(prazo)
        );
    },

    listarPorCategoria(categoria) {
        return executarChamada(
            "listarPorCategoria",
            serializar(categoria)
        );
    },

    registrarEntrada(id, quantidade) {
        return executarChamada(
            "registrarEntrada",
            String(id),
            Number(quantidade)
        );
    },

    registrarSaida(id, quantidade) {
        return executarChamada(
            "registrarSaida",
            String(id),
            Number(quantidade)
        );
    },

    // =========================
    // OPERAÇÕES COM CATEGORIAS
    // =========================

    cadastrarCategoria(categoria) {
        return executarChamada(
            "cadastrarCategoria",
            serializar(categoria)
        );
    },

    removerCategoria(categoriaId) {
        return executarChamada(
            "removerCategoria",
            String(categoriaId)
        );
    },

    listarCategorias() {
        return executarChamada("listarCategorias");
    }

};
