package model.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoDB {

    // Endereço do banco MySQL utilizado pelo jogo.
    // "minigame" é o nome do banco localizado no computador atual.
    private static final String URL = "jdbc:mysql://localhost:3306/minigame";

    // Usuário e senha utilizados para acessar o MySQL.
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    // Abre e retorna uma nova conexão com o banco de dados.
    // Caso a conexão falhe, o erro SQLException é enviado para quem chamou o método.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}