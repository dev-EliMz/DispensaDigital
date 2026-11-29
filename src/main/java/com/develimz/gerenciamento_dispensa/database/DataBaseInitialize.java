
package com.develimz.gerenciamento_dispensa.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DataBaseInitialize {

    public static void initialize(Connection connection) throws SQLException{

        String sqlCategories = " CREATE TABLE IF NOT EXISTS categorias (\n" +
                "                    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                "                    nome TEXT NOT NULL);";

        String sqlItems ="CREATE TABLE IF NOT EXISTS items (\n" +
                "                    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                "                    nome TEXT NOT NULL,\n" +
                "                    prazo_validade TEXT,\n" +
                "                    unidade_medida TEXT,\n" +
                "                    categoria_id INTEGER NOT NULL,\n" +
                "\n" +
                "                    FOREIGN KEY (categoria_id)\n" +
                "                        REFERENCES categorias(id)\n" +
                "                        ON DELETE RESTRICT\n" +
                "                );";

        String sqlStocks = "    CREATE TABLE IF NOT EXISTS estoque (\n" +
                "                    item_id INTEGER PRIMARY KEY,\n" +
                "                    quantidade_minima INTEGER NOT NULL,\n" +
                "                    quantidade_atual INTEGER NOT NULL,\n" +
                "\n" +
                "                    FOREIGN KEY (item_id)\n" +
                "                        REFERENCES items(id)\n" +
                "                        ON DELETE CASCADE\n" +
                "                );";

        try (
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sqlCategories);
            statement.executeUpdate(sqlItems);
            statement.executeUpdate(sqlStocks);

        }
    }
}
