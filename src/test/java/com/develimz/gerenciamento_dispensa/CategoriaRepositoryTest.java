package com.develimz.gerenciamento_dispensa;

import com.develimz.gerenciamento_dispensa.database.DataBaseConnection;
import com.develimz.gerenciamento_dispensa.database.DataBaseInitialize;
import com.develimz.gerenciamento_dispensa.entities.Categoria;
import com.develimz.gerenciamento_dispensa.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class CategoriaRepositoryTest {
    private CategoriaRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        try (Connection connection = DataBaseConnection.getTestConnection()) {
            DataBaseInitialize.initialize(connection);
        }

        repository = new CategoriaRepository(
                DataBaseConnection::getTestConnection
        );

        try (Connection connection = DataBaseConnection.getTestConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("DELETE FROM categorias");
        }
    }

    @Test
    void deveSalvarCategoria() {
        Categoria categoria = new Categoria();
        categoria.setNome("Alimentos");

        repository.save(categoria);

        assertTrue(categoria.getId() > 0);

        Categoria categoriaSalva = repository.findById(categoria.getId());

        assertNotNull(categoriaSalva);
        assertEquals("Alimentos", categoriaSalva.getNome());
    }

    @Test
    void deveListarTodasCategorias() {
        Categoria categoria1 = new Categoria();
        categoria1.setNome("Alimentos");

        Categoria categoria2 = new Categoria();
        categoria2.setNome("Bebidas");

        repository.save(categoria1);
        repository.save(categoria2);

        Categoria[] categorias = repository.findAll();

        assertEquals(2, categorias.length);
        assertEquals("Alimentos", categorias[0].getNome());
        assertEquals("Bebidas", categorias[1].getNome());
    }

    @Test
    void deveAtualizarCategoria() {
        Categoria categoria = new Categoria();
        categoria.setNome("Alimentos");

        repository.save(categoria);

        categoria.setNome("Alimentos não perecíveis");

        repository.update(categoria);

        Categoria categoriaAtualizada =
                repository.findById(categoria.getId());

        assertNotNull(categoriaAtualizada);
        assertEquals("Alimentos não perecíveis",
                categoriaAtualizada.getNome());
    }

    @Test
    void deveExcluirCategoria() {
        Categoria categoria = new Categoria();
        categoria.setNome("Alimentos");

        repository.save(categoria);

        repository.deleteById(categoria.getId());

        Categoria categoriaExcluida =
                repository.findById(categoria.getId());

        assertNull(categoriaExcluida);
    }

}
