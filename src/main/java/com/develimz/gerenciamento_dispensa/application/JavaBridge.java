
package com.develimz.gerenciamento_dispensa.application;

import com.develimz.gerenciamento_dispensa.bridge.DispensaApiBridge;

public class JavaBridge {

    private final DispensaApiBridge apiBridge;

    // Construtor temporário enquanto o Service não está pronto
    public JavaBridge() {
        this.apiBridge = null;
    }

    // Construtor utilizado quando o Service estiver disponível
    public JavaBridge(DispensaApiBridge apiBridge) {
        this.apiBridge = apiBridge;
    }

    private DispensaApiBridge getApiBridge() {
        if (apiBridge == null) {
            throw new IllegalStateException(
                    "O serviço da despensa ainda não foi configurado."
            );
        }

        return apiBridge;
    }


    public String cadastrarItem(String itemJson) {
        return getApiBridge().cadastrarItem(itemJson);
    }

    public String listarItens() {
        return getApiBridge().listarItens();
    }

    public String buscarItem(String id) {
        return getApiBridge().buscarItem(id);
    }

    public String atualizarItem(String itemJson) {
        return getApiBridge().atualizarItem(itemJson);
    }

    public String removerItem(String id) {
        return getApiBridge().removerItem(id);
    }

    public String listarExpirados() {
        return getApiBridge().listarExpirados();
    }

    public String listarProximosAExpirar(int prazo) {
        return getApiBridge().listarProximosAExpirar(prazo);
    }

    public String listarPorCategoria(String categoriaJson) {
        return getApiBridge().listarPorCategoria(categoriaJson);
    }

    public String registrarEntrada(String id, int quantidade) {
        return getApiBridge().registrarEntrada(id, quantidade);
    }

    public String registrarSaida(String id, int quantidade) {
        return getApiBridge().registrarSaida(id, quantidade);
    }

    public String cadastrarCategoria(String categoriaJson) {
        return getApiBridge().cadastrarCategoria(categoriaJson);
    }

    public String removerCategoria(String categoriaId) {
        return getApiBridge().removerCategoria(categoriaId);
    }

    public String listarCategorias() {
        return getApiBridge().listarCategorias();
    }
}
