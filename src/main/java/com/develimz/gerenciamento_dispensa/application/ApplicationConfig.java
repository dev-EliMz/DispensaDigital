package com.develimz.gerenciamento_dispensa.application;

import com.develimz.gerenciamento_dispensa.bridge.DispensaApiBridge;
import com.develimz.gerenciamento_dispensa.entities.Dispensa;
import com.develimz.gerenciamento_dispensa.services.DispensaService;
import com.develimz.gerenciamento_dispensa.services.InMemoryDispensaService;

public class ApplicationConfig {

    public static JavaBridge criarJavaBridge(Dispensa dispensa) {

        DispensaService service =
                new InMemoryDispensaService(dispensa);

        DispensaApiBridge apiBridge =
                new DispensaApiBridge(service);

        return new JavaBridge(apiBridge);
    }
}