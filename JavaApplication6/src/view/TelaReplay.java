package view;

import game.EstatisticasPartida;
import model.Usuario;

public class TelaReplay extends javax.swing.JFrame {

    // Usuário que participou da partida.
    private final Usuario usuarioLogado;

    // Estatísticas completas da partida encerrada.
    private final EstatisticasPartida estatisticas;

    // Cria a tela de resumo recebendo o jogador e seus dados da partida.
    public TelaReplay(Usuario usuarioLogado, EstatisticasPartida estatisticas) {
        this.usuarioLogado = usuarioLogado;
        this.estatisticas = estatisticas;

        initComponents();
        carregarDados();

        // Configura a janela de resumo.
        setTitle("MINIGAME - Resumo da Partida");
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);

        // Ao clicar no X, retorna ao Menu em vez de encerrar o programa.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                voltarAoMenu();
            }
        });
    }

    // Preenche a tela com todas as estatísticas registradas na partida.
    private void carregarDados() {
        lblJogador.setText("JOGADOR: " + usuarioLogado.getNome());
        lblScore.setText("SCORE: " + estatisticas.getScore());
        lblTempo.setText("TEMPO JOGADO: " + estatisticas.getTempoFormatado());
        lblUltrapassagens.setText("CARROS ULTRAPASSADOS: " + estatisticas.getCarrosUltrapassados());
        lblCaixas.setText("CAIXAS COLETADAS: " + estatisticas.getCaixasColetadas());
        lblBonus.setText("BÔNUS COLETADOS: " + estatisticas.getBonusColetados());
        lblVelocidade.setText("MAIOR VELOCIDADE: " + estatisticas.getMaiorVelocidade());
        lblMotivo.setText("MOTIVO DO FIM: " + estatisticas.getMotivoFim());
    }

    // Cria e organiza os componentes visuais da tela.
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblJogador = new javax.swing.JLabel();
        lblScore = new javax.swing.JLabel();
        lblTempo = new javax.swing.JLabel();
        lblUltrapassagens = new javax.swing.JLabel();
        lblCaixas = new javax.swing.JLabel();
        lblBonus = new javax.swing.JLabel();
        lblVelocidade = new javax.swing.JLabel();
        lblMotivo = new javax.swing.JLabel();
        btnReiniciar = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();

        // Título principal.
        lblTitulo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 32));
        lblTitulo.setText("RESUMO DA PARTIDA");

        // Fonte usada nas informações e botões.
        java.awt.Font fonte = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18);

        lblJogador.setFont(fonte);
        lblScore.setFont(fonte);
        lblTempo.setFont(fonte);
        lblUltrapassagens.setFont(fonte);
        lblCaixas.setFont(fonte);
        lblBonus.setFont(fonte);
        lblVelocidade.setFont(fonte);
        lblMotivo.setFont(fonte);

        // Reinicia uma nova partida com o mesmo jogador.
        btnReiniciar.setFont(fonte);
        btnReiniciar.setText("REINICIAR");
        btnReiniciar.addActionListener(e -> reiniciarPartida());

        // Retorna ao Menu mantendo o usuário logado.
        btnMenu.setFont(fonte);
        btnMenu.setText("VOLTAR AO MENU");
        btnMenu.addActionListener(e -> voltarAoMenu());

        // Organiza horizontalmente todos os componentes.
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addGroup(
                    layout.createSequentialGroup()
                        .addGap(45)
                        .addGroup(
                            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblTitulo)
                                .addComponent(lblJogador)
                                .addComponent(lblScore)
                                .addComponent(lblTempo)
                                .addComponent(lblUltrapassagens)
                                .addComponent(lblCaixas)
                                .addComponent(lblBonus)
                                .addComponent(lblVelocidade)
                                .addComponent(lblMotivo)
                                .addGroup(
                                    layout.createSequentialGroup()
                                        .addComponent(btnReiniciar)
                                        .addGap(20)
                                        .addComponent(btnMenu)
                                )
                        )
                        .addGap(45)
                )
        );

        // Organiza verticalmente os dados do resumo.
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(25)
                .addComponent(lblTitulo)
                .addGap(25)
                .addComponent(lblJogador)
                .addGap(12)
                .addComponent(lblScore)
                .addGap(12)
                .addComponent(lblTempo)
                .addGap(12)
                .addComponent(lblUltrapassagens)
                .addGap(12)
                .addComponent(lblCaixas)
                .addGap(12)
                .addComponent(lblBonus)
                .addGap(12)
                .addComponent(lblVelocidade)
                .addGap(12)
                .addComponent(lblMotivo)
                .addGap(30)
                .addGroup(
                    layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnReiniciar)
                        .addComponent(btnMenu)
                )
                .addGap(30)
        );

        pack();
        setSize(760, 620);
    }

    // Inicia uma nova partida Single Player com o mesmo usuário.
    private void reiniciarPartida() {
        new Jogo(usuarioLogado).setVisible(true);
        dispose();
    }

    // Retorna ao Menu sem deslogar o jogador.
    private void voltarAoMenu() {
        new Menu(usuarioLogado).setVisible(true);
        dispose();
    }

    // Componentes da interface.
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnReiniciar;
    private javax.swing.JLabel lblBonus;
    private javax.swing.JLabel lblCaixas;
    private javax.swing.JLabel lblJogador;
    private javax.swing.JLabel lblMotivo;
    private javax.swing.JLabel lblScore;
    private javax.swing.JLabel lblTempo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUltrapassagens;
    private javax.swing.JLabel lblVelocidade;
}