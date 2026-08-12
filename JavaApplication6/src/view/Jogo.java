package view;

import model.Usuario;
public class Jogo extends javax.swing.JFrame {

    private Usuario usuarioPlayer1;
    private Usuario usuarioPlayer2;
    private PistaPanel pista;
    private boolean multiplayer;

// Construtor usado para iniciar uma partida Single Player.
public Jogo(Usuario usuario) {
    this(usuario, null, false);
}

// Construtor que permite informar manualmente se a partida será Multiplayer.
public Jogo(Usuario usuario, boolean multiplayer) {
    this(usuario, null, multiplayer);
}

// Construtor usado no Multiplayer, recebendo os dois jogadores.
public Jogo(Usuario usuarioPlayer1, Usuario usuarioPlayer2) {
    this(usuarioPlayer1, usuarioPlayer2, true);
}

// Construtor principal. Os outros construtores encaminham os dados para este.
private Jogo(Usuario usuarioPlayer1, Usuario usuarioPlayer2, boolean multiplayer) {
    initComponents();

    // Guarda os jogadores e o modo atual da partida.
    this.usuarioPlayer1 = usuarioPlayer1;
    this.usuarioPlayer2 = usuarioPlayer2;
    this.multiplayer = multiplayer;

    // Cria a pista e envia os jogadores e o modo de jogo para o PistaPanel.
    pista = new PistaPanel(lblScore, usuarioPlayer1, usuarioPlayer2, multiplayer);

    // Coloca a pista no painel principal da janela.
    painelPista.setLayout(new java.awt.BorderLayout());
    painelPista.add(pista, java.awt.BorderLayout.CENTER);

    // Define o título de acordo com o modo selecionado.
    if (multiplayer && usuarioPlayer2 != null) {
        setTitle("MINIGAME - MULTIPLAYER - " + usuarioPlayer1.getNome() + " X " + usuarioPlayer2.getNome());
    } else {
        setTitle("MINIGAME - SINGLE PLAYER");
    }

    // Configura tamanho, redimensionamento, fechamento e posição da janela.
    setResizable(false);
    setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
    setSize(1000, 850);
    setLocationRelativeTo(null);
}
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblScore = new javax.swing.JLabel();
        btnVoltar = new javax.swing.JButton();
        painelPista = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblScore.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblScore.setText("SCORE: 0");

        btnVoltar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnVoltar.setText("VOLTAR");
        btnVoltar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVoltarActionPerformed(evt);
            }
        });

        painelPista.setPreferredSize(new java.awt.Dimension(776, 650));

        javax.swing.GroupLayout painelPistaLayout = new javax.swing.GroupLayout(painelPista);
        painelPista.setLayout(painelPistaLayout);
        painelPistaLayout.setHorizontalGroup(
            painelPistaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        painelPistaLayout.setVerticalGroup(
            painelPistaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 826, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(lblScore, javax.swing.GroupLayout.DEFAULT_SIZE, 759, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(btnVoltar)
                .addGap(17, 17, 17))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(painelPista, javax.swing.GroupLayout.DEFAULT_SIZE, 910, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnVoltar)
                    .addComponent(lblScore, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(painelPista, javax.swing.GroupLayout.DEFAULT_SIZE, 826, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
    private void btnVoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVoltarActionPerformed
        if (pista != null) {
            pista.encerrarPeloBotaoVoltar();
        }
    }//GEN-LAST:event_btnVoltarActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnVoltar;
    private javax.swing.JLabel lblScore;
    private javax.swing.JPanel painelPista;
    // End of variables declaration//GEN-END:variables
}
