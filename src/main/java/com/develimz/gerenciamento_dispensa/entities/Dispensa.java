package com.develimz.gerenciamento_dispensa.entities;

import java.util.Arrays;
import java.util.Objects;

public class Dispensa {

    private Item[] itens;
    private int quantidadeItens;
    private Categoria[] categorias;
    private int quantidadeCategorias;

    public Dispensa() {
        this.itens = new Item[5];
        this.categorias = new Categoria[5];
        this.quantidadeItens = 0;
        this.quantidadeCategorias = 0;
    }

    private void garantirCapacidade() {

        if (quantidadeItens == itens.length) {

            itens = Arrays.copyOf(
                itens,
                itens.length * 2
            );

        }
    }
    
    public void adicionarCategoria(Categoria categoria) {
    	
    	if (categoria == null) {
            throw new IllegalArgumentException(
                "A categoria não pode ser nula."
            );
        }
    	
    	if (getCategoriaById(categoria.getId()) != null) {
    		throw new IllegalArgumentException(
                    "Já existe uma categoria com esse identificador."
                );
    	}
    	
    	garantirCapacidade();
    	
    	categorias[quantidadeCategorias] = categoria;
    	quantidadeCategorias++;
    }
    
    public Categoria getCategoriaById(long id) {
    	
    	for (int i=0; i<quantidadeCategorias; i++) {
    		if (categorias[i].getId() == id) {
    			return categorias[i];
    		}
    	}
    		
    	return null;
    }

    public void adicionarItem(Item item) {

        if (item == null) {
            throw new IllegalArgumentException(
                "O item não pode ser nulo."
            );
        }

        if (getItemById(item.getId()) != null) {
            throw new IllegalArgumentException(
                "Já existe um item com esse identificador."
            );
        }

        garantirCapacidade();

        itens[quantidadeItens] = item;
        quantidadeItens++;
    }

    public Item getItemById(long id) {

        for (int i = 0; i < quantidadeItens; i++) {

            if (itens[i].getId() == id) {
                return itens[i];
            }

        }

        return null;
    }

    public boolean removerItem(long id) {

        for (int i = 0; i < quantidadeItens; i++) {

            if (itens[i].getId() == id) {

                // Desloca os elementos seguintes
                for (int j = i; j < quantidadeItens - 1; j++) {
                    itens[j] = itens[j + 1];
                }

                quantidadeItens--;
                itens[quantidadeItens] = null;

                return true;
            }

        }

        return false;
    }

    public boolean atualizarItem(Item item) {

        if (item == null) {
            throw new IllegalArgumentException(
                "O item não pode ser nulo."
            );
        }

        for (int i = 0; i < quantidadeItens; i++) {

            if (itens[i].getId() == item.getId()) {
                itens[i] = item;
                return true;
            }

        }

        return false;
    }

    public Item[] getAllItems() {

        return Arrays.copyOf(
            itens,
            quantidadeItens
        );
    }

    public int getQuantidadeItens() {
        return quantidadeItens;
    }
    
    public Item[] getAllExpirados() {

        return Arrays.stream(itens, 0, quantidadeItens)
            .filter(Item::estaExpirado)
            .toArray(Item[]::new);

    }
    
    public Item[] getProximosAExpirar(int prazoDias) {

        if (prazoDias < 0) {
            throw new IllegalArgumentException(
                "O prazo não pode ser negativo."
            );
        }

        return Arrays.stream(itens, 0, quantidadeItens)
            .filter(item -> !item.estaExpirado())
            .filter(item -> item.getDiasParaExpirar() <= prazoDias)
            .toArray(Item[]::new);

    }
    
    public Item[] getAllByCategoria(Categoria categoria) {
    	
    	if (categoria != null && getCategoriaById(categoria.getId()) == null) {
    		throw new IllegalArgumentException(
    			"A categoria informada não existe."
    		);
    	}
    	
    	return Arrays.stream(itens, 0, quantidadeItens)
    		.filter(item -> Objects.equals(categoria, item.getCategoria()))
    		.toArray(Item[]::new);
    }
}
