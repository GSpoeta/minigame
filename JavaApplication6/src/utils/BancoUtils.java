package utils;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
import model.dao.ConexaoDB;

public class BancoUtils {

    // Cria automaticamente as tabelas necessárias para o funcionamento do jogo.
    public static void criarTabelas() {

        try {
            // Abre a conexão com o banco MySQL e cria o objeto usado para executar SQL.
            Connection con = ConexaoDB.getConnection();
            Statement st = con.createStatement();

            // Tabela responsável por armazenar os usuários, senhas e melhor pontuação.
            String usuarios = "CREATE TABLE IF NOT EXISTS usuarios ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "nome VARCHAR(50) UNIQUE NOT NULL,"
                    + "senha CHAR(4) NOT NULL,"
                    + "melhor_score INT DEFAULT 0"
                    + ");";

            // Tabela responsável por guardar o histórico das partidas de cada usuário.
            String partidas = "CREATE TABLE IF NOT EXISTS partidas ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "usuario_id INT NOT NULL,"
                    + "score INT NOT NULL,"
                    + "data_partida TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE"
                    + ");";

            // Executa os comandos e cria as tabelas caso ainda não existam.
            st.execute(usuarios);
            st.execute(partidas);

            // Fecha os recursos usados na comunicação com o MySQL.
            st.close();
            con.close();

            System.out.println("Banco inicializado com sucesso.");

        } catch (SQLException e) {
            // Mostra no console qualquer erro ocorrido durante a criação das tabelas.
            System.out.println("Erro ao criar tabelas.");
            e.printStackTrace();
        }
    }
}