
package com.develimz.gerenciamento_dispensa;

import com.develimz.gerenciamento_dispensa.database.DataBaseConnection;
import com.develimz.gerenciamento_dispensa.database.DataBaseInitialize;
import com.develimz.gerenciamento_dispensa.entities.Categoria;
import com.develimz.gerenciamento_dispensa.entities.Item;
import com.develimz.gerenciamento_dispensa.repository.CategoriaRepository;
import com.develimz.gerenciamento_dispensa.repository.ItemRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ItemRepositoryTest {

    private ItemRepository itemRepository;
    private CategoriaRepository categoriaRepository;

    @BeforeEach
    void setUp() throws Exception {

        try (Connection connection = DataBaseConnection.getTestConnection()) {
            DataBaseInitialize.initialize(connection);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("DELETE FROM items");
                statement.executeUpdate("DELETE FROM categorias");
            }
        }

        itemRepository = new ItemRepository(
                DataBaseConnection::getTestConnection
        );

        categoriaRepository = new CategoriaRepository(
                DataBaseConnection::getTestConnection
        );
    }

    private Categoria criarCategoria(String nome) {
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoriaRepository.save(categoria);
        return categoria;
    }

    private Item criarItem(String nome, Categoria categoria) {
        return new Item(
                0,
                nome,
                LocalDate.now().plusDays(30),
                "kg",
                5,
                10,
                categoria
        );
    }

    @Test
    void deveSalvarItemEEstoque() {
        Categoria categoria = criarCategoria("Alimentos");
        Item item = criarItem("Arroz", categoria);

        itemRepository.save(item);

        assertTrue(item.getId() > 0);

        Item itemSalvo = itemRepository.findById(item.getId());

        assertNotNull(itemSalvo);
        assertEquals("Arroz", itemSalvo.getName());
        assertEquals(10, itemSalvo.getQuantidade());
        assertEquals(5, itemSalvo.getQuantidadeMinima());
        assertEquals("Alimentos", itemSalvo.getCategoria().getNome());
    }

    @Test
    void deveBuscarItemPorId() {
        Categoria categoria = criarCategoria("Limpeza");
        Item item = criarItem("Detergente", categoria);

        itemRepository.save(item);

        Item resultado = itemRepository.findById(item.getId());

        assertNotNull(resultado);
        assertEquals(item.getId(), resultado.getId());
        assertEquals("Detergente", resultado.getName());
    }

    @Test
    void deveRetornarNullQuandoItemNaoExistir() {
        Item resultado = itemRepository.findById(999);

        assertNull(resultado);
    }

    @Test
    void deveBuscarTodosOsItens() {
        Categoria categoria = criarCategoria("Alimentos");

        Item item1 = criarItem("Arroz", categoria);
        Item item2 = criarItem("Feijão", categoria);

        itemRepository.save(item1);
        itemRepository.save(item2);

        Item[] itens = itemRepository.findAll();

        assertEquals(2, itens.length);

        boolean encontrouArroz = false;
        boolean encontrouFeijao = false;

        for (Item item : itens) {
            if (item.getName().equals("Arroz")) {
                encontrouArroz = true;
            }

            if (item.getName().equals("Feijão")) {
                encontrouFeijao = true;
            }
        }

        assertTrue(encontrouArroz);
        assertTrue(encontrouFeijao);
    }

    @Test
    void deveAtualizarItemEEstoque() {
        Categoria categoriaAntiga = criarCategoria("Alimentos");
        Categoria categoriaNova = criarCategoria("Mercearia");

        Item item = criarItem("Arroz", categoriaAntiga);
        itemRepository.save(item);

        Item itemAtualizado = new Item(
                item.getId(),
                "Arroz integral",
                LocalDate.now().plusDays(60),
                "pacote",
                5,
                20,
                categoriaNova
        );

        itemRepository.update(itemAtualizado);

        Item resultado = itemRepository.findById(item.getId());

        assertNotNull(resultado);
        assertEquals("Arroz integral", resultado.getName());
        assertEquals("pacote", resultado.getUnidadeMedida());
        assertEquals(20, resultado.getQuantidade());
        assertEquals(5, resultado.getQuantidadeMinima());
        assertEquals("Mercearia", resultado.getCategoria().getNome());
    }

    @Test
    void deveExcluirItemEEstoqueEmCascata() throws Exception {
        Categoria categoria = criarCategoria("Alimentos");
        Item item = criarItem("Macarrão", categoria);

        itemRepository.save(item);

        long id = item.getId();

        itemRepository.deleteById(id);

        assertNull(itemRepository.findById(id));

        try (Connection connection = DataBaseConnection.getTestConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(
                     "SELECT COUNT(*) FROM estoque WHERE item_id = " + id
             )) {

            assertTrue(rs.next());
            assertEquals(0, rs.getInt(1));
        }
    }
}
