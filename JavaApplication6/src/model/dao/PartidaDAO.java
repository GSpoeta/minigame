package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PartidaDAO {

    // Salva uma nova partida no histórico, registrando o jogador e seu score final.
    public void salvarPartida(int usuarioId, int score) throws SQLException {

        // Comando SQL responsável por inserir a partida na tabela partidas.
        String sql = "INSERT INTO partidas (usuario_id, score) VALUES (?, ?)";

        // Abre a conexão e fecha automaticamente os recursos após executar o INSERT.
        try (Connection conexao = ConexaoDB.getConnection();
             PreparedStatement pst = conexao.prepareStatement(sql)) {

            pst.setInt(1, usuarioId);
            pst.setInt(2, score);

            pst.executeUpdate();
        }
    }

    // Atualiza o melhor score do jogador somente se a nova pontuação for maior.
    public void atualizarMelhorScore(int usuarioId, int score) throws SQLException {

        // A condição melhor_score < ? impede que um recorde maior seja substituído por um menor.
        String sql = "UPDATE usuarios SET melhor_score = ? WHERE id = ? AND melhor_score < ?";

        // Abre a conexão e executa a atualização no usuário correspondente.
        try (Connection conexao = ConexaoDB.getConnection();
             PreparedStatement pst = conexao.prepareStatement(sql)) {

            pst.setInt(1, score);
            pst.setInt(2, usuarioId);
            pst.setInt(3, score);

            pst.executeUpdate();
        }
    }
}