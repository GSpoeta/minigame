package model;

import java.sql.Timestamp;

public class Partida {

    // Dados principais de uma partida armazenada no banco de dados.
    private int id;
    private int usuarioId;
    private int score;
    private Timestamp dataPartida;

    // Construtor vazio usado quando os dados serão preenchidos posteriormente.
    public Partida() {
    }

    // Construtor usado para registrar uma nova partida.
    // A data é gerada automaticamente pelo MySQL.
    public Partida(int usuarioId, int score) {
        this.usuarioId = usuarioId;
        this.score = score;
    }

    // Construtor completo, normalmente usado ao carregar uma partida do banco.
    public Partida(int id, int usuarioId, int score, Timestamp dataPartida) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.score = score;
        this.dataPartida = dataPartida;
    }

    // Getters permitem consultar os dados da partida.
    public int getId() { return id; }
    public int getUsuarioId() { return usuarioId; }
    public int getScore() { return score; }
    public Timestamp getDataPartida() { return dataPartida; }

    // Setters permitem alterar os dados da partida.
    public void setId(int id) { this.id = id; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public void setScore(int score) { this.score = score; }
    public void setDataPartida(Timestamp dataPartida) { this.dataPartida = dataPartida; }
}