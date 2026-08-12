package view;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import model.Usuario;
import model.dao.UsuarioDAO;

public class LoginPlayer2 extends javax.swing.JFrame {

    // Guarda o usuário que já está logado como Player 1.
    private Usuario usuarioPlayer1;

    // Abre a tela de login do segundo jogador e mantém o Player 1 identificado.
    public LoginPlayer2(Usuario usuarioPlayer1) {
        this.usuarioPlayer1 = usuarioPlayer1;
        initComponents();

        // Configura a janela e impede que o X feche o programa inteiro.
        setTitle("MINIGAME - Login Player 2");
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);

        // Se o usuário fechar pelo X, retorna ao menu do Player 1.
        addWindowListener(new java.awt.event.WindowAdapter() { @Override public void windowClosing(java.awt.event.WindowEvent e) { voltar(); } });
    }

    // Valida os dados do Player 2, consulta o MySQL e inicia o Multiplayer.
    private void entrar() {
        String nome = txtNome.getText().trim();
        String senha = new String(txtSenha.getPassword()).trim();

        // Impede login com campos vazios.
        if (nome.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha nome e senha.", "PLAYER 2", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // O mesmo usuário não pode controlar os dois jogadores.
        if (nome.equalsIgnoreCase(usuarioPlayer1.getNome())) {
            JOptionPane.showMessageDialog(this, "O Player 2 precisa usar outro usuário.", "PLAYER 2", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Procura o segundo jogador no banco usando nome e senha.
            UsuarioDAO dao = new UsuarioDAO();
            Usuario usuarioPlayer2 = dao.login(nome, senha);

            // Interrompe a entrada caso os dados estejam incorretos.
            if (usuarioPlayer2 == null) {
                JOptionPane.showMessageDialog(this, "Usuário ou senha incorretos.", "PLAYER 2", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Login correto: envia os dois usuários para o jogo Multiplayer.
            new Jogo(usuarioPlayer1, usuarioPlayer2).setVisible(true);
            dispose();

        } catch (SQLException e) {
            // Exibe falhas de conexão ou consulta ao banco de dados.
            JOptionPane.showMessageDialog(this, "Erro ao conectar ao banco:\n" + e.getMessage(), "ERRO", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Cancela o login do Player 2 e retorna ao menu mantendo o Player 1 logado.
    private void voltar() {
        new Menu(usuarioPlayer1).setVisible(true);
        dispose();
    }

    private void initComponents() {

        lblTitulo =
                new javax.swing.JLabel();

        lblPlayer1 =
                new javax.swing.JLabel();

        lblNome =
                new javax.swing.JLabel();

        lblSenha =
                new javax.swing.JLabel();

        txtNome =
                new javax.swing.JTextField();

        txtSenha =
                new javax.swing.JPasswordField();

        btnEntrar =
                new javax.swing.JButton();

        btnVoltar =
                new javax.swing.JButton();

        lblTitulo.setFont( new java.awt.Font( "Segoe UI", 1, 30 ) );

        lblTitulo.setText( "LOGIN PLAYER 2" );

        lblPlayer1.setFont( new java.awt.Font( "Segoe UI", 1, 16 ) );

        lblPlayer1.setText( "PLAYER 1: " + usuarioPlayer1.getNome() );

        lblNome.setFont( new java.awt.Font( "Segoe UI", 0, 18 ) );

        lblNome.setText( "NOME:" );

        lblSenha.setFont( new java.awt.Font( "Segoe UI", 0, 18 ) );

        lblSenha.setText( "SENHA:" );

        btnEntrar.setFont( new java.awt.Font( "Segoe UI", 1, 18 ) );

        btnEntrar.setText( "ENTRAR" );

        btnEntrar.addActionListener( e -> entrar() );

        btnVoltar.setFont( new java.awt.Font( "Segoe UI", 1, 18 ) );

        btnVoltar.setText( "VOLTAR" );

        btnVoltar.addActionListener( e -> voltar() );

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout( getContentPane() );

        getContentPane().setLayout( layout );

        layout.setHorizontalGroup(

                layout.createParallelGroup( javax.swing.GroupLayout.Alignment.CENTER )

                .addComponent( lblTitulo )

                .addComponent( lblPlayer1 )

                .addGroup( layout.createSequentialGroup()

                        .addGap( 35 )

                        .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.TRAILING ) .addComponent( lblNome ) .addComponent( lblSenha ) )

                        .addGap( 15 )

                        .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING ) .addComponent( txtNome, 220, 220, 220 ) .addComponent( txtSenha, 220, 220, 220 ) )

                        .addGap( 35 )
                )

                .addGroup( layout.createSequentialGroup()

                        .addComponent( btnVoltar, 130, 130, 130 )

                        .addGap( 20 )

                        .addComponent( btnEntrar, 130, 130, 130 )
                )
        );

        layout.setVerticalGroup(

                layout.createSequentialGroup()

                .addGap( 25 )

                .addComponent( lblTitulo )

                .addGap( 10 )

                .addComponent( lblPlayer1 )

                .addGap( 30 )

                .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.BASELINE )

                        .addComponent( lblNome )

                        .addComponent( txtNome, 35, 35, 35 )
                )

                .addGap( 15 )

                .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.BASELINE )

                        .addComponent( lblSenha )

                        .addComponent( txtSenha, 35, 35, 35 )
                )

                .addGap( 30 )

                .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.BASELINE )

                        .addComponent( btnVoltar, 45, 45, 45 )

                        .addComponent( btnEntrar, 45, 45, 45 )
                )
                .addGap( 25 )
        );
        pack();
    }

    private javax.swing.JButton btnEntrar;
    private javax.swing.JButton btnVoltar;
    private javax.swing.JLabel lblNome;
    private javax.swing.JLabel lblPlayer1;
    private javax.swing.JLabel lblSenha;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTextField txtNome;
    private javax.swing.JPasswordField txtSenha;
}
