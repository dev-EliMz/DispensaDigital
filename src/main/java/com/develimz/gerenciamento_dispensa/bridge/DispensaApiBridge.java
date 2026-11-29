package com.develimz.gerenciamento_dispensa.bridge;

import java.time.LocalDate;

import com.develimz.gerenciamento_dispensa.entities.Categoria;
import com.develimz.gerenciamento_dispensa.entities.Item;
import com.develimz.gerenciamento_dispensa.services.DispensaService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

public class DispensaApiBridge {

    private final DispensaService service;
    private final Gson gson;

    public DispensaApiBridge(DispensaService service) {
        this.service = service;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
                        new JsonPrimitive(src.toString())) 
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
                        LocalDate.parse(json.getAsString())) // parsing de localdate "YYYY-MM-DD"
                .create();
    }

    public String cadastrarItem(String itemJson) {
        try {
            Item item = gson.fromJson(itemJson, Item.class);
            Item salvo = service.cadastrarItem(item);
            return gson.toJson(ApiResponse.ok(salvo));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String listarItens() {
        try {
            return gson.toJson(ApiResponse.ok(service.listarItens()));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String buscarItem(String id) {
        try {
            return gson.toJson(ApiResponse.ok(service.buscarItem(id)));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String atualizarItem(String itemJson) {
        try {
            Item item = gson.fromJson(itemJson, Item.class);
            return gson.toJson(ApiResponse.ok(service.atualizarItem(item)));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String removerItem(String id) {
        try {
            service.removerItem(id);
            return gson.toJson(ApiResponse.ok("Item removido com sucesso"));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }
    
    public String cadastrarCategoria(String categoriaJson) {
    	try {
            Categoria categoria = gson.fromJson(categoriaJson, Categoria.class);
            return gson.toJson(ApiResponse.ok(service.cadastrarCategoria(categoria)));
        } catch (Exception e) {
        	return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }
    
    public String removerCategoria(String categoriaId) {
        try {
            service.removerCategoria(categoriaId);
            return gson.toJson(ApiResponse.ok("Categoria removida com sucesso"));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String listarExpirados() {
        try {
            return gson.toJson(ApiResponse.ok(service.listarExpirados()));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String listarProximosAExpirar(int prazo) {
        try {
            return gson.toJson(ApiResponse.ok(service.listarProximosAExpirar(prazo)));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String listarCategorias() {
        try {
            return gson.toJson(ApiResponse.ok(service.listarCategorias()));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }
    
    public String listarPorCategoria(String categoriaJson) {
        try {
            Categoria categoria = gson.fromJson(categoriaJson, Categoria.class);
            return gson.toJson(ApiResponse.ok(service.listarPorCategoria(categoria)));
        } catch (Exception e) {
        	return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String registrarEntrada(String id, int quantidade) {
        try {
            return gson.toJson(ApiResponse.ok(service.registrarEntrada(id, quantidade)));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }

    public String registrarSaida(String id, int quantidade) {
        try {
            return gson.toJson(ApiResponse.ok(service.registrarSaida(id, quantidade)));
        } catch (Exception e) {
            return gson.toJson(ApiResponse.fail(e.getMessage()));
        }
    }
}

