package com.develimz.gerenciamento_dispensa.application;

import java.util.Objects;

import com.develimz.gerenciamento_dispensa.bridge.DispensaApiBridge;

public class JavaBridge {

    private final DispensaApiBridge apiBridge;

    public JavaBridge(DispensaApiBridge apiBridge) {
        this.apiBridge = Objects.requireNonNull(
            apiBridge,
            "A API Bridge não pode ser nula."
        );
    }

    public String cadastrarItem(String itemJson) {
        return apiBridge.cadastrarItem(itemJson);
    }

    public String listarItens() {
        return apiBridge.listarItens();
    }

    public String buscarItem(String id) {
        return apiBridge.buscarItem(id);
    }

    public String atualizarItem(String itemJson) {
        return apiBridge.atualizarItem(itemJson);
    }

    public String removerItem(String id) {
        return apiBridge.removerItem(id);
    }

    public String listarExpirados() {
        return apiBridge.listarExpirados();
    }

    public String listarProximosAExpirar(int prazo) {
        return apiBridge.listarProximosAExpirar(prazo);
    }

    public String listarPorCategoria(String categoriaJson) {
        return apiBridge.listarPorCategoria(categoriaJson);
    }

    public String registrarEntrada(String id, int quantidade) {
        return apiBridge.registrarEntrada(id, quantidade);
    }

    public String registrarSaida(String id, int quantidade) {
        return apiBridge.registrarSaida(id, quantidade);
    }

    public String cadastrarCategoria(String categoriaJson) {
        return apiBridge.cadastrarCategoria(categoriaJson);
    }

    public String removerCategoria(String categoriaId) {
        return apiBridge.removerCategoria(categoriaId);
    }

    public String listarCategorias() {
        return apiBridge.listarCategorias();
    }
}