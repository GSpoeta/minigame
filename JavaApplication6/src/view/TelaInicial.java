package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class TelaInicial extends JFrame {

    // Painel onde a animação inicial é desenhada.
    private final PainelAnimado painel;

    // Timer responsável por atualizar a animação e controlar o tempo da abertura.
    private final Timer timerAbertura;

    // Guarda quanto tempo a tela inicial já ficou aberta.
    private int tempoDecorrido = 0;

    // Cria e configura a tela inicial animada.
    public TelaInicial() {
        painel = new PainelAnimado();

        // Botão que permite pular a animação e ir direto para o Login.
        JButton btnPular = new JButton("PULAR");
        btnPular.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnPular.addActionListener(e -> abrirLogin());

        // Usa posicionamento manual para colocar o botão sobre o painel animado.
        painel.setLayout(null);
        btnPular.setBounds(650, 560, 110, 40);
        painel.add(btnPular);

        // Configura a janela principal da abertura.
        setContentPane(painel);
        setTitle("MINIGAME - Corrida de Carro");
        setSize(800, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Atualiza a animação a cada 30 ms.
        // Depois de 4,5 segundos, abre automaticamente a tela de Login.
        timerAbertura = new Timer(30, e -> {
            tempoDecorrido += 30;
            painel.atualizarAnimacao();

            if (tempoDecorrido >= 4500) {
                abrirLogin();
            }
        });

        timerAbertura.start();
    }

    // Para a animação, abre o Login e fecha a tela inicial.
    private void abrirLogin() {
        if (timerAbertura.isRunning()) timerAbertura.stop();

        new Login().setVisible(true);
        dispose();
    }

    // Painel interno responsável por desenhar e animar a apresentação do jogo.
    private static class PainelAnimado extends JPanel {

        // Começa com o carro fora da parte inferior da tela.
        private int carroY = 650;

        // Controla o movimento das faixas brancas da pista.
        private int movimentoFaixas = 0;

        // Controla o efeito piscante do texto "CARREGANDO...".
        private boolean mostrarTexto = true;
        private int contadorPiscar = 0;

        // Define a cor de fundo da tela inicial.
        public PainelAnimado() {
            setBackground(new Color(25, 25, 35));
        }

        // Atualiza posição do carro, faixas da pista e texto piscante.
        public void atualizarAnimacao() {
            if (carroY > 300) carroY -= 5;

            movimentoFaixas = (movimentoFaixas + 8) % 80;

            contadorPiscar++;

            if (contadorPiscar >= 15) {
                mostrarTexto = !mostrarTexto;
                contadorPiscar = 0;
            }

            repaint();
        }

        // Desenha todos os elementos da animação inicial.
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int largura = getWidth();

            // Desenha o asfalto central.
            g.setColor(new Color(50, 50, 55));
            g.fillRect(180, 0, 440, getHeight());

            // Desenha as bordas brancas da pista.
            g.setColor(Color.WHITE);
            g.fillRect(180, 0, 8, getHeight());
            g.fillRect(612, 0, 8, getHeight());

            // Desenha as faixas centrais em movimento.
            for (int y = -80 + movimentoFaixas; y < getHeight(); y += 80) {
                g.fillRect(largura / 2 - 4, y, 8, 45);
            }

            // Desenha o carro vermelho entrando pela parte inferior da tela.
            desenharCarro(g, largura / 2 - 28, carroY);

            // Título principal.
            g.setFont(new Font("Segoe UI", Font.BOLD, 48));
            g.setColor(Color.WHITE);
            g.drawString("MINIGAME", 270, 110);

            // Subtítulo.
            g.setFont(new Font("Segoe UI", Font.BOLD, 24));
            g.drawString("CORRIDA DE CARRO", 275, 155);

            // Texto piscante mostrado durante o carregamento.
            if (mostrarTexto) {
                g.setFont(new Font("Segoe UI", Font.BOLD, 18));
                g.drawString("CARREGANDO...", 325, 530);
            }
        }

        // Desenha o carro vermelho usado na animação da abertura.
        private void desenharCarro(Graphics g, int x, int y) {

            // Rodas.
            g.setColor(Color.BLACK);
            g.fillRect(x - 5, y + 15, 8, 25);
            g.fillRect(x + 53, y + 15, 8, 25);
            g.fillRect(x - 5, y + 55, 8, 25);
            g.fillRect(x + 53, y + 55, 8, 25);

            // Carroceria.
            g.setColor(Color.RED);
            g.fillRoundRect(x, y, 56, 90, 15, 15);

            // Vidro do carro.
            g.setColor(new Color(120, 210, 255));
            g.fillRoundRect(x + 8, y + 15, 40, 35, 10, 10);
        }
    }
}