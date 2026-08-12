package view;

import java.awt.Color;
import java.awt.Graphics;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLayeredPane;
import model.Usuario;
import model.dao.UsuarioDAO;

public class Menu extends javax.swing.JFrame {

    // Guarda o usuário principal que fez login e permanece conectado no menu.
    private Usuario usuarioLogado;

    // Modo secreto: 0 = jogo normal | 1 = teste limitado a 50 | 2 = jogadores imortais.
    private static int modoEspecial = 0;

    // Pequeno botão circular usado para alternar os modos secretos.
    private JButton btnModoEspecial;

    // Recebe o jogador logado, configura a janela e carrega suas informações.
    public Menu(Usuario usuario) {
        initComponents();

        usuarioLogado = usuario;

        setTitle("MINIGAME - Menu");
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJogador.setText("JOGADOR: " + usuarioLogado.getNome());
        lblMelhorScore.setText("MELHOR SCORE: " + usuarioLogado.getMelhorScore());
        lblUltimosJogadores.setText("Carregando...");

        carregarTop3();
        criarBotaoModoEspecial();
    }

    // Permite que o PistaPanel consulte qual modo especial está ativo.
    public static int getModoEspecial() {
        return modoEspecial;
    }
    
    // Cria o botão circular secreto no canto superior do menu.
    // Preto = normal, azul = teste de 50 ultrapassagens e verde = imortal.
    private void criarBotaoModoEspecial() {
        btnModoEspecial = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(corModoAtual());
                g.fillOval(2, 2, getWidth() - 4, getHeight() - 4);

                g.setColor(new Color(60, 60, 60));
                g.drawOval(2, 2, getWidth() - 5, getHeight() - 5);
            }
        };
        btnModoEspecial.setOpaque(false);
        btnModoEspecial.setContentAreaFilled(false);
        btnModoEspecial.setBorderPainted(false);
        btnModoEspecial.setFocusPainted(false);
        btnModoEspecial.setToolTipText(textoModoAtual());
        btnModoEspecial.addActionListener(e -> alternarModoEspecial());

        getLayeredPane().add( btnModoEspecial, JLayeredPane.PALETTE_LAYER );

        btnModoEspecial.setBounds( getWidth() - 34, 9, 16, 16 );
    }
    // Alterna ciclicamente entre normal, teste e imortal, atualizando cor e dica.
    private void alternarModoEspecial() {
        modoEspecial++;

        if (modoEspecial > 2) {
            modoEspecial = 0;
        }

        btnModoEspecial.setToolTipText(textoModoAtual());
        btnModoEspecial.repaint();
    }
    // Retorna a cor correspondente ao modo especial atualmente selecionado.
    private Color corModoAtual() {
        switch (modoEspecial) {
            case 1:
                return new Color(30, 110, 255);

            case 2:
                return new Color(35, 190, 80);

            default:
                return Color.BLACK;
        }
    }
    // Retorna o texto mostrado ao passar o mouse sobre o botão secreto.
    private String textoModoAtual() {
        switch (modoEspecial) {
            case 1:
                return "Modo teste: limite de 50 ultrapassagens";

            case 2:
                return "Modo imortal";

            default:
                return "Modo normal";
        }
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton2 = new javax.swing.JButton();
        MINIGAME = new javax.swing.JLabel();
        lblJogador = new javax.swing.JLabel();
        lblMelhorScore = new javax.swing.JLabel();
        lblUltimosJogadores = new javax.swing.JLabel();
        btnSair = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

        jButton2.setText("jButton2");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        MINIGAME.setFont(new java.awt.Font("Segoe UI", 2, 48)); // NOI18N
        MINIGAME.setForeground(new java.awt.Color(136, 231, 136));
        MINIGAME.setText("MINIGAME");

        lblJogador.setFont(new java.awt.Font("Segoe UI", 2, 24)); // NOI18N
        lblJogador.setForeground(new java.awt.Color(0, 166, 255));
        lblJogador.setText("JOGADOR: ...");

        lblMelhorScore.setFont(new java.awt.Font("Segoe UI", 2, 24)); // NOI18N
        lblMelhorScore.setForeground(new java.awt.Color(127, 0, 255));
        lblMelhorScore.setText("MELHOR SCORE: 0");

        lblUltimosJogadores.setFont(new java.awt.Font("Segoe UI", 2, 24)); // NOI18N
        lblUltimosJogadores.setForeground(new java.awt.Color(0, 166, 255));
        lblUltimosJogadores.setText("Carregando...");
        lblUltimosJogadores.setToolTipText("");

        btnSair.setFont(new java.awt.Font("Segoe UI", 2, 36)); // NOI18N
        btnSair.setText("SAIR");
        btnSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSairActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 2, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(127, 0, 255));
        jLabel2.setText("MELHORES 3 JOGADORES:");

        jButton1.setFont(new java.awt.Font("Segoe UI", 2, 24)); // NOI18N
        jButton1.setText("SINGLE PLAYER");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton3.setFont(new java.awt.Font("Segoe UI", 2, 24)); // NOI18N
        jButton3.setText("MULTIPLAYER");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblUltimosJogadores, javax.swing.GroupLayout.PREFERRED_SIZE, 462, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addGap(36, 36, 36)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblMelhorScore)
                                .addComponent(lblJogador)
                                .addComponent(jLabel2)
                                .addGroup(layout.createSequentialGroup()
                                    .addGap(32, 32, 32)
                                    .addComponent(btnSair)
                                    .addGap(128, 128, 128)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                        .addGroup(layout.createSequentialGroup()
                            .addGap(147, 147, 147)
                            .addComponent(MINIGAME, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(46, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(MINIGAME)
                .addGap(18, 18, 18)
                .addComponent(lblJogador)
                .addGap(18, 18, 18)
                .addComponent(lblMelhorScore)
                .addGap(30, 30, 30)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblUltimosJogadores, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(64, 64, 64))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, Short.MAX_VALUE)
                        .addComponent(btnSair)
                        .addGap(97, 97, 97))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSairActionPerformed
        new Login().setVisible(true);
    dispose();    }//GEN-LAST:event_btnSairActionPerformed
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        new LoginPlayer2( usuarioLogado  ).setVisible(true);
    dispose();    }//GEN-LAST:event_jButton3ActionPerformed
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
   new Jogo(usuarioLogado, false).setVisible(true);    }//GEN-LAST:event_jButton1ActionPerformed
    // Consulta o MySQL e mostra no menu os três jogadores com maior pontuação.
    private void carregarTop3() {
        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            List<Usuario> jogadores = usuarioDAO.buscarTop3Jogadores();

            String texto = "";
            int posicao = 1;

            // Monta uma linha com posição, nome, melhor score e data do recorde.
            for (Usuario jogador : jogadores) {
                texto += posicao + ". " + jogador.getNome() + " - " + jogador.getMelhorScore()
                        + " pontos - " + jogador.getDataMelhorScore() + "";
                posicao++;
            }

            // Mensagem alternativa caso ainda não existam jogadores no ranking.
            if (jogadores.isEmpty()) {
                texto = "Nenhum jogador cadastrado.";
            }

            // Usa HTML para permitir várias linhas dentro do JLabel.
            lblUltimosJogadores.setText("<html>" + texto.replace(" ", "<br>") + "</html>");

        } catch (SQLException e) {
            // Informa no menu quando houver falha ao consultar o banco.
            lblUltimosJogadores.setText("Erro ao carregar jogadores.");
            e.printStackTrace();
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel MINIGAME;
    private javax.swing.JButton btnSair;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel lblJogador;
    private javax.swing.JLabel lblMelhorScore;
    private javax.swing.JLabel lblUltimosJogadores;
    // End of variables declaration//GEN-END:variables
}
