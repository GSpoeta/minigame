package view;

import model.Usuario;

public class TelaReplayMultiplayer extends javax.swing.JFrame {

    // Jogadores participantes da partida Multiplayer.
    private final Usuario player1;
    private final Usuario player2;

    // Pontuação final de cada jogador.
    private final int scoreP1;
    private final int scoreP2;

    // Recebe os dois jogadores e seus scores para montar o resumo da partida.
    public TelaReplayMultiplayer(Usuario player1, Usuario player2, int scoreP1, int scoreP2) {
        this.player1 = player1;
        this.player2 = player2;
        this.scoreP1 = scoreP1;
        this.scoreP2 = scoreP2;

        initComponents();
        carregarDados();

        // Configura a janela e impede que o X encerre o programa inteiro.
        setTitle("MINIGAME - Resumo Multiplayer");
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);

        // Ao fechar pelo X, retorna ao menu mantendo o Player 1 logado.
        addWindowListener(new java.awt.event.WindowAdapter() { @Override public void windowClosing(java.awt.event.WindowEvent e) { voltarAoMenu(); } });
    }

    // Preenche os nomes, scores e identifica o vencedor ou empate.
    private void carregarDados() {
        lblPlayer1.setText("PLAYER 1 - " + player1.getNome());
        lblScoreP1.setText("SCORE: " + scoreP1);

        lblPlayer2.setText("PLAYER 2 - " + player2.getNome());
        lblScoreP2.setText("SCORE: " + scoreP2);

        if (scoreP1 > scoreP2) {
            lblResultado.setText("VENCEDOR: " + player1.getNome());
        } else if (scoreP2 > scoreP1) {
            lblResultado.setText("VENCEDOR: " + player2.getNome());
        } else {
            lblResultado.setText("EMPATE!");
        }
    }

    // Inicia uma revanche usando os mesmos dois jogadores.
    private void revanche() {
        new Jogo(player1, player2).setVisible(true);
        dispose();
    }

    // Volta ao Menu usando o Player 1 como usuário principal da sessão.
    private void voltarAoMenu() {
        new Menu(player1).setVisible(true);
        dispose();
    }

    // Cria e organiza os componentes visuais da tela de resumo Multiplayer.
    private void initComponents() {

        lblTitulo
                = new javax.swing.JLabel();

        lblPlayer1
                = new javax.swing.JLabel();

        lblScoreP1
                = new javax.swing.JLabel();

        lblPlayer2
                = new javax.swing.JLabel();

        lblScoreP2
                = new javax.swing.JLabel();

        lblResultado
                = new javax.swing.JLabel();

        btnRevanche
                = new javax.swing.JButton();

        btnMenu
                = new javax.swing.JButton();

        // Configura título, cores e fontes usadas para diferenciar os dois jogadores.
        lblTitulo.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 32 ) );

        lblTitulo.setText( "RESUMO MULTIPLAYER" );

        lblPlayer1.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 22 ) );

        lblPlayer1.setForeground( new java.awt.Color( 220, 40, 40 ) );

        lblScoreP1.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 20 ) );

        lblPlayer2.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 22 ) );

        lblPlayer2.setForeground( new java.awt.Color( 80, 200, 100 ) );

        lblScoreP2.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 20 ) );

        lblResultado.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 26 ) );

        btnRevanche.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 18 ) );

        btnRevanche.setText( "REVANCHE" );

        btnRevanche.addActionListener( e -> revanche() );

        btnMenu.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 18 ) );

        btnMenu.setText( "VOLTAR AO MENU" );

        btnMenu.addActionListener( e -> voltarAoMenu() );

        javax.swing.GroupLayout layout
                = new javax.swing.GroupLayout( getContentPane() );

        getContentPane().setLayout( layout );

        layout.setHorizontalGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.CENTER ) .addComponent( lblTitulo ) .addGroup( layout.createSequentialGroup() .addGap( 40 ) .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.CENTER ) .addComponent( lblPlayer1 ) .addComponent( lblScoreP1 ) ) .addGap( 80 ) .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.CENTER ) .addComponent( lblPlayer2 ) .addComponent( lblScoreP2 ) ) .addGap( 40 ) ) .addComponent( lblResultado ) .addGroup( layout.createSequentialGroup() .addComponent( btnMenu, 190, 190, 190 ) .addGap( 20 ) .addComponent( btnRevanche, 160, 160, 160 ) ) );

        layout.setVerticalGroup( layout.createSequentialGroup() .addGap( 25 ) .addComponent( lblTitulo ) .addGap( 35 ) .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.BASELINE ) .addComponent( lblPlayer1 ) .addComponent( lblPlayer2 ) ) .addGap( 15 ) .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.BASELINE ) .addComponent( lblScoreP1 ) .addComponent( lblScoreP2 ) ) .addGap( 40 ) .addComponent( lblResultado ) .addGap( 40 ) .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.BASELINE ) .addComponent( btnMenu, 45, 45, 45 ) .addComponent( btnRevanche, 45, 45, 45 ) ) .addGap( 30 ) );

        // Finaliza o layout e define um tamanho confortável para o resumo.
        pack();
        setSize(800, 600);
    }

    // Componentes da interface.
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnRevanche;

    private javax.swing.JLabel lblPlayer1;
    private javax.swing.JLabel lblPlayer2;

    private javax.swing.JLabel lblResultado;

    private javax.swing.JLabel lblScoreP1;
    private javax.swing.JLabel lblScoreP2;

    private javax.swing.JLabel lblTitulo;
}