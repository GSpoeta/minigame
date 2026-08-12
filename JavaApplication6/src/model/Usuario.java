package model;

public class Usuario {

    // Dados principais do usuário armazenados no banco.
    private int id;
    private String nome;
    private String senha;
    private int melhorScore;

    // Guarda a data em que o jogador conseguiu seu melhor score.
    private String dataMelhorScore;

    // Construtor vazio usado quando os dados serão preenchidos posteriormente.
    public Usuario() {
    }

    // Construtor completo, normalmente usado ao carregar um usuário do banco.
    public Usuario(int id, String nome, String senha, int melhorScore) {
        this.id = id;
        this.nome = nome;
        this.senha = senha;
        this.melhorScore = melhorScore;
    }

    // Construtor usado principalmente no cadastro de um novo usuário.
    public Usuario(String nome, String senha) {
        this.nome = nome;
        this.senha = senha;
    }

    // Construtor usado quando já existe uma pontuação associada ao usuário.
    public Usuario(String nome, String senha, int melhorScore) {
        this.nome = nome;
        this.senha = senha;
        this.melhorScore = melhorScore;
    }

    // Getters e Setters permitem consultar e alterar os dados do usuário.
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public int getMelhorScore() { return melhorScore; }
    public void setMelhorScore(int melhorScore) { this.melhorScore = melhorScore; }

    public String getDataMelhorScore() { return dataMelhorScore; }
    public void setDataMelhorScore(String dataMelhorScore) { this.dataMelhorScore = dataMelhorScore; }
}