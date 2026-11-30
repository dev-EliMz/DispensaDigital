package com.develimz.gerenciamento_dispensa.repository;

import com.develimz.gerenciamento_dispensa.database.ConnectionFactory;

import com.develimz.gerenciamento_dispensa.entities.Categoria;

import java.sql.*;

import static java.sql.Statement.*;

public class CategoriaRepository {
    private final ConnectionFactory connectionFactory;

    public CategoriaRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void save(Categoria categoria){
        String sql ="INSERT INTO CATEGORIAS (NOME) VALUES(?);";
        try(Connection conn = connectionFactory.getConnection();
            PreparedStatement preparedStatement = conn.prepareStatement(sql, RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1,categoria.getNome());
            preparedStatement.executeUpdate();

            try(ResultSet generatedKeys = preparedStatement.getGeneratedKeys();){
            if(generatedKeys.next()){
                categoria.setId(generatedKeys.getLong(1));
            }}


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    };

    public Categoria[] findAll(){
        String sqlCountCategorias = "SELECT COUNT(*) FROM CATEGORIAS";

        try(Connection conn = connectionFactory.getConnection();
        PreparedStatement psm = conn.prepareStatement(sqlCountCategorias);
            ResultSet resultSet = psm.executeQuery();
        ) {


            if (resultSet.next()){
                int lengthCategoria = resultSet.getInt(1);
                Categoria[]categorias = new Categoria[lengthCategoria];


                String sqlSelectAll = "SELECT * FROM CATEGORIAS";

                try (PreparedStatement psm2 = conn.prepareStatement(sqlSelectAll);
                    ResultSet resultSet2 = psm2.executeQuery()){


                    int i = 0;
                    while (resultSet2.next()){
                            Categoria categoria = new Categoria();
                            categoria.setNome(resultSet2.getString("nome"));categoria.setId(resultSet2.getLong("id"));
                            categorias[i] = categoria;
                        i++;

                    }


                }
                return  categorias;
            }
             Categoria[] categorias = new Categoria[0];
            return categorias;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    };

    public Categoria findById(long id){
        String sql = "SELECT * FROM CATEGORIAS WHERE ID = ?";
        try (Connection conn = connectionFactory.getConnection();
            PreparedStatement psm = conn.prepareStatement(sql);){

            psm.setLong(1,id);
            try(ResultSet resultSet = psm.executeQuery();) {

                if (resultSet.next()) {
                    Categoria categoria = new Categoria();
                    categoria.setId(id);
                    categoria.setNome(resultSet.getString("nome"));

                    return categoria;
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    };

    public  void  update(Categoria categoria){
        String sql = "UPDATE CATEGORIAS SET NOME = ? WHERE ID =?";

        try(Connection conn = connectionFactory.getConnection();
            PreparedStatement psm = conn.prepareStatement(sql))  {

            psm.setLong(2, categoria.getId());
            psm.setString(1, categoria.getNome());

            int i = psm.executeUpdate();

            if (i == 0){
                System.out.println("Não existe categoria a ser atualizada");
                return;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    };

    public void deleteById(long id){
        String sql = "DELETE FROM  CATEGORIAS WHERE ID =?";

        try(Connection conn =connectionFactory.getConnection();
            PreparedStatement psm = conn.prepareStatement(sql))  {

            psm.setLong(1, id);

            int i = psm.executeUpdate();

            if (i == 0){
                System.out.println("Não existe categoria a ser deletada");
                return;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    };

    public void deleteAll(Connection conn) throws SQLException {
        String sql = "DELETE FROM CATEGORIAS";

        try (PreparedStatement psm = conn.prepareStatement(sql)) {
            psm.executeUpdate();
        }
    }

    public void saveAll(Connection conn, Categoria[] categorias) throws SQLException {
        String sql = """
            INSERT INTO CATEGORIAS (ID, NOME)
            VALUES (?, ?);
            """;

        try (PreparedStatement psm = conn.prepareStatement(sql)) {
            for (Categoria categoria : categorias) {
                psm.setLong(1, categoria.getId());
                psm.setString(2, categoria.getNome());
                psm.addBatch();
            }

            psm.executeBatch();
        }
    }
}
