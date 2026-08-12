package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Usuario;

public class UsuarioDAO {

    // Conexão reutilizada pelos métodos que acessam a tabela usuarios.
    private Connection con;

    // Abre a conexão com o banco ao criar o DAO.
    public UsuarioDAO() throws SQLException {
        con = ConexaoDB.getConnection();
    }

    // Cadastra um novo usuário com nome, senha e score inicial.
    public boolean cadastrar(Usuario usuario) {
        try {
            String sql = "INSERT INTO usuarios(nome, senha, melhor_score) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, usuario.getNome());
            pst.setString(2, usuario.getSenha());
            pst.setInt(3, usuario.getMelhorScore());

            pst.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Procura um usuário usando nome e senha para realizar o Login.
    public Usuario login(String nome, String senha) {
        try {
            String sql = "SELECT * FROM usuarios WHERE nome = ? AND senha = ?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, nome);
            pst.setString(2, senha);

            ResultSet rs = pst.executeQuery();

            // Se encontrou o usuário, transforma os dados do banco em um objeto Usuario.
            if (rs.next()) {
                Usuario usuario = new Usuario();

                usuario.setId(rs.getInt("id"));
                usuario.setNome(rs.getString("nome"));
                usuario.setSenha(rs.getString("senha"));
                usuario.setMelhorScore(rs.getInt("melhor_score"));

                return usuario;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Retorna null quando o Login não encontra nenhum usuário válido.
        return null;
    }

    // Busca um usuário somente pelo nome, usado principalmente no Cadastro.
    public Usuario buscarUsuario(String nome) {
        try {
            String sql = "SELECT * FROM usuarios WHERE nome = ?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, nome);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                Usuario usuario = new Usuario();

                usuario.setId(rs.getInt("id"));
                usuario.setNome(rs.getString("nome"));
                usuario.setSenha(rs.getString("senha"));
                usuario.setMelhorScore(rs.getInt("melhor_score"));

                return usuario;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Atualiza o recorde somente quando o novo score for maior que o score salvo.
    public void atualizarScore(int id, int score) {
        try {
            String sql = "UPDATE usuarios SET melhor_score = ? WHERE id = ? AND melhor_score < ?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, score);
            pst.setInt(2, id);
            pst.setInt(3, score);

            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Retorna os três usuários cadastrados mais recentemente.
    public ArrayList<Usuario> ultimosJogadores() {
        ArrayList<Usuario> lista = new ArrayList<>();

        try {
            String sql = "SELECT * FROM usuarios ORDER BY id DESC LIMIT 3";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Usuario usuario = new Usuario();

                usuario.setId(rs.getInt("id"));
                usuario.setNome(rs.getString("nome"));
                usuario.setSenha(rs.getString("senha"));
                usuario.setMelhorScore(rs.getInt("melhor_score"));

                lista.add(usuario);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // Retorna os três jogadores com maior score e a data em que atingiram o recorde.
    public List<Usuario> buscarTop3Jogadores() {
        List<Usuario> jogadores = new ArrayList<>();

        // Junta usuarios e partidas para encontrar a data correspondente ao melhor score.
        String sql = "SELECT u.id, u.nome, u.senha, u.melhor_score, "
                + "DATE_FORMAT(MAX(p.data_partida), '%d/%m/%Y %H:%i') AS data_score "
                + "FROM usuarios u "
                + "LEFT JOIN partidas p ON p.usuario_id = u.id AND p.score = u.melhor_score "
                + "GROUP BY u.id, u.nome, u.senha, u.melhor_score "
                + "ORDER BY u.melhor_score DESC LIMIT 3";

        try {
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                // Cria o usuário usando os dados retornados pelo ranking.
                Usuario usuario = new Usuario(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("senha"),
                        rs.getInt("melhor_score")
                );

                // Recupera a data do melhor score.
                String data = rs.getString("data_score");

                if (data == null) {
                    data = "Sem partida registrada";
                }

                usuario.setDataMelhorScore(data);
                jogadores.add(usuario);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return jogadores;
    }
}