package com.develimz.gerenciamento_dispensa.application;

import com.develimz.gerenciamento_dispensa.bridge.DispensaApiBridge;
import com.develimz.gerenciamento_dispensa.services.DispensaService;

public class ApplicationConfig {
    public  static DispensaApiBridge criarBridge(DispensaService service){
        return  new DispensaApiBridge(service);
    }
}
