package com.develimz.gerenciamento_dispensa.repository;

import com.develimz.gerenciamento_dispensa.database.ConnectionFactory;
import com.develimz.gerenciamento_dispensa.entities.Categoria;
import com.develimz.gerenciamento_dispensa.entities.Item;

import java.sql.*;
import java.time.LocalDate;

public class ItemRepository {
    private final ConnectionFactory connectionFactory;

    public ItemRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void save(Item item){
        String sqlItem ="INSERT INTO ITEMS (NOME,PRAZO_VALIDADE,UNIDADE_MEDIDA,CATEGORIA_ID)VALUES(?,?,?,?);";
        String sqlEstoque ="INSERT INTO ESTOQUE (ITEM_ID,QUANTIDADE_MINIMA,QUANTIDADE_ATUAL)VALUES(?,?,?);";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement psm = conn.prepareStatement(sqlItem, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement psm2 = conn.prepareStatement(sqlEstoque)){

            conn.setAutoCommit(false);

            try {
                psm.setString(1, item.getName());
                psm.setString(2, item.getPrazoValidade().toString());                psm.setString(3, item.getUnidadeMedida());
                if (item.getCategoria() != null) {
                    psm.setLong(4, item.getCategoria().getId());
                } else {
                    psm.setNull(4, Types.INTEGER);
                }
                psm.executeUpdate();

                ResultSet generatedKeys = psm.getGeneratedKeys();
                if (!generatedKeys.next()) {
                    throw new SQLException("Não foi possível recuperar o ID do item.");
                }
                item.setId(generatedKeys.getLong(1));
                psm2.setLong(1, item.getId());
                psm2.setLong(3, item.getQuantidade());
                psm2.setLong(2, item.getQuantidadeMinima());

                psm2.executeUpdate();
                conn.commit();


            }catch (SQLException e){
                conn.rollback();
                throw e;
            }finally {
                conn.setAutoCommit(true);
            }



        } catch (SQLException e) {

            throw new RuntimeException(e);

        }
    }

