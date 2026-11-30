package com.develimz.gerenciamento_dispensa.services;

import com.develimz.gerenciamento_dispensa.entities.Categoria;
import com.develimz.gerenciamento_dispensa.entities.Dispensa;
import com.develimz.gerenciamento_dispensa.entities.Item;
import com.develimz.gerenciamento_dispensa.exceptions.CategoriaNaoEncontradaException;
import com.develimz.gerenciamento_dispensa.exceptions.ItemNaoEncontradoException;

public class InMemoryDispensaService implements DispensaService {

    private final Dispensa dispensa;

    public InMemoryDispensaService(Dispensa dispensa) {
        if (dispensa == null) {
            throw new IllegalArgumentException(
                "A dispensa não pode ser nula."
            );
        }

        this.dispensa = dispensa;
    }

    @Override
    public Item cadastrarItem(Item item) {

        if (item == null) {
            throw new IllegalArgumentException(
                "O item não pode ser nulo."
            );
        }

        if (item.getId() != 0) {
            throw new IllegalArgumentException(
                "O item já possui um identificador."
            );
        }

        if (item.getCategoria() != null) {

            Categoria categoria = buscarCategoriaPorId(
                item.getCategoria().getId()
            );
            
            if (categoria == null) {
            	throw new CategoriaNaoEncontradaException(
                    "A categoria informada no item não foi encontrada."
                );
            }

            item.setCategoria(categoria);
        }
        
        item.setId(dispensa.gerarIdItem());

        dispensa.adicionarItem(item);

        return item;
    }

    @Override
    public Item[] listarItens() {
        return dispensa.getAllItems();
    }

    @Override
    public Item buscarItem(String id) {

        long itemId = parseId(id);

        Item item = dispensa.getItemById(itemId);

        if (item == null) {
            throw new ItemNaoEncontradoException(
                "O item informado não foi encontrado."
            );
        }

        return item;
    }

    @Override
    public Item atualizarItem(Item item) {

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

        // Verifica se o item existe.
        buscarItem(String.valueOf(item.getId()));

        if (item.getCategoria() != null) {

            Categoria categoria = buscarCategoriaPorId(
                item.getCategoria().getId()
            );
            
            if (categoria == null) {
            	throw new CategoriaNaoEncontradaException(
                    "A categoria informada no item não foi encontrada."
                );
            }

            item.setCategoria(categoria);
        }

        boolean atualizado = dispensa.atualizarItem(item);

        if (!atualizado) {
            throw new ItemNaoEncontradoException(
                "O item informado não foi encontrado."
            );
        }

        return item;
    }

    @Override
    public void removerItem(String id) {

        Item item = buscarItem(id);

        dispensa.removerItem(item.getId());
    }

    @Override
    public Item[] listarExpirados() {
        return dispensa.getAllExpirados();
    }

    @Override
    public Item[] listarProximosAExpirar(int prazo) {

        if (prazo < 0) {
            throw new IllegalArgumentException(
                "O prazo não pode ser negativo."
            );
        }

        return dispensa.getProximosAExpirar(prazo);
    }

    @Override
    public Categoria cadastrarCategoria(Categoria categoria) {

        if (categoria == null) {
            throw new IllegalArgumentException(
                "A categoria não pode ser nula."
            );
        }

        if (categoria.getId() != 0) {
            throw new IllegalArgumentException(
                "A categoria já possui um identificador."
            );
        }

        categoria.setId(dispensa.gerarIdCategoria());

        dispensa.adicionarCategoria(categoria);

        return categoria;
    }

    private Categoria buscarCategoria(String categoriaId) {

        long id = parseId(categoriaId);

        return buscarCategoriaPorId(id);
    }

    private Categoria buscarCategoriaPorId(long id) {

        Categoria categoria = dispensa.getCategoriaById(id);

        if (categoria == null) {
            throw new CategoriaNaoEncontradaException(
                "A categoria informada não foi encontrada."
            );
        }

        return categoria;
    }

    @Override
    public void removerCategoria(String categoriaId) {

        Categoria categoria = buscarCategoria(categoriaId);

        // Dispensa verifica se existem itens associados.
        dispensa.removerCategoria(categoria.getId());
    }

    @Override
    public Categoria[] listarCategorias() {
        return dispensa.getAllCategorias();
    }

    @Override
    public Item[] listarPorCategoria(Categoria categoria) {

        if (categoria == null) {
            throw new IllegalArgumentException(
                "A categoria não pode ser nula."
            );
        }

        Categoria categoriaGerenciada = buscarCategoriaPorId(
            categoria.getId()
        );

        return dispensa.getAllByCategoria(
            categoriaGerenciada.getId()
        );
    }

    @Override
    public Item registrarEntrada(String id, int quantidade) {

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "A quantidade de entrada deve ser positiva."
            );
        }

        Item item = buscarItem(id);

        item.adicionarUnidades(quantidade);

        return item;
    }

    @Override
    public Item registrarSaida(String id, int quantidade) {

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "A quantidade de saída deve ser positiva."
            );
        }

        Item item = buscarItem(id);

        item.removerUnidades(quantidade);

        return item;
    }

    private long parseId(String id) {

        long numericId;

        try {
            numericId = Long.parseLong(id);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Formato de ID inválido: " + id
            );
        }

        if (numericId <= 0) {
            throw new IllegalArgumentException(
                "O ID deve ser positivo e maior que zero."
            );
        }

        return numericId;
    }
}
