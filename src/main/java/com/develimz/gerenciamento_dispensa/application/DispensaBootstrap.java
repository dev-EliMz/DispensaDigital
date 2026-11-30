package com.develimz.gerenciamento_dispensa.application;

import com.develimz.gerenciamento_dispensa.entities.Categoria;
import com.develimz.gerenciamento_dispensa.entities.Dispensa;
import com.develimz.gerenciamento_dispensa.entities.Item;
import com.develimz.gerenciamento_dispensa.repository.CategoriaRepository;
import com.develimz.gerenciamento_dispensa.repository.ItemRepository;
import com.develimz.gerenciamento_dispensa.database.ConnectionFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class DispensaBootstrap {

	private final ConnectionFactory connectionFactory;
	private final ItemRepository itemRepository;
	private final CategoriaRepository categoriaRepository;

	public DispensaBootstrap(
	        ConnectionFactory connectionFactory,
	        ItemRepository itemRepository,
	        CategoriaRepository categoriaRepository
	) {
	    this.connectionFactory = connectionFactory;
	    this.itemRepository = itemRepository;
	    this.categoriaRepository = categoriaRepository;
	}

    public Dispensa carregarDispensa() {

        Dispensa dispensa = new Dispensa();

        Categoria[] categorias = categoriaRepository.findAll();

        for (Categoria categoria : categorias) {
            dispensa.adicionarCategoria(categoria);
        }

        Item[] itens = itemRepository.findAll();

        for (Item item : itens) {

        	if (item.getCategoria() != null) {

                Categoria categoria = dispensa.getCategoriaById(
                    item.getCategoria().getId()
                );

                if (categoria == null) {
                    throw new IllegalArgumentException(
                        "A categoria do item não está cadastrada."
                    );
                }

                item.setCategoria(categoria);
            }

            dispensa.adicionarItem(item);
        }

        return dispensa;
    }

    public void salvarDispensa(Dispensa dispensa) {
        try (Connection conn = connectionFactory.getConnection()) {

            boolean autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                itemRepository.deleteAll(conn);
                categoriaRepository.deleteAll(conn);

                categoriaRepository.saveAll(
                        conn,
                        dispensa.getAllCategorias()
                );

                itemRepository.saveAll(
                        conn,
                        dispensa.getAllItems()
                );

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(autoCommitOriginal);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar a dispensa no banco de dados.", e);
        }
    }
}