    public Item[] findAll() {
    	String sqlCount = """
    		    SELECT COUNT(*)
    		    FROM ITEMS i
    		    INNER JOIN ESTOQUE e ON i.id = e.item_id;
    		    """;

        String sqlSelect = "SELECT\n" +
                "                i.id AS item_id,\n" +
                "                i.nome AS item_nome,\n" +
                "                i.prazo_validade,\n" +
                "                i.unidade_medida,\n" +
                "                c.id AS categoria_id,\n" +
                "                c.nome AS categoria_nome,\n" +
                "                e.quantidade_minima,\n" +
                "                e.quantidade_atual\n" +
                "            FROM ITEMS i\n" +
                "    		 LEFT JOIN CATEGORIAS c ON i.categoria_id = c.id\n" +
                "    		 INNER JOIN ESTOQUE e ON i.id = e.item_id;";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement psmCount = conn.prepareStatement(sqlCount);
             ResultSet rsCount = psmCount.executeQuery()) {

            if (!rsCount.next()) {
                return new Item[0];
            }

            int quantidadeItens = rsCount.getInt(1);
            Item[] itens = new Item[quantidadeItens];

            try (PreparedStatement psmSelect = conn.prepareStatement(sqlSelect);
                 ResultSet rs = psmSelect.executeQuery()) {

                int i = 0;

                while (rs.next()) {
                	Categoria categoria = null;

                	long categoriaId = rs.getLong("categoria_id");

                	if (!rs.wasNull()) {
                	    categoria = new Categoria();
                	    categoria.setId(categoriaId);
                	    categoria.setNome(rs.getString("categoria_nome"));
                	}

                    Item item = Item.recuperarDoBanco(
                            rs.getLong("item_id"),
                            rs.getString("item_nome"),
                            LocalDate.parse(rs.getString("prazo_validade")),
                            rs.getString("unidade_medida"),
                            rs.getInt("quantidade_minima"),
                            rs.getInt("quantidade_atual"),
                            categoria
                    );

                    itens[i] = item;
                    i++;
                }
            }

            return itens;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public Item findById(long id) {
        String sql = """
            SELECT
                i.id AS item_id,
                i.nome AS item_nome,
                i.prazo_validade,
                i.unidade_medida,
                c.id AS categoria_id,
                c.nome AS categoria_nome,
                e.quantidade_minima,
                e.quantidade_atual
            FROM ITEMS i
            LEFT JOIN CATEGORIAS c ON i.categoria_id = c.id
            INNER JOIN ESTOQUE e ON i.id = e.item_id
            WHERE i.id = ?;
            """;

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement psm = conn.prepareStatement(sql)) {

            psm.setLong(1, id);

            try (ResultSet rs = psm.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                Categoria categoria = null;
                long categoriaId = rs.getLong("categoria_id");

                if (!rs.wasNull()) {
                    categoria = new Categoria();
                    categoria.setId(categoriaId);
                    categoria.setNome(rs.getString("categoria_nome"));
                }

                return Item.recuperarDoBanco(
                        rs.getLong("item_id"),
                        rs.getString("item_nome"),
                        LocalDate.parse(rs.getString("prazo_validade")),
                        rs.getString("unidade_medida"),
                        rs.getInt("quantidade_minima"),
                        rs.getInt("quantidade_atual"),
                        categoria
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Item item) {
        String sqlItem = """
            UPDATE items
            SET nome = ?, prazo_validade = ?,
                unidade_medida = ?, categoria_id = ?
            WHERE id = ?;
            """;

        String sqlEstoque = """
            UPDATE estoque
            SET quantidade_minima = ?, quantidade_atual = ?
            WHERE item_id = ?;
            """;

        try (Connection conn = connectionFactory.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement psm = conn.prepareStatement(sqlItem)) {
                    psm.setString(1, item.getName());
                    psm.setString(2, item.getPrazoValidade().toString());
                    psm.setString(3, item.getUnidadeMedida());
                    if (item.getCategoria() != null) {
                        psm.setLong(4, item.getCategoria().getId());
                    } else {
                        psm.setNull(4, Types.INTEGER);
                    }
                    psm.setLong(5, item.getId());

                    int linhasAfetadas = psm.executeUpdate();

                    if (linhasAfetadas == 0) {
                        throw new SQLException("Item não encontrado.");
                    }
                }

                try (PreparedStatement psm = conn.prepareStatement(sqlEstoque)) {
                    psm.setInt(1, item.getQuantidadeMinima());
                    psm.setInt(2, item.getQuantidade());
                    psm.setLong(3, item.getId());

                    int linhasAfetadas = psm.executeUpdate();

                    if (linhasAfetadas == 0) {
                        throw new SQLException("Estoque do item não encontrado.");
                    }
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }finally {
                conn.setAutoCommit(true);
            }


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void deleteById(long id) {
        String sql = "DELETE FROM items WHERE id = ?;";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement psm = conn.prepareStatement(sql)) {

            psm.setLong(1, id);

            int linhasAfetadas = psm.executeUpdate();

            if (linhasAfetadas == 0) {
                System.out.println("Não existe item a ser deletado.");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteAll(Connection conn) throws SQLException {
        String sqlEstoque = "DELETE FROM ESTOQUE";
        String sqlItens = "DELETE FROM ITEMS";

        try (PreparedStatement psmEstoque = conn.prepareStatement(sqlEstoque);
             PreparedStatement psmItens = conn.prepareStatement(sqlItens)) {

            psmEstoque.executeUpdate();
            psmItens.executeUpdate();
        }
    }

    public void saveAll(Connection conn, Item[] itens) throws SQLException {
        String sqlItem = """
            INSERT INTO ITEMS (
                ID,
                NOME,
                PRAZO_VALIDADE,
                UNIDADE_MEDIDA,
                CATEGORIA_ID
            )
            VALUES (?, ?, ?, ?, ?);
            """;

        String sqlEstoque = """
            INSERT INTO ESTOQUE (
                ITEM_ID,
                QUANTIDADE_MINIMA,
                QUANTIDADE_ATUAL
            )
            VALUES (?, ?, ?);
            """;

        try (PreparedStatement psmItem = conn.prepareStatement(sqlItem);
             PreparedStatement psmEstoque = conn.prepareStatement(sqlEstoque)) {

            for (Item item : itens) {
                psmItem.setLong(1, item.getId());
                psmItem.setString(2, item.getName());
                psmItem.setString(3, item.getPrazoValidade().toString());
                psmItem.setString(4, item.getUnidadeMedida());

                if (item.getCategoria() != null) {
                    psmItem.setLong(5, item.getCategoria().getId());
                } else {
                    psmItem.setNull(5, Types.INTEGER);
                }

                psmItem.executeUpdate();

                psmEstoque.setLong(1, item.getId());
                psmEstoque.setInt(2, item.getQuantidadeMinima());
                psmEstoque.setInt(3, item.getQuantidade());

                psmEstoque.executeUpdate();
            }
        }
    }
}
