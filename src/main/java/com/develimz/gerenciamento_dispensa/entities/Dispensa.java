package com.develimz.gerenciamento_dispensa.entities;

import java.util.Arrays;

public class Dispensa {

    private Item[] itens;
    private int quantidadeItens;

    private Categoria[] categorias;
    private int quantidadeCategorias;

    private long proximoIdItem = 1;
    private long proximoIdCategoria = 1;

    public Dispensa() {
        this.itens = new Item[5];
        this.categorias = new Categoria[5];

        this.quantidadeItens = 0;
        this.quantidadeCategorias = 0;
    }

    public long gerarIdItem() {
        if (proximoIdItem == Long.MAX_VALUE) {
            throw new IllegalStateException(
                "Não há mais identificadores disponíveis para itens."
            );
        }

        return proximoIdItem++;
    }

    public long gerarIdCategoria() {
        if (proximoIdCategoria == Long.MAX_VALUE) {
            throw new IllegalStateException(
                "Não há mais identificadores disponíveis para categorias."
            );
        }

        return proximoIdCategoria++;
    }

    public void inicializarProximoIdItem(long maiorIdExistente) {
        if (maiorIdExistente < 0 || maiorIdExistente == Long.MAX_VALUE) {
            throw new IllegalArgumentException(
                "O maior ID informado é inválido."
            );
        }

        proximoIdItem = Math.max(
            proximoIdItem,
            maiorIdExistente + 1
        );
    }

    public void inicializarProximoIdCategoria(long maiorIdExistente) {
        if (maiorIdExistente < 0 || maiorIdExistente == Long.MAX_VALUE) {
            throw new IllegalArgumentException(
                "O maior ID informado é inválido."
            );
        }

        proximoIdCategoria = Math.max(
            proximoIdCategoria,
            maiorIdExistente + 1
        );
    }

    private void garantirCapacidadeItens() {
        if (quantidadeItens == itens.length) {
            itens = Arrays.copyOf(
                itens,
                itens.length == 0 ? 1 : itens.length * 2
            );
        }
    }

    private void garantirCapacidadeCategorias() {
        if (quantidadeCategorias == categorias.length) {
            categorias = Arrays.copyOf(
                categorias,
                categorias.length == 0 ? 1 : categorias.length * 2
            );
        }
    }


    public void adicionarCategoria(Categoria categoria) {

        if (categoria == null) {
            throw new IllegalArgumentException(
                "A categoria não pode ser nula."
            );
        }

        if (categoria.getId() <= 0) {
            throw new IllegalArgumentException(
                "A categoria deve possuir um ID válido."
            );
        }

        if (getCategoriaById(categoria.getId()) != null) {
            throw new IllegalArgumentException(
                "Já existe uma categoria com esse identificador."
            );
        }

        garantirCapacidadeCategorias();

        categorias[quantidadeCategorias] = categoria;
        quantidadeCategorias++;

        inicializarProximoIdCategoria(categoria.getId());
    }

    public Categoria getCategoriaById(long id) {

        for (int i = 0; i < quantidadeCategorias; i++) {
            if (categorias[i].getId() == id) {
                return categorias[i];
            }
        }

        return null;
    }

    public void removerCategoria(long id) {

        int indice = -1;

        for (int i = 0; i < quantidadeCategorias; i++) {
            if (categorias[i].getId() == id) {
                indice = i;
                break;
            }
        }

        if (indice == -1) {
            throw new IllegalArgumentException(
                "A categoria informada não existe."
            );
        }

        if (getAllByCategoria(id).length > 0) {
            throw new IllegalStateException(
                "Não é possível remover uma categoria que possui itens associados."
            );
        }

        for (int i = indice; i < quantidadeCategorias - 1; i++) {
            categorias[i] = categorias[i + 1];
        }

        quantidadeCategorias--;
        categorias[quantidadeCategorias] = null;
    }

    public Categoria[] getAllCategorias() {
        return Arrays.copyOf(
            categorias,
            quantidadeCategorias
        );
    }

    public int getQuantidadeCategorias() {
        return quantidadeCategorias;
    }

    public void adicionarItem(Item item) {

        if (item == null) {
            throw new IllegalArgumentException(
                "O item não pode ser nulo."
            );
        }

        if (item.getId() <= 0) {
            throw new IllegalArgumentException(
                "O item deve possuir um ID válido."
            );
        }

        if (getItemById(item.getId()) != null) {
            throw new IllegalArgumentException(
                "Já existe um item com esse identificador."
            );
        }

        if (item.getCategoria() == null) {
            throw new IllegalArgumentException(
                "O item deve possuir uma categoria."
            );
        }

        Categoria categoria = getCategoriaById(
            item.getCategoria().getId()
        );

        if (categoria == null) {
            throw new IllegalArgumentException(
                "A categoria do item não está cadastrada na dispensa."
            );
        }

        // Mantém a referência da categoria gerenciada pela Dispensa.
        item.setCategoria(categoria);

        garantirCapacidadeItens();

        itens[quantidadeItens] = item;
        quantidadeItens++;

        inicializarProximoIdItem(item.getId());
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

                if (item.getCategoria() == null) {
                    throw new IllegalArgumentException(
                        "O item deve possuir uma categoria."
                    );
                }

                Categoria categoria = getCategoriaById(
                    item.getCategoria().getId()
                );

                if (categoria == null) {
                    throw new IllegalArgumentException(
                        "A categoria do item não está cadastrada."
                    );
                }

                item.setCategoria(categoria);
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

        if (categoria == null) {
            throw new IllegalArgumentException(
                "A categoria não pode ser nula."
            );
        }

        return getAllByCategoria(categoria.getId());
    }

    public Item[] getAllByCategoria(long categoriaId) {

        if (getCategoriaById(categoriaId) == null) {
            throw new IllegalArgumentException(
                "A categoria informada não existe."
            );
        }

        return Arrays.stream(itens, 0, quantidadeItens)
            .filter(item -> item.getCategoria() != null)
            .filter(item ->
                item.getCategoria().getId() == categoriaId
            )
            .toArray(Item[]::new);
    }
}
