package com.develimz.gerenciamento_dispensa.application;

import com.develimz.gerenciamento_dispensa.bridge.DispensaApiBridge;

public class JavaBridge {

    private final DispensaApiBridge apiBridge;

    // Construtor temporário enquanto o Service não está pronto
    public JavaBridge() {
        this.apiBridge = null;
    }

    // Construtor que será utilizado quando tivermos o Service
    public JavaBridge(DispensaApiBridge apiBridge) {
        this.apiBridge = apiBridge;
    }

    public String listarItens() {
        return apiBridge.listarItens();
    }
}