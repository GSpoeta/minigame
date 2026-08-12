package view;

// IMPORTAÇÕES
// Importa as classes usadas na interface gráfica, desenho 2D, timers, teclado, banco de dados e modelos do jogo.
// Essas dependências permitem desenhar a pista, controlar eventos e salvar estatísticas das partidas.
import game.EstatisticasPartida;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractAction;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import model.Usuario;
import model.dao.PartidaDAO;
public class PistaPanel extends JPanel {

    // OBJETOS PRINCIPAIS
    // Mantém as referências dos jogadores, do texto de score, do gerador aleatório e das estatísticas.
    // Esses objetos são compartilhados por vários sistemas durante toda a partida.
    private final JLabel lblScore;
    private final Usuario player1;
    private final Usuario player2;
    private final boolean multiplayer;
    private final Random random = new Random();
    private final EstatisticasPartida estatisticasP1 = new EstatisticasPartida();
    private final EstatisticasPartida estatisticasP2 = new EstatisticasPartida();

    // CONSTANTES DO JOGO
    // Define medidas fixas dos carros e caixas, além dos marcos em que a polícia pode aparecer.
    // Centralizar esses valores facilita futuros ajustes sem alterar vários métodos.
    private final int larguraCarro = 55;
    private final int alturaCarro = 90;
    private final int larguraCaixa = 52;
    private final int alturaCaixa = 52;
    private final int[] marcosPolicia = {80, 150, 245, 380, 440};

    // CONFIGURAÇÃO DA PISTA
    // Controla quantidade de faixas, deslocamento visual da pista/cenário e velocidade atual.
    // A quantidade de faixas muda conforme o modo Single Player ou Multiplayer.
    private int quantidadeFaixas;
    private int movimentoPista = 0;
    private int movimentoCenario = 0;
    private int velocidade = 6;

    // PLAYER 1 - VERMELHO / SETAS
    // Armazena posição, faixa, score, vida extra e estado do Player 1.
    // No jogo normal ele usa o carro vermelho e é controlado pelas setas.
    private int p1X;
    private int p1Y;
    private int p1Faixa;
    private int p1PosicaoVertical = 25;
    private int scoreP1 = 0;
    private boolean p1Vivo = true;
    private boolean p1VidaExtra = false;

    // PLAYER 2 - VERDE CLARO / WASD
    // Armazena posição, faixa, score, vida extra e estado do Player 2.
    // Só é usado no Multiplayer e controla o carro verde-claro através de W, A, S e D.
    private int p2X;
    private int p2Y;
    private int p2Faixa;
    private int p2PosicaoVertical = 25;
    private int scoreP2 = 0;
    private boolean p2Vivo = true;
    private boolean p2VidaExtra = false;

    // INIMIGOS
    // Guarda posição, faixa e controle de pontuação de até quatro carros inimigos.
    // Cada inimigo registra separadamente se já contou ultrapassagem para P1 e P2.
    // INIMIGO 1
    private int inimigo1X;
    private int inimigo1Y = -120;
    private int faixaInimigo1;
    private boolean inimigo1ContouP1 = false;
    private boolean inimigo1ContouP2 = false;
    // INIMIGO 2
    private int inimigo2X;
    private int inimigo2Y = -480;
    private int faixaInimigo2;
    private boolean inimigo2ContouP1 = false;
    private boolean inimigo2ContouP2 = false;
    private boolean segundoInimigoAtivo = true;
    // INIMIGO 3
    private int inimigo3X;
    private int inimigo3Y = -760;
    private int faixaInimigo3;
    private boolean inimigo3ContouP1 = false;
    private boolean inimigo3ContouP2 = false;
    // INIMIGO 4
    private int inimigo4X;
    private int inimigo4Y = -1040;
    private int faixaInimigo4;
    private boolean inimigo4ContouP1 = false;
    private boolean inimigo4ContouP2 = false;

    // CAMINHÕES ESPECIAIS
    // Sempre aparecem em dupla, lado a lado e centralizados dentro de duas faixas.
    // Primeira aparição: faixas 1 e 2. Próxima: faixas 4 e 3. Depois alterna novamente.
    private boolean caminhaoAtivo = false;
    private boolean caminhao2Ativo = false;

    private int caminhaoX;
    private int caminhaoY = -340;
    private int caminhao2X;
    private int caminhao2Y = -340;

    private int faixaCaminhao1 = 0;
    private int faixaCaminhao2 = 1;

    private final int larguraCaminhao = 90;
    private final int alturaCaminhao = 300;

    private boolean caminhaoContouP1 = false;
    private boolean caminhaoContouP2 = false;
    private boolean caminhao2ContouP1 = false;
    private boolean caminhao2ContouP2 = false;

    // Alterna os pares: 1-2, depois 4-3, depois 1-2 novamente.
    private boolean duplaCaminhaoEsquerda = true;

    // Mantido conforme o código enviado; pode voltar para 90 quando terminar o teste.
    private int proximoMarcoCaminhao = 10;

    // SISTEMA DE REDUÇÃO DE INIMIGOS
    // Controla o bônus global que remove temporariamente um dos carros inimigos.
    // O sistema acompanha o progresso até completar as ultrapassagens necessárias para o inimigo voltar.
    private boolean bonusSemSegundoInimigoAtivo = false;
    private int progressoSemSegundoInimigo = 0;
    private int ultimaSomaScoresSemInimigo = 0;

    // SISTEMA DE CAIXAS
    // Controla se as caixas estão ativas, sua posição vertical e quais faixas ainda possuem caixa.
    // No Multiplayer registra separadamente se cada jogador já coletou uma caixa naquela rodada.
    private boolean caixasAtivas = false;
    private int caixaY = -70;
    private boolean[] caixaDisponivel;
    private boolean p1PegouCaixaRodada = false;
    private boolean p2PegouCaixaRodada = false;

    // BÔNUS GLOBAIS
    // Guarda efeitos que alteram a partida inteira, como câmera lenta.
    // Esses efeitos podem atingir os dois jogadores ao mesmo tempo no Multiplayer.
    private int cameraLentaSegundos = 0;

    // BÔNUS DO SINGLE PLAYER
    // Guarda bônus exclusivos do modo de um jogador.
    // Atualmente controla a troca temporária das setas para W, A, S e D.
    private int controlesWasdSegundos = 0;

    // EVENTOS ALEATÓRIOS
    // Controla obstáculos especiais que podem surgir durante a corrida.
    // Também guarda efeitos temporários provocados por eventos, como óleo e buraco.
    private boolean eventoAtivo = false;
    private int faixaEvento = -1;
    private int eventoY = -200;
    private int tempoSemEvento = 0;
    private int tipoEvento = 0;
    private int tempoOleo = 0;
    private int tempoBuraco = 0;

    // POLÍCIA
    // Guarda todos os dados necessários para a perseguição policial de P1 e P2.
    // A polícia copia a faixa do jogador com atraso de 0,5 segundo e pode bater em inimigos.

    // LÓGICA DA POLÍCIA
    // Ativa a polícia nos marcos definidos e acompanha a faixa do jogador com 500 ms de atraso.
    // Se a polícia colidir com um inimigo, o jogador perseguido recebe 10 ultrapassagens extras.
    private boolean policiaP1Ativa = false;
    private int policiaP1X;
    private int policiaP1Y;
    private int policiaP1Faixa;
    private int policiaP1FaixaAlvo;
    private long policiaP1TrocaEm = 0;
    private int indicePoliciaP1 = 0;
    // POLICIA PLAYER 2
    private boolean policiaP2Ativa = false;
    private int policiaP2X;
    private int policiaP2Y;
    private int policiaP2Faixa;
    private int policiaP2FaixaAlvo;
    private long policiaP2TrocaEm = 0;
    private int indicePoliciaP2 = 0;

    // HELICÓPTEROS
    // Controla quando cada helicóptero aparece, em qual faixa fica e o movimento usado na animação.
    // O helicóptero é apenas visual e não participa das colisões.
    private boolean helicopteroP1Ativo = false;
    private boolean helicopteroP2Ativo = false;
    private int janelaHelicopteroP1 = 0;
    private int janelaHelicopteroP2 = 0;
    private int helicopteroP1Faixa = 0;
    private int helicopteroP2Faixa = 0;
    private int movimentoHelicoptero = 0;

    // BIOMAS E TRANSIÇÕES
    // Define os tipos de cenário: estrada normal, túnel, ponte, terra e areia.
    // Também guarda o cenário atual, o próximo cenário e o progresso da transição visual.
    private static final int CENARIO_NORMAL = 0;
    private static final int CENARIO_TUNEL = 1;
    private static final int CENARIO_PONTE = 2;
    private static final int CENARIO_TERRA = 3;
    private static final int CENARIO_AREIA = 4;
    private int cenarioAtual = CENARIO_NORMAL;
    private int cenarioDestino = CENARIO_NORMAL;
    private boolean transicaoCenarioAtiva = false;
    private int transicaoCenarioY = 0;

    // CLIMA
    // Controla chuva e alternância entre dia e noite.
    // O deslocamento da chuva é atualizado continuamente para produzir a animação.
    private boolean noite = false;
    private boolean chovendo = false;
    private int deslocamentoChuva = 0;

    // ESTADOS DA PARTIDA
    // Armazena estados gerais como pausa, fim de jogo, mensagens já exibidas e pontuação salva.
    // Também lê os modos secretos de teste e imortalidade selecionados no Menu.
    private boolean jogoTerminado = false;
    private boolean pausado = false;
    private boolean mensagem110ExibidaP1 = false;
    private boolean mensagem110ExibidaP2 = false;
    private boolean mensagem220ExibidaP1 = false;
    private boolean mensagem220ExibidaP2 = false;
    private boolean mensagem500Exibida = false;
    private boolean pontuacaoSalva = false;
    private final boolean modoTeste50;
    private final boolean modoImortal;

    // TIMERS
    // Mantém os timers responsáveis pelo loop principal, duração de bônus e troca de clima.
    // Separar os timers permite pausar e retomar todos os sistemas de forma segura.
    private Timer timerJogo;
    private Timer timerBonus;
    private Timer timerClima;

    // CONSTRUTORES
    // Inicializa a partida, recebe os jogadores e define se a corrida é Single Player ou Multiplayer.
    // Também configura faixas iniciais, inimigos, caixas, timers, HUD e foco do teclado.
    public PistaPanel(JLabel lblScore, Usuario player1, Usuario player2, boolean multiplayer) {
        this.lblScore = lblScore;
        this.player1 = player1;
        this.player2 = player2;
        this.multiplayer = multiplayer;
        this.modoTeste50 = Menu.getModoEspecial() == 1;
        this.modoImortal = Menu.getModoEspecial() == 2;
        quantidadeFaixas = multiplayer ? 5 : 4;
        if (multiplayer) {
            p1Faixa = quantidadeFaixas - 1;
            p2Faixa = 0;
        } else {
            p1Faixa = 1;
            p2Vivo = false;
        }
        caixaDisponivel = new boolean[quantidadeFaixas];
        setFocusable(true);
        configurarTeclado();
        criarInimigosIniciais();
        iniciarTimerBonus();
        iniciarTimerClima();
        atualizarTextoScore();
        iniciarJogo();
    }

    public PistaPanel(JLabel lblScore, Usuario usuario) {
        this(lblScore, usuario, null, false);
    }

    public PistaPanel(JLabel lblScore, Usuario usuario, boolean multiplayer) {
        this(lblScore, usuario, null, multiplayer);
    }

    // CONTROLES DO TECLADO
    // Registra as teclas usando InputMap e ActionMap do Swing.
    // P1 utiliza setas; P2 utiliza WASD; ESC abre o menu de pausa.
    private void configurarTeclado() {
        registrarTecla("LEFT", "p1Esquerda", () -> { if (multiplayer || controlesWasdSegundos == 0) moverP1Esquerda(); });
        registrarTecla("RIGHT", "p1Direita", () -> { if (multiplayer || controlesWasdSegundos == 0) moverP1Direita(); });
        registrarTecla("UP", "p1Cima", () -> { if (multiplayer || controlesWasdSegundos == 0) moverP1Cima(); });
        registrarTecla("DOWN", "p1Baixo", () -> { if (multiplayer || controlesWasdSegundos == 0) moverP1Baixo(); });
        registrarTecla("pressed A", "p2Esquerda", () -> { if (multiplayer) moverP2Esquerda(); else if (controlesWasdSegundos > 0) moverP1Esquerda(); });
        registrarTecla("pressed D", "p2Direita", () -> { if (multiplayer) moverP2Direita(); else if (controlesWasdSegundos > 0) moverP1Direita(); });
        registrarTecla("pressed W", "p2Cima", () -> { if (multiplayer) moverP2Cima(); else if (controlesWasdSegundos > 0) moverP1Cima(); });
        registrarTecla("pressed S", "p2Baixo", () -> { if (multiplayer) moverP2Baixo(); else if (controlesWasdSegundos > 0) moverP1Baixo(); });
        registrarTecla("ESCAPE", "pausar", this::alternarPausa);
    }

    private void registrarTecla(String tecla, String nomeAcao, Runnable acao) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), nomeAcao);
        getActionMap().put(nomeAcao, new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { acao.run(); } });
    }

    // INICIALIZAÇÃO DOS TIMERS
    // Cria o timer principal de atualização, o timer de bônus e o timer de clima.
    // Também oferece métodos únicos para parar e reiniciar todos os timers.
    private void iniciarJogo() {
        timerJogo = new Timer(25, e -> atualizarJogo());
        timerJogo.start();
    }

    private void iniciarTimerBonus() {
        timerBonus = new Timer(1000, e -> { if (jogoTerminado || pausado) return; if (cameraLentaSegundos > 0) cameraLentaSegundos--; if (!multiplayer && controlesWasdSegundos > 0) controlesWasdSegundos--; if (tempoOleo > 0) tempoOleo--; if (tempoBuraco > 0) tempoBuraco--; atualizarTextoScore(); });
        timerBonus.start();
    }

    private void iniciarTimerClima() {
        timerClima = new Timer(25000, e -> { if (jogoTerminado || pausado) return; noite = random.nextBoolean(); chovendo = random.nextInt(100) < 45; atualizarTextoScore(); repaint(); });
        timerClima.start();
    }

    private void pararTimers() {
        if (timerJogo != null) timerJogo.stop();
        if (timerBonus != null) timerBonus.stop();
        if (timerClima != null) timerClima.stop();
    }

    private void iniciarTimers() {
        if (timerJogo != null) timerJogo.start();
        if (timerBonus != null) timerBonus.start();
        if (timerClima != null) timerClima.start();
    }

    // MENU DE PAUSA
    // Interrompe a partida e apresenta as opções Continuar, Reiniciar ou Voltar ao Menu.
    // Ao sair ou reiniciar, as pontuações são salvas antes da troca de tela.
    private void alternarPausa() {
        if (jogoTerminado || pausado) return;
        pausado = true;
        pararTimers();
        Object[] opcoes = {
            "CONTINUAR",
            "REINICIAR",
            "VOLTAR AO MENU"
        };
        int escolha = JOptionPane.showOptionDialog( this, "JOGO PAUSADO", "PAUSA", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0] );
        if (escolha == 1) {
            salvarPontuacoes();
            reiniciarJogo();
        } else if (escolha == 2) {
            salvarPontuacoes();
            voltarParaMenu();
        } else {
            pausado = false;
            iniciarTimers();
            requestFocusInWindow();
        }
    }

    // LOOP PRINCIPAL DO JOGO
    // Executado repetidamente pelo timer principal para atualizar todos os sistemas da corrida.
    // Move inimigos, caixas, cenário, polícia, helicópteros, clima, colisões e pontuação.
private void atualizarJogo() {
        if (jogoTerminado || pausado) return;
        atualizarVelocidade();
        atualizarPosicoes();
        atualizarTransicaoCenario();
        atualizarEventoAleatorio();
        verificarAparicaoPolicia();
        atualizarPolicias();
        atualizarHelicopteros();
        verificarAparicaoCaminhao();

        int velocidadeAtual = obterVelocidadeAtual();
        inimigo1Y += velocidadeAtual;
        if (inimigoAtivo(2)) inimigo2Y += velocidadeAtual;
        if (inimigoAtivo(3)) inimigo3Y += velocidadeAtual;
        if (inimigoAtivo(4)) inimigo4Y += velocidadeAtual;
        if (caminhaoAtivo) {
            caminhaoY += velocidadeAtual;
            caminhao2Y += velocidadeAtual;
            resolverBloqueioCaminhoes();
        }

        if (caixasAtivas) caixaY += velocidadeAtual;
        movimentoPista = (movimentoPista + velocidadeAtual) % 70;
        movimentoCenario = (movimentoCenario + velocidadeAtual) % 180;
        movimentoHelicoptero = (movimentoHelicoptero + 7) % 360;
        if (transicaoCenarioAtiva) {
            transicaoCenarioY += Math.max(4, velocidadeAtual * 2);
            if (transicaoCenarioY >= getHeight()) {
                cenarioAtual = cenarioDestino;
                transicaoCenarioAtiva = false;
                transicaoCenarioY = getHeight();
            }
        }
        if (chovendo) deslocamentoChuva = (deslocamentoChuva + velocidadeAtual + 8) % 40;
        verificarUltrapassagens();
        verificarRetornoSegundoInimigo();
        // Depois de 500 ultrapassagens não existem mais caixas de bônus.
        if (maiorScoreAtual() >= 500) {
            caixasAtivas = false;
        }
        verificarCaixas();
        verificarColisoes();
        verificarColisaoPolicias();
        verificarLimiteModoTeste();
        repaint();
    }

    // SELEÇÃO DO BIOMA
    // Escolhe automaticamente o cenário de acordo com o maior score atual.
    // Os intervalos controlam túnel, ponte, terra e areia, enquanto os demais usam estrada normal.
    private int tipoCenarioDesejado() {
        int score = maiorScoreAtual();
        if (score >= 50 && score < 80) return CENARIO_TUNEL;
        if (score >= 130 && score < 160) return CENARIO_PONTE;
        if (score >= 370 && score < 430) return CENARIO_PONTE;
        if (score >= 430 && score < 450) return CENARIO_TERRA;
        if (score >= 450 && score < 500) return CENARIO_TUNEL;
        if (score >= 500) return CENARIO_AREIA;
        return CENARIO_NORMAL;
    }

    private void atualizarTransicaoCenario() {
        int desejado = tipoCenarioDesejado();
        if (!transicaoCenarioAtiva && desejado != cenarioAtual) {
            cenarioDestino = desejado;
            transicaoCenarioAtiva = true;
            transicaoCenarioY = 0;
        } else if (transicaoCenarioAtiva && desejado != cenarioDestino) {
            cenarioAtual = cenarioDestino;
            cenarioDestino = desejado;
            transicaoCenarioY = 0;
        }
    }

    // DIFICULDADE E QUANTIDADE DE INIMIGOS
    // Define quantos carros inimigos ficam ativos conforme score e modo de jogo.
    // Antes de 500: Single 2 e Multi 3; depois de 500: Single 3 e Multi 4.
    private int quantidadeInimigosBase() {
        if (maiorScoreAtual() >= 500) return multiplayer ? 4 : 3;
        return multiplayer ? 3 : 2;
    }

    private int quantidadeInimigosAtivos() {
        if (eventoAtivo) return 1;
        int qtd = quantidadeInimigosBase();
        if (bonusSemSegundoInimigoAtivo) qtd--;
        return Math.max(1, qtd);
    }

    private boolean inimigoAtivo(int numero) {
        if (numero == 1) return true;

        // Enquanto os caminhões estiverem passando, um carro azul sai da pista.
        if (numero == 2 && (caminhaoAtivo || caminhao2Ativo)) return false;

        if (numero == 2) return quantidadeInimigosAtivos() >= 2;
        if (numero == 3) return quantidadeInimigosAtivos() >= 3;
        if (numero == 4) return quantidadeInimigosAtivos() >= 4;
        return false;
    }

    private int maiorScoreAtual() {
        return multiplayer ? Math.max(scoreP1, scoreP2) : scoreP1;
    }

    private int somaScores() {
        return scoreP1 + scoreP2;
    }

    // CONTROLE DE VELOCIDADE
    // Escolhe a velocidade base conforme o score e aplica a redução geral de 25%.
    // Bônus e eventos podem reduzir ainda mais a velocidade efetiva temporariamente.
    private void atualizarVelocidade() {
        int scoreBase = maiorScoreAtual();
        if (scoreBase < 3) velocidade = 8;
        else if (scoreBase < 10) velocidade = 20;
        else if (scoreBase < 15) velocidade = 23;
        else if (scoreBase < 20) velocidade = 27;
        else if (scoreBase < 30) velocidade = 30;
        else if (scoreBase < 50) velocidade = 35;
        else if (scoreBase < 100) velocidade = 40;
        else velocidade = 50;
        velocidade = Math.max(1, velocidade * 3 / 4);
        estatisticasP1.registrarVelocidade(velocidade);
        if (multiplayer) {
            estatisticasP2.registrarVelocidade(velocidade);
        }
    }

        private int obterVelocidadeAtual() {
        int velocidadeAtual = velocidade;
        if (cameraLentaSegundos > 0) {
            velocidadeAtual = Math.max(3, velocidadeAtual / 2);
        }
        if (tempoBuraco > 0) {
            velocidadeAtual = Math.max(3, velocidadeAtual / 2);
        }
        return velocidadeAtual;
    }
    // POLICIA
    private void verificarAparicaoPolicia() {
        if (p1Vivo && !policiaP1Ativa && indicePoliciaP1 < marcosPolicia.length && scoreP1 >= marcosPolicia[indicePoliciaP1]) {
            ativarPolicia(1);
        }
        if (multiplayer && p2Vivo && !policiaP2Ativa && indicePoliciaP2 < marcosPolicia.length && scoreP2 >= marcosPolicia[indicePoliciaP2]) {
            ativarPolicia(2);
        }
    }

    private void ativarPolicia(int jogador) {
        if (jogador == 1) {
            p1PosicaoVertical = Math.max(p1PosicaoVertical, 135);
            atualizarPosicoes();
            policiaP1Ativa = true;
            policiaP1Faixa = p1Faixa;
            policiaP1FaixaAlvo = p1Faixa;
            policiaP1TrocaEm = 0;
        } else {
            p2PosicaoVertical = Math.max(p2PosicaoVertical, 135);
            atualizarPosicoes();
            policiaP2Ativa = true;
            policiaP2Faixa = p2Faixa;
            policiaP2FaixaAlvo = p2Faixa;
            policiaP2TrocaEm = 0;
        }
    }

    private void atualizarPolicias() {
        long agora = System.currentTimeMillis();
        if (policiaP1Ativa && p1Vivo) {
            if (p1Faixa != policiaP1FaixaAlvo) {
                policiaP1FaixaAlvo = p1Faixa;
                policiaP1TrocaEm = agora + 500;
            }
            if (policiaP1Faixa != policiaP1FaixaAlvo && agora >= policiaP1TrocaEm) {
                policiaP1Faixa = policiaP1FaixaAlvo;
            }
            policiaP1X = calcularXFaixa(policiaP1Faixa, larguraCarro);
            policiaP1Y = Math.min(getHeight() - alturaCarro - 5, p1Y + alturaCarro + 8);
        } else if (!p1Vivo) {
            policiaP1Ativa = false;
        }
        if (multiplayer && policiaP2Ativa && p2Vivo) {
            if (p2Faixa != policiaP2FaixaAlvo) {
                policiaP2FaixaAlvo = p2Faixa;
                policiaP2TrocaEm = agora + 500;
            }
            if (policiaP2Faixa != policiaP2FaixaAlvo && agora >= policiaP2TrocaEm) {
                policiaP2Faixa = policiaP2FaixaAlvo;
            }
            policiaP2X = calcularXFaixa(policiaP2Faixa, larguraCarro);
            policiaP2Y = Math.min(getHeight() - alturaCarro - 5, p2Y + alturaCarro + 8);
        } else if (multiplayer && !p2Vivo) {
            policiaP2Ativa = false;
        }
    }

    private Rectangle criarRetanguloPolicia(int x, int y) {
        return new Rectangle(x + 6, y + 5, larguraCarro - 12, alturaCarro - 10);
    }

private void verificarColisaoPolicias() {
        if (policiaP1Ativa) {
            Rectangle policia = criarRetanguloPolicia(policiaP1X, policiaP1Y);
            int atingido = inimigoAtingidoPor(policia);
            if (atingido > 0) {
                policiaBateu(1, atingido);
                return;
            }
        }
        if (multiplayer && policiaP2Ativa) {
            Rectangle policia = criarRetanguloPolicia(policiaP2X, policiaP2Y);
            int atingido = inimigoAtingidoPor(policia);
            if (atingido > 0) policiaBateu(2, atingido);
        }
    }

    private int inimigoAtingidoPor(Rectangle objeto) {
        if (objeto.intersects(criarRetanguloInimigo(inimigo1X, inimigo1Y))) return 1;
        if (inimigoAtivo(2) && objeto.intersects(criarRetanguloInimigo(inimigo2X, inimigo2Y))) return 2;
        if (inimigoAtivo(3) && objeto.intersects(criarRetanguloInimigo(inimigo3X, inimigo3Y))) return 3;
        if (inimigoAtivo(4) && objeto.intersects(criarRetanguloInimigo(inimigo4X, inimigo4Y))) return 4;
        return 0;
    }

private void policiaBateu(int jogador, int inimigo) {
        if (jogador == 1) {
            policiaP1Ativa = false;
            indicePoliciaP1++;
            scoreP1 += 10;
            for (int i = 0; i < 10; i++) estatisticasP1.registrarUltrapassagem();
        } else {
            policiaP2Ativa = false;
            indicePoliciaP2++;
            scoreP2 += 10;
            for (int i = 0; i < 10; i++) estatisticasP2.registrarUltrapassagem();
        }
        if (inimigo == 1) reposicionarInimigo1();
        else if (inimigo == 2) reposicionarInimigo2();
        else if (inimigo == 3) reposicionarInimigo3();
        else if (inimigo == 4) reposicionarInimigo4();
        atualizarProgressoSemInimigo();
        verificarMensagensEspeciais();
        verificarLimiteModoTeste();
        atualizarTextoScore();
    }

    private void desenharPolicia(Graphics g, int x, int y) {
        desenharCarro(g, x, y, new Color(35, 35, 35));
        g.setColor(Color.WHITE);
        g.fillRect(x + 8, y + 52, larguraCarro - 16, 10);
        g.setColor(new Color(40, 120, 255));
        g.fillRect(x + 8, y + 3, 18, 7);
        g.setColor(Color.RED);
        g.fillRect(x + 29, y + 3, 18, 7);
    }

    // LÓGICA DOS HELICÓPTEROS
    // Ativa os helicópteros apenas dentro das faixas de score configuradas.
    // A posição é escolhida por faixa e os rotores são animados através de rotação no Graphics2D.
private void atualizarHelicopteros() {
        int novaJanelaP1 = janelaHelicoptero(scoreP1);
        if (novaJanelaP1 != janelaHelicopteroP1) {
            janelaHelicopteroP1 = novaJanelaP1;
            if (novaJanelaP1 > 0) helicopteroP1Faixa = random.nextInt(quantidadeFaixas);
        }
        helicopteroP1Ativo = p1Vivo && novaJanelaP1 > 0;
        if (multiplayer) {
            int novaJanelaP2 = janelaHelicoptero(scoreP2);
            if (novaJanelaP2 != janelaHelicopteroP2) {
                janelaHelicopteroP2 = novaJanelaP2;
                if (novaJanelaP2 > 0) helicopteroP2Faixa = random.nextInt(quantidadeFaixas);
            }
            helicopteroP2Ativo = p2Vivo && novaJanelaP2 > 0;
        }
    }

    private int janelaHelicoptero(int score) {
        if (score >= 150 && score < 300) return 1;
        if (score >= 460 && score < 500) return 2;
        return 0;
    }

private void desenharHelicoptero(Graphics g, int faixa, int y) {
        int larguraHeli = 105;
        int x = calcularXFaixa(faixa, larguraHeli);
        int flutuar = (int) (Math.sin(Math.toRadians(movimentoHelicoptero * 2)) * 4);
        int centroX = x + larguraHeli / 2;
        int corpoY = y + 24 + flutuar;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.88f));
        // sombra
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillOval(x + 24, corpoY + 80, 58, 18);
        // cauda longa vista de cima
        g2.setColor(new Color(28, 34, 42));
        g2.fillRoundRect(centroX - 7, corpoY + 45, 14, 67, 8, 8);
        g2.fillOval(centroX - 20, corpoY + 98, 40, 14);
        // corpo
        g2.setColor(new Color(35, 43, 52));
        g2.fillOval(centroX - 27, corpoY, 54, 72);
        // cabine azul escura
        g2.setColor(new Color(75, 135, 165));
        g2.fillOval(centroX - 18, corpoY + 7, 36, 28);
        // detalhes
        g2.setColor(new Color(95, 105, 112));
        g2.fillRoundRect(centroX - 22, corpoY + 36, 44, 20, 8, 8);
        // rotor principal girando
        Graphics2D rotor = (Graphics2D) g2.create();
        rotor.rotate(Math.toRadians(movimentoHelicoptero), centroX, corpoY + 34);
        rotor.setColor(new Color(18, 18, 18, 230));
        rotor.fillRoundRect(centroX - 58, corpoY + 31, 116, 6, 5, 5);
        rotor.fillRoundRect(centroX - 3, corpoY - 24, 6, 116, 5, 5);
        rotor.dispose();
        // rotor traseiro
        Graphics2D traseiro = (Graphics2D) g2.create();
        traseiro.rotate(Math.toRadians(-movimentoHelicoptero * 2), centroX, corpoY + 106);
        traseiro.setColor(Color.BLACK);
        traseiro.fillRect(centroX - 18, corpoY + 104, 36, 4);
        traseiro.fillRect(centroX - 2, corpoY + 90, 4, 32);
        traseiro.dispose();
        g2.dispose();
    }


// CAMINHÕES ESPECIAIS
// Verifica se chegou ao próximo marco configurado para gerar a dupla.
private void verificarAparicaoCaminhao() {
    if (caminhaoAtivo || caminhao2Ativo || eventoAtivo) return;

    int score = maiorScoreAtual();
    if (score < proximoMarcoCaminhao) return;

    ativarDuplaCaminhoes();
    avancarMarcoCaminhao();
}

// Sempre cria dois caminhões ao mesmo tempo.
// A primeira dupla fica nas faixas 1 e 2; a próxima nas faixas 4 e 3.
private void ativarDuplaCaminhoes() {
    caminhaoAtivo = true;
    caminhao2Ativo = true;

    caminhaoY = -alturaCaminhao - 40;
    caminhao2Y = caminhaoY;

    caminhaoContouP1 = false;
    caminhaoContouP2 = false;
    caminhao2ContouP1 = false;
    caminhao2ContouP2 = false;

    if (duplaCaminhaoEsquerda) {
        // Faixas visuais 1 e 2.
        faixaCaminhao1 = 0;
        faixaCaminhao2 = 1;
    } else {
        // Faixas visuais 4 e 3.
        // No Single existem 4 faixas; no Multiplayer existem 5,
        // mas a dupla continua usando especificamente as faixas 4 e 3.
        faixaCaminhao1 = Math.min(3, quantidadeFaixas - 1);
        faixaCaminhao2 = Math.min(2, quantidadeFaixas - 1);
    }

    duplaCaminhaoEsquerda = !duplaCaminhaoEsquerda;

    // Um carro azul inimigo sai enquanto a dupla estiver na pista.
    inimigo2Y = -700;
    resetContagemInimigo2();

    atualizarPosicaoCaminhoes();
}

// Mantém a sequência de marcos já usada no projeto.
// Como o arquivo enviado está com 10 para teste, ele seguirá 10, 60, 110...
// Para usar a sequência definitiva, basta trocar proximoMarcoCaminhao para 90.
private void avancarMarcoCaminhao() {
    if (proximoMarcoCaminhao == 90) proximoMarcoCaminhao = 120;
    else if (proximoMarcoCaminhao == 120) proximoMarcoCaminhao = 150;
    else if (proximoMarcoCaminhao == 150) proximoMarcoCaminhao = 200;
    else proximoMarcoCaminhao += 50;
}

// Centraliza cada caminhão dentro da sua própria faixa.
private void atualizarPosicaoCaminhoes() {
    caminhaoX = calcularXFaixa(faixaCaminhao1, larguraCaminhao);
    caminhao2X = calcularXFaixa(faixaCaminhao2, larguraCaminhao);
}

// Hitbox do primeiro caminhão.
private Rectangle criarRetanguloCaminhao() {
    return new Rectangle(caminhaoX + 5, caminhaoY + 5, larguraCaminhao - 10, alturaCaminhao - 10);
}

// Hitbox do segundo caminhão.
private Rectangle criarRetanguloCaminhao2() {
    return new Rectangle(caminhao2X + 5, caminhao2Y + 5, larguraCaminhao - 10, alturaCaminhao - 10);
}

// Os caminhões não matam. Eles funcionam como obstáculos sólidos,
// da mesma forma que P1 e P2 não conseguem atravessar um ao outro.
private boolean caminhaoBloqueia(Rectangle destino) {
    if (caminhaoAtivo && destino.intersects(criarRetanguloCaminhao())) return true;
    if (caminhao2Ativo && destino.intersects(criarRetanguloCaminhao2())) return true;
    return false;
}

// Como a dupla está se movendo, ela pode alcançar um jogador parado.
// Nesse caso o jogador é empurrado para baixo sem morrer e sem gastar vida.
private void resolverBloqueioCaminhoes() {
    if (!caminhaoAtivo && !caminhao2Ativo) return;

    Rectangle truck1 = caminhaoAtivo ? criarRetanguloCaminhao() : null;
    Rectangle truck2 = caminhao2Ativo ? criarRetanguloCaminhao2() : null;

    if (p1Vivo) {
        Rectangle p1 = criarRetanguloP1();

        if ((truck1 != null && p1.intersects(truck1))
                || (truck2 != null && p1.intersects(truck2))) {
            empurrarJogadorPelosCaminhoes(1);
        }
    }

    if (multiplayer && p2Vivo) {
        Rectangle p2 = criarRetanguloP2();

        if ((truck1 != null && p2.intersects(truck1))
                || (truck2 != null && p2.intersects(truck2))) {
            empurrarJogadorPelosCaminhoes(2);
        }
    }
}

// Mantém o jogador logo atrás da dupla enquanto houver contato.
private void empurrarJogadorPelosCaminhoes(int jogador) {
    int frenteCaminhao = Math.max(caminhaoY, caminhao2Y) + alturaCaminhao + 7;
    int yMaximo = getHeight() - alturaCarro - 25;
    int novoY = Math.min(frenteCaminhao, yMaximo);

    int novaPosicaoVertical = getHeight() - alturaCarro - novoY;
    novaPosicaoVertical = Math.max(25, Math.min(180, novaPosicaoVertical));

    if (jogador == 1) {
        p1PosicaoVertical = novaPosicaoVertical;
    } else {
        p2PosicaoVertical = novaPosicaoVertical;
    }

    atualizarPosicoes();
}

// Cada caminhão da dupla conta como uma ultrapassagem.
// P1 e P2 possuem contagem independente.
private void verificarUltrapassagemCaminhao() {
    if (caminhaoAtivo) {
        if (p1Vivo && !caminhaoContouP1 && caminhaoY > p1Y + alturaCarro) {
            caminhaoContouP1 = true;
            registrarUltrapassagem(1);
        }

        if (multiplayer && p2Vivo && !caminhaoContouP2 && caminhaoY > p2Y + alturaCarro) {
            caminhaoContouP2 = true;
            registrarUltrapassagem(2);
        }
    }

    if (caminhao2Ativo) {
        if (p1Vivo && !caminhao2ContouP1 && caminhao2Y > p1Y + alturaCarro) {
            caminhao2ContouP1 = true;
            registrarUltrapassagem(1);
        }

        if (multiplayer && p2Vivo && !caminhao2ContouP2 && caminhao2Y > p2Y + alturaCarro) {
            caminhao2ContouP2 = true;
            registrarUltrapassagem(2);
        }
    }

    // Os dois saem juntos e só então o carro azul volta.
    if (caminhaoAtivo && caminhaoY > getHeight()) {
        caminhaoAtivo = false;
        caminhao2Ativo = false;

        caminhaoY = -alturaCaminhao - 40;
        caminhao2Y = caminhaoY;

        if (!bonusSemSegundoInimigoAtivo && !eventoAtivo) {
            segundoInimigoAtivo = true;
            reposicionarInimigo2();
        }
    }
}

// Desenha os dois caminhões.
private void desenharCaminhao(Graphics g) {
    if (caminhaoAtivo) desenharCaminhaoEm(g, caminhaoX, caminhaoY);
    if (caminhao2Ativo) desenharCaminhaoEm(g, caminhao2X, caminhao2Y);
}

// Desenha uma unidade: cabine roxa e baú prata comprido para trás.
private void desenharCaminhaoEm(Graphics g, int x, int y) {
    int cabineAltura = 52;
    int espacoCabine = 5;
    int bauAltura = alturaCaminhao - cabineAltura - espacoCabine;

    // Rodas.
    g.setColor(Color.BLACK);
    g.fillRect(x - 5, y + 30, 8, 28);
    g.fillRect(x + larguraCaminhao - 3, y + 30, 8, 28);
    g.fillRect(x - 5, y + 135, 8, 30);
    g.fillRect(x + larguraCaminhao - 3, y + 135, 8, 30);
    g.fillRect(x - 5, y + 205, 8, 30);
    g.fillRect(x + larguraCaminhao - 3, y + 205, 8, 30);

    // Baú prata.
    g.setColor(new Color(185, 190, 198));
    g.fillRoundRect(x + 5, y, larguraCaminhao - 10, bauAltura, 9, 9);

    // Detalhes metálicos.
    g.setColor(new Color(115, 120, 128));
    g.drawRoundRect(x + 5, y, larguraCaminhao - 11, bauAltura - 1, 9, 9);
    g.drawLine(x + larguraCaminhao / 3, y + 8, x + larguraCaminhao / 3, y + bauAltura - 8);
    g.drawLine(x + (larguraCaminhao * 2) / 3, y + 8, x + (larguraCaminhao * 2) / 3, y + bauAltura - 8);

    for (int linha = y + 45; linha < y + bauAltura - 20; linha += 50) {
        g.drawLine(x + 10, linha, x + larguraCaminhao - 10, linha);
    }

    // Cabine roxa.
    int cabineY = y + bauAltura + espacoCabine;

    g.setColor(new Color(125, 45, 170));
    g.fillRoundRect(x + 3, cabineY, larguraCaminhao - 6, cabineAltura, 12, 12);

    // Para-brisa.
    g.setColor(new Color(120, 210, 255));
    g.fillRoundRect(x + 10, cabineY + 8, larguraCaminhao - 20, 19, 7, 7);

    // Frente da cabine.
    g.setColor(new Color(100, 30, 145));
    g.fillRoundRect(x + 8, cabineY + 31, larguraCaminhao - 16, 13, 6, 6);

    // Para-choque.
    g.setColor(new Color(65, 65, 70));
    g.fillRect(x + 6, cabineY + cabineAltura - 6, larguraCaminhao - 12, 6);

    // Faróis.
    g.setColor(Color.WHITE);
    g.fillRect(x + 9, cabineY + cabineAltura - 15, 9, 6);
    g.fillRect(x + larguraCaminhao - 18, cabineY + cabineAltura - 15, 9, 6);
}

    // CRIAÇÃO E REPOSICIONAMENTO DOS INIMIGOS
    // Cria os inimigos em faixas e alturas diferentes para evitar que apareçam todos juntos.
    // Quando um inimigo sai da tela, ele é reposicionado no topo e sua contagem é reiniciada.
private void criarInimigosIniciais() {
        faixaInimigo1 = random.nextInt(quantidadeFaixas);
        faixaInimigo2 = sortearFaixaDiferente(faixaInimigo1);
        faixaInimigo3 = sortearFaixaDiferente(faixaInimigo2);
        faixaInimigo4 = sortearFaixaDiferente(faixaInimigo3);
        inimigo1Y = -120;
        inimigo2Y = -430;
        inimigo3Y = -740;
        inimigo4Y = -1050;
        resetContagemInimigo1();
        resetContagemInimigo2();
        resetContagemInimigo3();
        resetContagemInimigo4();
    }

    private int sortearFaixaDiferente(int faixaBloqueada) {
        int novaFaixa = random.nextInt(quantidadeFaixas);
        while (novaFaixa == faixaBloqueada) {
            novaFaixa = random.nextInt(quantidadeFaixas);
        }
        return novaFaixa;
    }

    private void reposicionarInimigo1() {
        if (eventoAtivo) {
            faixaInimigo1 = sortearFaixaLivreEvento();
        } else {
            faixaInimigo1 = random.nextInt(quantidadeFaixas);
        }
        inimigo1Y = -120;
        resetContagemInimigo1();
    }

private void reposicionarInimigo2() {
        faixaInimigo2 = random.nextInt(quantidadeFaixas);
        if (faixaInimigo2 == faixaInimigo1 && inimigo1Y < 180) faixaInimigo2 = sortearFaixaDiferente(faixaInimigo1);
        inimigo2Y = -330 - random.nextInt(170);
        resetContagemInimigo2();
    }

    private void resetContagemInimigo1() {
        inimigo1ContouP1 = false;
        inimigo1ContouP2 = false;
    }

    private void resetContagemInimigo2() {
        inimigo2ContouP1 = false;
        inimigo2ContouP2 = false;
    }

    private void reposicionarInimigo3() {
        faixaInimigo3 = random.nextInt(quantidadeFaixas);
        inimigo3Y = -500 - random.nextInt(220);
        resetContagemInimigo3();
    }

    private void reposicionarInimigo4() {
        faixaInimigo4 = random.nextInt(quantidadeFaixas);
        inimigo4Y = -700 - random.nextInt(260);
        resetContagemInimigo4();
    }

    private void resetContagemInimigo3() {
        inimigo3ContouP1 = false;
        inimigo3ContouP2 = false;
    }

    private void resetContagemInimigo4() {
        inimigo4ContouP1 = false;
        inimigo4ContouP2 = false;
    }

    // SISTEMA DE ULTRAPASSAGENS
    // Detecta quando cada carro inimigo passa pelo jogador sem colisão.
    // A ultrapassagem é contabilizada separadamente para P1 e P2 e atualiza score e estatísticas.
private void verificarUltrapassagens() {
        verificarUltrapassagemInimigo(1, inimigo1Y);
        if (inimigoAtivo(2)) verificarUltrapassagemInimigo(2, inimigo2Y);
        if (inimigoAtivo(3)) verificarUltrapassagemInimigo(3, inimigo3Y);
        if (inimigoAtivo(4)) verificarUltrapassagemInimigo(4, inimigo4Y);
        verificarUltrapassagemCaminhao();

        if (inimigo1Y > getHeight()) reposicionarInimigo1();
        if (inimigoAtivo(2) && inimigo2Y > getHeight()) reposicionarInimigo2();
        if (inimigoAtivo(3) && inimigo3Y > getHeight()) reposicionarInimigo3();
        if (inimigoAtivo(4) && inimigo4Y > getHeight()) reposicionarInimigo4();
    }

    private void verificarUltrapassagemInimigo(int numero, int y) {
        if (p1Vivo && !contouP1(numero) && y > p1Y + alturaCarro) {
            marcarContouP1(numero);
            registrarUltrapassagem(1);
        }
        if (multiplayer && p2Vivo && !contouP2(numero) && y > p2Y + alturaCarro) {
            marcarContouP2(numero);
            registrarUltrapassagem(2);
        }
    }

    private boolean contouP1(int numero) {
        if (numero == 1) return inimigo1ContouP1;
        if (numero == 2) return inimigo2ContouP1;
        if (numero == 3) return inimigo3ContouP1;
        return inimigo4ContouP1;
    }

    private boolean contouP2(int numero) {
        if (numero == 1) return inimigo1ContouP2;
        if (numero == 2) return inimigo2ContouP2;
        if (numero == 3) return inimigo3ContouP2;
        return inimigo4ContouP2;
    }

    private void marcarContouP1(int numero) {
        if (numero == 1) inimigo1ContouP1 = true;
        else if (numero == 2) inimigo2ContouP1 = true;
        else if (numero == 3) inimigo3ContouP1 = true;
        else inimigo4ContouP1 = true;
    }

    private void marcarContouP2(int numero) {
        if (numero == 1) inimigo1ContouP2 = true;
        else if (numero == 2) inimigo2ContouP2 = true;
        else if (numero == 3) inimigo3ContouP2 = true;
        else inimigo4ContouP2 = true;
    }

    private void registrarUltrapassagem(int jogador) {
        if (jogador == 1) {
            scoreP1++;
            estatisticasP1.registrarUltrapassagem();
        } else {
            scoreP2++;
            estatisticasP2.registrarUltrapassagem();
        }
        atualizarProgressoSemInimigo();
        int scoreJogador = jogador == 1 ? scoreP1 : scoreP2;
        if (deveCriarCaixa(scoreJogador) && !caixasAtivas && !eventoAtivo) {
            criarCaixas();
        }
        verificarMensagensEspeciais();
        atualizarTextoScore();
    }

    // GERAÇÃO E COLETA DAS CAIXAS
    // Define os scores em que as caixas podem aparecer e cria uma caixa por faixa.
    // Depois de 500 ultrapassagens as caixas são desativadas permanentemente.
    private boolean deveCriarCaixa(int score) {
        if (maiorScoreAtual() >= 500 || score >= 500) return false;
        switch (score) {
            case 10:
            case 20:
            case 30:
            case 50:
            case 70:
            case 90:
            case 115:
            case 130:
            case 160:
            case 190:
            case 230:
                return true;
            default:
                return score > 230 && (score - 230) % 30 == 0;
        }
    }

    private void criarCaixas() {
        if (eventoAtivo || maiorScoreAtual() >= 500) return;
        caixasAtivas = true;
        caixaY = -alturaCaixa;
        p1PegouCaixaRodada = false;
        p2PegouCaixaRodada = false;
        for (int i = 0; i < caixaDisponivel.length; i++) {
            caixaDisponivel[i] = true;
        }
    }

    private void verificarCaixas() {
        if (!caixasAtivas) return;
        for (int faixa = 0; faixa < quantidadeFaixas; faixa++) {
            if (!caixaDisponivel[faixa]) continue;
            Rectangle caixa = new Rectangle( calcularXFaixa(faixa, larguraCaixa), caixaY, larguraCaixa, alturaCaixa );
            if (p1Vivo && !p1PegouCaixaRodada && criarRetanguloP1().intersects(caixa)) {
                caixaDisponivel[faixa] = false;
                p1PegouCaixaRodada = true;
                estatisticasP1.registrarCaixa();
                sortearBonus(1);
            }
            if ( multiplayer && p2Vivo && !p2PegouCaixaRodada && caixaDisponivel[faixa] && criarRetanguloP2().intersects(caixa) ) {
                caixaDisponivel[faixa] = false;
                p2PegouCaixaRodada = true;
                estatisticasP2.registrarCaixa();
                sortearBonus(2);
            }
        }
        if (caixaY > getHeight()) {
            caixasAtivas = false;
        }
        if (!multiplayer && p1PegouCaixaRodada) {
            caixasAtivas = false;
        }
        if (multiplayer && p1PegouCaixaRodada && p2PegouCaixaRodada) {
            caixasAtivas = false;
        }
    }

    // SORTEIO DOS BÔNUS
    // Monta a lista de bônus permitidos para o modo atual e sorteia um deles aleatoriamente.
    // Depois encaminha o resultado para o método responsável por aplicar o efeito.
    private void sortearBonus(int jogador) {
        if (jogador == 1) {
            estatisticasP1.registrarBonus();
        } else {
            estatisticasP2.registrarBonus();
        }
        List<Integer> bonusPermitidos = new ArrayList<>();
        bonusPermitidos.add(0);
        bonusPermitidos.add(1);
        bonusPermitidos.add(2);
        if (!multiplayer) {
            bonusPermitidos.add(3);
        }
        if (!eventoAtivo) {
            bonusPermitidos.add(4);
        }
        int bonus = bonusPermitidos.get( random.nextInt(bonusPermitidos.size()) );
        switch (bonus) {
            case 0:
                aplicarVidaExtra(jogador);
                break;
            case 1:
                aplicarBonus20(jogador);
                break;
            case 2:
                aplicarCameraLenta();
                break;
            case 3:
                aplicarControlesWasd();
                break;
            case 4:
                aplicarRemocaoSegundoInimigo();
                break;
            default:
                break;
        }
        atualizarTextoScore();
    }

    // VIDA EXTRA E RESTAURAÇÃO
    // Aplica vida extra ao jogador e, no Multiplayer, permite restaurar o parceiro eliminado.
    // Após uma escolha que interfere na partida, a corrida volta com contagem regressiva.
    private void aplicarVidaExtra(int jogador) {
        Usuario jogadorAtual = jogador == 1 ? player1 : player2;
        Usuario outroJogador = jogador == 1 ? player2 : player1;
        boolean outroMorto =
                multiplayer
                && ( jogador == 1 ? !p2Vivo : !p1Vivo );
        if (outroMorto) {
            pararTimers();
            Object[] opcoes = {
                "RESTAURAR " + outroJogador.getNome().toUpperCase(),
                "VIDA EXTRA PARA " + jogadorAtual.getNome().toUpperCase()
            };
            int escolha = JOptionPane.showOptionDialog( this, "Você encontrou uma VIDA EXTRA.\n\nEscolha como usar:", "BÔNUS DE VIDA", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0] );
            if (escolha == 0) {
                restaurarJogador( jogador == 1 ? 2 : 1 );
            } else {
                darVidaExtra(jogador);
            }
            iniciarContagemRegressiva();
            return;
        }
        darVidaExtra(jogador);
        JOptionPane.showMessageDialog( this, "VIDA EXTRA PARA " + jogadorAtual.getNome().toUpperCase() + "!", "CAIXA DE BÔNUS", JOptionPane.INFORMATION_MESSAGE );
    }

    private void darVidaExtra(int jogador) {
        if (jogador == 1) {
            p1VidaExtra = true;
        } else {
            p2VidaExtra = true;
        }
    }

    private void restaurarJogador(int jogador) {
        if (jogador == 1) {
            p1Vivo = true;
            p1Faixa = quantidadeFaixas - 1;
            p1PosicaoVertical = 25;
        } else {
            p2Vivo = true;
            p2Faixa = 0;
            p2PosicaoVertical = 25;
        }
        reposicionarInimigosParaSeguranca();
        atualizarPosicoes();
        atualizarTextoScore();
    }

    // BÔNUS +20
    // Adiciona vinte ultrapassagens diretamente ao score do jogador que coletou o bônus.
    // Depois atualiza progressão, mensagens especiais e HUD.
    private void aplicarBonus20(int jogador) {
        if (jogador == 1) {
            scoreP1 += 20;
        } else {
            scoreP2 += 20;
        }
        JOptionPane.showMessageDialog( this, "BÔNUS: +20 PARA " + nomeJogador(jogador).toUpperCase() + "!", "CAIXA DE BÔNUS", JOptionPane.INFORMATION_MESSAGE );
        atualizarProgressoSemInimigo();
        verificarMensagensEspeciais();
        atualizarTextoScore();
    }

    // CÂMERA LENTA GLOBAL
    // Reduz pela metade a velocidade efetiva da pista durante vinte segundos.
    // O cronômetro começa somente depois que o jogador fecha a mensagem do bônus.
    private void aplicarCameraLenta() {
        JOptionPane.showMessageDialog( this, "BÔNUS GLOBAL: CÂMERA LENTA!\n\n" + "Afeta os dois jogadores durante 20 segundos.\n" + "O tempo começa depois de clicar em OK.", "CAIXA DE BÔNUS", JOptionPane.INFORMATION_MESSAGE );
        cameraLentaSegundos = 20;
        atualizarTextoScore();
    }

    // TROCA DE CONTROLES NO SINGLE PLAYER
    // No Single Player, troca temporariamente o controle das setas para W, A, S e D.
    // O efeito dura vinte segundos e não é sorteado no Multiplayer.
    private void aplicarControlesWasd() {
        if (multiplayer) return;
        JOptionPane.showMessageDialog( this, "BÔNUS: CONTROLES WASD!\n\n" + "Durante 20 segundos use W A S D.\n" + "O tempo começa depois de clicar em OK.", "CAIXA DE BÔNUS", JOptionPane.INFORMATION_MESSAGE );
        controlesWasdSegundos = 20;
        atualizarTextoScore();
    }

    // BÔNUS DE REDUÇÃO DE INIMIGOS
    // Remove temporariamente um inimigo da pista e acompanha a quantidade de ultrapassagens.
    // Quando o progresso chega ao limite definido, o inimigo volta automaticamente.
    private void aplicarRemocaoSegundoInimigo() {
        if (eventoAtivo) return;
        bonusSemSegundoInimigoAtivo = true;
        segundoInimigoAtivo = false;
        progressoSemSegundoInimigo = 0;
        ultimaSomaScoresSemInimigo = somaScores();
        inimigo2Y = -600;
        JOptionPane.showMessageDialog( this, "BÔNUS GLOBAL: UM INIMIGO REMOVIDO!\n\n" + "Vale para os dois jogadores.\n" + "Um carro azul ficará fora durante 50 ultrapassagens somadas.", "CAIXA DE BÔNUS", JOptionPane.INFORMATION_MESSAGE );
        atualizarTextoScore();
    }

    private void atualizarProgressoSemInimigo() {
        if (!bonusSemSegundoInimigoAtivo) return;
        int somaAtual = somaScores();
        int diferenca = Math.max( 0, somaAtual - ultimaSomaScoresSemInimigo );
        progressoSemSegundoInimigo += diferenca;
        ultimaSomaScoresSemInimigo = somaAtual;
    }

    private void verificarRetornoSegundoInimigo() {
        if (!bonusSemSegundoInimigoAtivo) return;
        if (progressoSemSegundoInimigo >= 50) {
            bonusSemSegundoInimigoAtivo = false;
            progressoSemSegundoInimigo = 0;
            if (!eventoAtivo) {
                segundoInimigoAtivo = true;
                reposicionarInimigo2();
                JOptionPane.showMessageDialog( this, "O carro azul removido voltou para a pista!", "FIM DO BÔNUS", JOptionPane.INFORMATION_MESSAGE );
            }
        }
    }

    // LÓGICA DOS EVENTOS DA PISTA
    // Sorteia, posiciona, movimenta e encerra eventos aleatórios.
    // Alguns eventos aplicam efeitos temporários e outros podem causar colisão normal.
    private void atualizarEventoAleatorio() {
        if (!eventoAtivo) {
            tempoSemEvento++;
            if ( tempoSemEvento > 600 && random.nextInt(500) == 0 ) {
                iniciarEvento();
            }
            return;
        }
        eventoY += obterVelocidadeAtual();
        if (eventoY > getHeight()) {
            finalizarEvento();
        }
    }

    private void iniciarEvento() {
        eventoAtivo = true;
        tempoSemEvento = 0;
        eventoY = -180;
        tipoEvento = random.nextInt(6);
        caixasAtivas = false;
        segundoInimigoAtivo = false;
        do {
            faixaEvento = random.nextInt(quantidadeFaixas);
        } while ( (p1Vivo && faixaEvento == p1Faixa) || ( multiplayer && p2Vivo && faixaEvento == p2Faixa ) );
        faixaInimigo1 = sortearFaixaLivreEvento();
        inimigo1Y = -350;
        resetContagemInimigo1();
    }

    private int sortearFaixaLivreEvento() {
        List<Integer> livres = new ArrayList<>();
        for (int faixa = 0; faixa < quantidadeFaixas; faixa++) {
            if (faixa == faixaEvento) continue;
            if (p1Vivo && faixa == p1Faixa) continue;
            if (multiplayer && p2Vivo && faixa == p2Faixa) continue;
            livres.add(faixa);
        }
        if (livres.isEmpty()) {
            return random.nextInt(quantidadeFaixas);
        }
        return livres.get( random.nextInt(livres.size()) );
    }

    private void finalizarEvento() {
        eventoAtivo = false;
        faixaEvento = -1;
        eventoY = -200;
        tempoSemEvento = 0;
        if (!bonusSemSegundoInimigoAtivo) {
            segundoInimigoAtivo = true;
            reposicionarInimigo2();
        }
    }

    private void tratarColisaoEvento(int jogador) {
        switch (tipoEvento) {
            case 1:
                tempoBuraco = 5;
                finalizarEvento();
                JOptionPane.showMessageDialog( this, nomeJogador(jogador) + " caiu em um buraco!\n\n" + "Velocidade reduzida por 5 segundos.", "BURACO", JOptionPane.WARNING_MESSAGE );
                break;
            case 3:
                tempoOleo = 5;
                finalizarEvento();
                JOptionPane.showMessageDialog( this, nomeJogador(jogador) + " passou pelo óleo!\n\n" + "Esquerda e direita ficam invertidos por 5 segundos.", "ÓLEO", JOptionPane.WARNING_MESSAGE );
                break;
            default:
                finalizarEvento();
                colidirJogador(jogador);
                break;
        }
        atualizarTextoScore();
    }

    // HITBOXES
    // Cria retângulos menores que os desenhos dos carros para deixar a colisão mais justa.
    // Essas áreas são usadas nas verificações entre jogadores, inimigos, polícia, eventos e caixas.
    private Rectangle criarRetanguloP1() {
        return new Rectangle( p1X + 7, p1Y + 5, larguraCarro - 14, alturaCarro - 10 );
    }

    private Rectangle criarRetanguloP2() {
        return new Rectangle( p2X + 7, p2Y + 5, larguraCarro - 14, alturaCarro - 10 );
    }

    private Rectangle criarRetanguloInimigo(int x, int y) {
        return new Rectangle( x + 7, y + 5, larguraCarro - 14, alturaCarro - 10 );
    }

    // COLISÕES
    // Verifica continuamente se P1 ou P2 atingiu algum inimigo ou evento.
    // Ao detectar uma colisão, encaminha o jogador ao tratamento de vida, morte ou efeito do evento.
private void verificarColisoes() {
        if (p1Vivo) {
            Rectangle p1 = criarRetanguloP1();
            if (inimigoAtingidoPor(p1) > 0) {
                colidirJogador(1);
                return;
            }
            if (eventoAtivo && p1.intersects(new Rectangle(calcularXFaixa(faixaEvento, 90), eventoY, 90, 100))) {
                tratarColisaoEvento(1);
                return;
            }
        }
        if (multiplayer && p2Vivo) {
            Rectangle p2 = criarRetanguloP2();
            if (inimigoAtingidoPor(p2) > 0) {
                colidirJogador(2);
                return;
            }
            if (eventoAtivo && p2.intersects(new Rectangle(calcularXFaixa(faixaEvento, 90), eventoY, 90, 100))) {
                tratarColisaoEvento(2);
            }
        }
    }

    // MORTE, VIDA EXTRA E IMORTALIDADE
    // Decide o resultado da colisão: ignorar no modo imortal, gastar vida extra ou eliminar o jogador.
    // No Multiplayer a partida só termina quando os jogadores necessários forem eliminados.
    private void colidirJogador(int jogador) {
        if (modoImortal) {
            reposicionarJogadorSeguro(jogador);
            reposicionarInimigosParaSeguranca();
            return;
        }
        boolean temVida = jogador == 1 ? p1VidaExtra : p2VidaExtra;
        if (temVida) {
            if (jogador == 1) p1VidaExtra = false;
            else p2VidaExtra = false;
            pararTimers();
            JOptionPane.showMessageDialog( this, nomeJogador(jogador).toUpperCase() + " USOU A VIDA EXTRA!\n\n" + "Agora está sem vidas.\n" + "Prepare-se para continuar.", "VIDA EXTRA", JOptionPane.WARNING_MESSAGE );
            reposicionarJogadorSeguro(jogador);
            reposicionarInimigosParaSeguranca();
            iniciarContagemRegressiva();
            return;
        }
        if (!multiplayer) {
            p1Vivo = false;
            policiaP1Ativa = false;
            finalizarPartidaSingle("Colisão");
            return;
        }
        if (jogador == 1) {
            p1Vivo = false;
            policiaP1Ativa = false;
        } else {
            p2Vivo = false;
            policiaP2Ativa = false;
        }
        JOptionPane.showMessageDialog( this, nomeJogador(jogador).toUpperCase() + " FOI ELIMINADO!\n\n" + "O outro jogador continua.", "PLAYER ELIMINADO", JOptionPane.WARNING_MESSAGE );
        if (!p1Vivo && !p2Vivo) {
            finalizarPartidaMultiplayer();
        } else {
            atualizarTextoScore();
        }
    }

        private void reposicionarJogadorSeguro(int jogador) {
        if (jogador == 1) {
            p1Faixa = quantidadeFaixas - 1;
            p1PosicaoVertical = 25;
        } else {
            p2Faixa = 0;
            p2PosicaoVertical = 25;
        }
        atualizarPosicoes();
    }

private void reposicionarInimigosParaSeguranca() {
        inimigo1Y = -250;
        inimigo2Y = -520;
        inimigo3Y = -790;
        inimigo4Y = -1060;
        if (caminhaoAtivo) {
            caminhaoY = -alturaCaminhao - 80;
            caminhao2Y = caminhaoY;
        }

        resetContagemInimigo1();
        resetContagemInimigo2();
        resetContagemInimigo3();
        resetContagemInimigo4();
    }

    // COLISÃO PLAYER X PLAYER
    // Impede os dois jogadores de ocuparem fisicamente o mesmo espaço.
    // A colisão entre P1 e P2 bloqueia o movimento, mas não elimina nenhum deles.
    private boolean podeMoverP1ParaFaixa(int novaFaixa) {
        Rectangle destino = new Rectangle(calcularXFaixa(novaFaixa, larguraCarro) + 7, p1Y + 5, larguraCarro - 14, alturaCarro - 10);

        // Não pode atravessar nenhum dos caminhões.
        if (caminhaoBloqueia(destino)) return false;

        // Mantém o bloqueio físico entre P1 e P2.
        if (multiplayer && p2Vivo && destino.intersects(criarRetanguloP2())) return false;

        return true;
    }

    private boolean podeMoverP2ParaFaixa(int novaFaixa) {
        Rectangle destino = new Rectangle(calcularXFaixa(novaFaixa, larguraCarro) + 7, p2Y + 5, larguraCarro - 14, alturaCarro - 10);

        if (caminhaoBloqueia(destino)) return false;
        if (p1Vivo && destino.intersects(criarRetanguloP1())) return false;

        return true;
    }

    private boolean podeMoverP1Vertical(int novaPosicaoVertical) {
        int novoY = getHeight() - alturaCarro - novaPosicaoVertical;
        Rectangle destino = new Rectangle(p1X + 7, novoY + 5, larguraCarro - 14, alturaCarro - 10);

        if (caminhaoBloqueia(destino)) return false;
        if (multiplayer && p2Vivo && destino.intersects(criarRetanguloP2())) return false;

        return true;
    }

    private boolean podeMoverP2Vertical(int novaPosicaoVertical) {
        int novoY = getHeight() - alturaCarro - novaPosicaoVertical;
        Rectangle destino = new Rectangle(p2X + 7, novoY + 5, larguraCarro - 14, alturaCarro - 10);

        if (caminhaoBloqueia(destino)) return false;
        if (p1Vivo && destino.intersects(criarRetanguloP1())) return false;

        return true;
    }

    // MOVIMENTAÇÃO DO PLAYER 1
    // Move P1 horizontalmente entre faixas e verticalmente dentro do limite permitido.
    // Também respeita inversão causada por óleo e colisão com o outro jogador.
    public void moverP1Esquerda() {
        if (!p1Vivo || jogoTerminado || pausado) return;
        int novaFaixa =
                tempoOleo > 0
                ? p1Faixa + 1
                : p1Faixa - 1;
        if ( novaFaixa >= 0 && novaFaixa < quantidadeFaixas && podeMoverP1ParaFaixa(novaFaixa) ) {
            p1Faixa = novaFaixa;
        }
        repaint();
    }

    public void moverP1Direita() {
        if (!p1Vivo || jogoTerminado || pausado) return;
        int novaFaixa =
                tempoOleo > 0
                ? p1Faixa - 1
                : p1Faixa + 1;
        if ( novaFaixa >= 0 && novaFaixa < quantidadeFaixas && podeMoverP1ParaFaixa(novaFaixa) ) {
            p1Faixa = novaFaixa;
        }
        repaint();
    }

    public void moverP1Cima() {
        if (!p1Vivo || jogoTerminado || pausado) return;
        int novaPosicao = p1PosicaoVertical + 20;
        if ( novaPosicao <= 180 && podeMoverP1Vertical(novaPosicao) ) {
            p1PosicaoVertical = novaPosicao;
        }
        repaint();
    }

    public void moverP1Baixo() {
        if (!p1Vivo || jogoTerminado || pausado) return;
        int novaPosicao = p1PosicaoVertical - 20;
        if ( novaPosicao >= 25 && podeMoverP1Vertical(novaPosicao) ) {
            p1PosicaoVertical = novaPosicao;
        }
        repaint();
    }
    // ALIASES ANTIGOS
    public void moverEsquerda() {
        moverP1Esquerda();
    }

    public void moverDireita() {
        moverP1Direita();
    }

    public void moverCima() {
        moverP1Cima();
    }

    public void moverBaixo() {
        moverP1Baixo();
    }

    // MOVIMENTAÇÃO DO PLAYER 2
    // Move P2 entre as cinco faixas do Multiplayer e permite pequenos ajustes verticais.
    // Usa as mesmas regras de bloqueio, óleo e colisão física aplicadas ao Player 1.
    public void moverP2Esquerda() {
        if ( !multiplayer || !p2Vivo || jogoTerminado || pausado ) {
            return;
        }
        int novaFaixa =
                tempoOleo > 0
                ? p2Faixa + 1
                : p2Faixa - 1;
        if ( novaFaixa >= 0 && novaFaixa < quantidadeFaixas && podeMoverP2ParaFaixa(novaFaixa) ) {
            p2Faixa = novaFaixa;
        }
        repaint();
    }

    public void moverP2Direita() {
        if ( !multiplayer || !p2Vivo || jogoTerminado || pausado ) {
            return;
        }
        int novaFaixa =
                tempoOleo > 0
                ? p2Faixa - 1
                : p2Faixa + 1;
        if ( novaFaixa >= 0 && novaFaixa < quantidadeFaixas && podeMoverP2ParaFaixa(novaFaixa) ) {
            p2Faixa = novaFaixa;
        }
        repaint();
    }

    public void moverP2Cima() {
        if ( !multiplayer || !p2Vivo || jogoTerminado || pausado ) {
            return;
        }
        int novaPosicao = p2PosicaoVertical + 20;
        if ( novaPosicao <= 180 && podeMoverP2Vertical(novaPosicao) ) {
            p2PosicaoVertical = novaPosicao;
        }
        repaint();
    }

    public void moverP2Baixo() {
        if ( !multiplayer || !p2Vivo || jogoTerminado || pausado ) {
            return;
        }
        int novaPosicao = p2PosicaoVertical - 20;
        if ( novaPosicao >= 25 && podeMoverP2Vertical(novaPosicao) ) {
            p2PosicaoVertical = novaPosicao;
        }
        repaint();
    }
    // ALIASES VERSAO ANTERIOR
    public void moverPlayer2Esquerda() {
        moverP2Esquerda();
    }

    public void moverPlayer2Direita() {
        moverP2Direita();
    }

    public void moverPlayer2Cima() {
        moverP2Cima();
    }

    public void moverPlayer2Baixo() {
        moverP2Baixo();
    }

    // HUD, SCORE E STATUS
    // Atualiza o texto exibido no topo da corrida com score, bônus, vida, clima e estado dos jogadores.
    // No Multiplayer apresenta as informações de P1 e P2 separadamente.
    private String nomeJogador(int jogador) {
        if (jogador == 1) {
            return player1.getNome();
        }
        if (player2 != null) {
            return player2.getNome();
        }
        return "PLAYER 2";
    }

    private void atualizarTextoScore() {
        String climaTexto;
        if (chovendo && noite) {
            climaTexto = "chuva/noite";
        } else if (chovendo) {
            climaTexto = "chuva/dia";
        } else if (noite) {
            climaTexto = "noite";
        } else {
            climaTexto = "dia";
        }
        List<String> bonusGlobais =
                new ArrayList<>();
        if (cameraLentaSegundos > 0) {
            bonusGlobais.add( "câmera lenta " + cameraLentaSegundos + "/20s" );
        }
        if (bonusSemSegundoInimigoAtivo) {
            bonusGlobais.add( "1 inimigo " + Math.min( progressoSemSegundoInimigo, 50 ) + "/50" );
        }
        if (tempoBuraco > 0) {
            bonusGlobais.add( "buraco " + tempoBuraco + "s" );
        }
        if (tempoOleo > 0) {
            bonusGlobais.add( "óleo " + tempoOleo + "s" );
        }
        if ( !multiplayer && controlesWasdSegundos > 0 ) {
            bonusGlobais.add( "WASD " + controlesWasdSegundos + "/20s" );
        }
        String global =
                bonusGlobais.isEmpty()
                ? "nenhum"
                : String.join( " | ", bonusGlobais );
        if (!multiplayer) {
            String vida =
                    p1VidaExtra
                    ? " | VIDA EXTRA"
                    : "";
            lblScore.setText( "SCORE: " + scoreP1 + vida + "    BONUS: " + global + "    CLIMA: " + climaTexto );
            return;
        }
        String estadoP1;
        if (!p1Vivo) {
            estadoP1 = " ELIMINADO";
        } else if (p1VidaExtra) {
            estadoP1 = " VIDA EXTRA";
        } else {
            estadoP1 = "";
        }
        String estadoP2;
        if (!p2Vivo) {
            estadoP2 = " ELIMINADO";
        } else if (p2VidaExtra) {
            estadoP2 = " VIDA EXTRA";
        } else {
            estadoP2 = "";
        }
        lblScore.setText( "P1 " + player1.getNome() + ": " + scoreP1 + estadoP1 + "   |   P2 " + player2.getNome() + ": " + scoreP2 + estadoP2 + "   |   GLOBAL: " + global + "   |   " + climaTexto );
    }

    // MENSAGENS DE PROGRESSÃO
    // Controla as mensagens especiais dos marcos 110, 220 e 500.
    // Cada mensagem é exibida somente uma vez e permite continuar a partida.
private void verificarMensagensEspeciais() {
        if (p1Vivo && scoreP1 >= 110 && !mensagem110ExibidaP1) {
            mensagem110ExibidaP1 = true;
            mostrarMensagem110(1);
            return;
        }
        if (multiplayer && p2Vivo && scoreP2 >= 110 && !mensagem110ExibidaP2) {
            mensagem110ExibidaP2 = true;
            mostrarMensagem110(2);
            return;
        }
        if (p1Vivo && scoreP1 >= 220 && !mensagem220ExibidaP1) {
            mensagem220ExibidaP1 = true;
            mostrarMensagem220(1);
            return;
        }
        if (multiplayer && p2Vivo && scoreP2 >= 220 && !mensagem220ExibidaP2) {
            mensagem220ExibidaP2 = true;
            mostrarMensagem220(2);
            return;
        }
        if (maiorScoreAtual() >= 500 && !mensagem500Exibida) {
            mensagem500Exibida = true;
            mostrarMensagem500();
        }
    }

    private void mostrarMensagem500() {
        jogoTerminado = true;
        pararTimers();
        JOptionPane.showMessageDialog( this, "PARABÉNS!\n\n" + "Agora você chegou no fim do jogo.\n" + "Não planejei mais que isso.\n\n" + "A corrida vai continuar e, a partir de agora,\n" + "há mais um inimigo na pista.", "FIM DO CONTEÚDO PLANEJADO", JOptionPane.INFORMATION_MESSAGE );
        iniciarContagemRegressiva();
    }

    private void mostrarMensagem110(int jogador) {
        jogoTerminado = true;
        pararTimers();
        Object[] opcoes = {"VOLTAR", "OK"};
        int escolha = JOptionPane.showOptionDialog( this, "PARABÉNS, " + nomeJogador(jogador).toUpperCase() + "!\n\n" + "Você fez 110 ultrapassagens!\n" + "Você zerou o MINIGAME Corrida de Carro.\n\n" + "VOLTAR abre o resumo da partida.\n" + "OK continua aumentando sua pontuação.", "VOCÊ ZEROU O JOGO!", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0] );
        if (escolha == 0) {
            if (multiplayer) finalizarPartidaMultiplayer();
            else finalizarPartidaSingle("Vitória com 110 ultrapassagens");
        } else {
            iniciarContagemRegressiva();
        }
    }

    private void mostrarMensagem220(int jogador) {
        jogoTerminado = true;
        pararTimers();
        Object[] opcoes = {"VOLTAR", "OK"};
        int escolha = JOptionPane.showOptionDialog( this, "UAU, " + nomeJogador(jogador).toUpperCase() + "! VOCÊ SE SUPEROU!\n\n" + "Você chegou a 220 ultrapassagens!\n\n" + "Este MINIGAME foi desenvolvido por\n" + "GABRIEL POETA\n\n" + "Projeto Integrador do Módulo C\n" + "Turma 7 (5916)\n" + "Curso Técnico em Informática\n" + "SENAC-RS\n\n" + "Com participação, ensinamentos e agradecimento\n" + "ao professor LUÍS GUILHERME.\n\n" + "VOLTAR abre o resumo da partida.\n" + "OK continua.", "MINIGAME - CRÉDITOS", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0] );
        if (escolha == 0) {
            if (multiplayer) finalizarPartidaMultiplayer();
            else finalizarPartidaSingle("Créditos com 220 ultrapassagens");
        } else {
            iniciarContagemRegressiva();
        }
    }

    // CONTAGEM REGRESSIVA
    // Pausa temporariamente a corrida e mostra 3, 2 e 1 antes de liberar novamente os controles.
    // Serve para o jogador se preparar depois de mensagens, bônus ou recuperação.
    private void iniciarContagemRegressiva() {
        jogoTerminado = true;
        pararTimers();
        final int[] segundos = {3};
        lblScore.setText( "CONTINUANDO EM: 3" );
        Timer timerContagem =
                new Timer( 1000, e -> { segundos[0]--; if (segundos[0] > 0) { lblScore.setText( "CONTINUANDO EM: " + segundos[0] ); } else { Timer timer = (Timer) e.getSource(); timer.stop(); jogoTerminado = false; pausado = false; atualizarTextoScore(); requestFocusInWindow(); iniciarTimers(); } } );
        timerContagem.start();
    }

    // SALVAMENTO NO MYSQL
    // Registra a partida no banco e atualiza o melhor score quando o resultado supera o recorde anterior.
    // No Multiplayer salva os resultados dos dois usuários.
    public void salvarPontuacao() {
        salvarPontuacoes();
    }

    private void salvarPontuacoes() {
        if (pontuacaoSalva) return;
        pontuacaoSalva = true;
        salvarUsuario( player1, scoreP1 );
        if ( multiplayer && player2 != null ) {
            salvarUsuario( player2, scoreP2 );
        }
    }

    private void salvarUsuario( Usuario usuario, int score ) {
        try {
            PartidaDAO partidaDAO =
                    new PartidaDAO();
            partidaDAO.salvarPartida( usuario.getId(), score );
            if ( score > usuario.getMelhorScore() ) {
                usuario.setMelhorScore(score);
                partidaDAO.atualizarMelhorScore( usuario.getId(), score );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog( this, "Erro ao salvar " + usuario.getNome() + ":\n" + e.getMessage(), "ERRO NO BANCO", JOptionPane.ERROR_MESSAGE );
            e.printStackTrace();
        }
    }

    // FINALIZAÇÃO DO SINGLE PLAYER
    // Finaliza estatísticas, salva a pontuação e abre a TelaReplay com o resumo da partida.
    // A janela da corrida é fechada somente depois que a nova tela é exibida.
    private void finalizarPartidaSingle( String motivo ) {
        jogoTerminado = true;
        pararTimers();
        estatisticasP1.finalizarPartida( scoreP1, motivo );
        salvarPontuacoes();
        java.awt.Window janela =
                javax.swing.SwingUtilities
                        .getWindowAncestor(this);
        new TelaReplay( player1, estatisticasP1 ).setVisible(true);
        if (janela != null) {
            janela.dispose();
        }
    }

    // FINALIZAÇÃO DO MULTIPLAYER
    // Finaliza e salva os resultados de P1 e P2.
    // Depois abre a TelaReplayMultiplayer para mostrar o resumo dos dois jogadores.
   private void finalizarPartidaMultiplayer() {
    jogoTerminado = true;
    pararTimers();
    estatisticasP1.finalizarPartida( scoreP1, "Fim do multiplayer" );
    estatisticasP2.finalizarPartida( scoreP2, "Fim do multiplayer" );
    salvarPontuacoes();
    java.awt.Window janela =
            javax.swing.SwingUtilities
                    .getWindowAncestor(this);
    new TelaReplayMultiplayer( player1, player2, scoreP1, scoreP2 ).setVisible(true);
    if (janela != null) {
        janela.dispose();
    }
}

    // BOTÃO VOLTAR
    // Permite encerrar a corrida manualmente pelo botão da interface.
    // O método direciona para a finalização correspondente ao modo atual.
    public void encerrarPeloBotaoVoltar() {
        if (jogoTerminado) return;
        if (multiplayer) {
            finalizarPartidaMultiplayer();
        } else {
            finalizarPartidaSingle( "Jogador encerrou a partida" );
        }
    }

    // REINÍCIO DA PARTIDA
    // Fecha a corrida atual e cria uma nova partida com os mesmos jogadores.
    // Mantém o modo Single ou Multiplayer que estava ativo.
    private void reiniciarJogo() {
        pararTimers();
        java.awt.Window janela =
                javax.swing.SwingUtilities
                        .getWindowAncestor(this);
        if (multiplayer) {
            new Jogo( player1, player2 ).setVisible(true);
        } else {
            new Jogo( player1 ).setVisible(true);
        }
        if (janela != null) {
            janela.dispose();
        }
    }

    // RETORNO AO MENU
    // Fecha a janela da corrida e retorna ao Menu.
    // No Multiplayer o Player 1 continua sendo o usuário principal logado.
    private void voltarParaMenu() {
        pararTimers();
        java.awt.Window janela =
                javax.swing.SwingUtilities
                        .getWindowAncestor(this);
        new Menu( player1 ).setVisible(true);
        if (janela != null) {
            janela.dispose();
        }
    }

    // POSICIONAMENTO DOS OBJETOS
    // Converte número de faixa em coordenadas X e calcula posições Y dos veículos.
    // Centraliza os objetos corretamente mesmo com quantidades diferentes de faixas.
    private int larguraPista() {
        return multiplayer ? 820 : 720;
    }

    private int calcularXFaixa( int faixa, int larguraObjeto ) {
        int larguraPista = larguraPista();
        int inicioPista =
                ( getWidth() - larguraPista ) / 2;
        int larguraFaixa =
                larguraPista
                / quantidadeFaixas;
        return inicioPista
                + larguraFaixa * faixa
                + ( larguraFaixa - larguraObjeto ) / 2;
    }

private void atualizarPosicoes() {
        p1X = calcularXFaixa(p1Faixa, larguraCarro);
        p1Y = getHeight() - alturaCarro - p1PosicaoVertical;
        if (multiplayer) {
            p2X = calcularXFaixa(p2Faixa, larguraCarro);
            p2Y = getHeight() - alturaCarro - p2PosicaoVertical;
        }
        inimigo1X = calcularXFaixa(faixaInimigo1, larguraCarro);
        inimigo2X = calcularXFaixa(faixaInimigo2, larguraCarro);
        inimigo3X = calcularXFaixa(faixaInimigo3, larguraCarro);
        inimigo4X = calcularXFaixa(faixaInimigo4, larguraCarro);
        if (caminhaoAtivo || caminhao2Ativo) atualizarPosicaoCaminhoes();
    }

    // RENDERIZAÇÃO PRINCIPAL
    // Define a ordem em que todos os elementos são desenhados no painel.
    // Inclui bioma, pista, cenário, caixas, eventos, carros, polícia, helicópteros, noite e chuva.
    @Override

    protected void paintComponent( Graphics g ) {
        super.paintComponent(g);
        int largura = getWidth();
        int altura = getHeight();
        desenharGrama( g, largura, altura );
        desenharPista( g, largura, altura );
        desenharCenario( g, largura, altura );
        atualizarPosicoes();
        if (eventoAtivo) {
            desenharEvento(g);
        }
        if (caixasAtivas) {
            desenharCaixas(g);
        }
        if (p1Vivo) {
            desenharCarro( g, p1X, p1Y, Color.RED );
        }
        if ( multiplayer && p2Vivo ) {
            desenharCarro( g, p2X, p2Y, new Color( 100, 255, 140 ) );
        }
        if (policiaP1Ativa) {
            desenharPolicia(g, policiaP1X, policiaP1Y);
        }
        if (multiplayer && policiaP2Ativa) {
            desenharPolicia(g, policiaP2X, policiaP2Y);
        }
        if (helicopteroP1Ativo && p1Vivo) {
            desenharHelicoptero(g, helicopteroP1Faixa, 70);
        }
        if (multiplayer && helicopteroP2Ativo && p2Vivo) {
            desenharHelicoptero(g, helicopteroP2Faixa, 135);
        }
        desenharCarro(g, inimigo1X, inimigo1Y, Color.BLUE);
        if (inimigoAtivo(2)) desenharCarro(g, inimigo2X, inimigo2Y, new Color(30, 110, 255));
        if (inimigoAtivo(3)) desenharCarro(g, inimigo3X, inimigo3Y, new Color(20, 90, 220));
        if (inimigoAtivo(4)) desenharCarro(g, inimigo4X, inimigo4Y, new Color(15, 75, 195));

        // A dupla de caminhões é desenhada dentro das faixas escolhidas.
        if (caminhaoAtivo || caminhao2Ativo) desenharCaminhao(g);

        if (noite) {
            desenharNoite( g, largura, altura );
        }
        if (chovendo) {
            desenharChuva( g, largura, altura );
        }
    }

private void desenharGrama(Graphics g, int largura, int altura) {
        desenharFundoCenario(g, largura, altura, cenarioAtual, 0, altura);
        if (transicaoCenarioAtiva) {
            desenharFundoCenario(g, largura, altura, cenarioDestino, 0, Math.min(transicaoCenarioY, altura));
        }
    }

    private void desenharFundoCenario(Graphics g, int largura, int altura, int tipo, int yInicio, int yFim) {
        if (yFim <= yInicio) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setClip(0, yInicio, largura, yFim - yInicio);
        if (tipo == CENARIO_PONTE) g2.setColor(new Color(40, 125, 180));
        else if (tipo == CENARIO_TUNEL) g2.setColor(new Color(36, 36, 42));
        else if (tipo == CENARIO_TERRA) g2.setColor(new Color(128, 88, 48));
        else if (tipo == CENARIO_AREIA) g2.setColor(new Color(214, 181, 112));
        else g2.setColor(noite ? new Color(18, 70, 32) : new Color(40, 145, 55));
        g2.fillRect(0, yInicio, largura, yFim - yInicio);
        g2.dispose();
    }

        private void desenharPista( Graphics g, int largura, int altura ) {
        int larguraPista = larguraPista();
        int inicioPista =
                ( largura - larguraPista ) / 2;
        int larguraFaixa =
                larguraPista
                / quantidadeFaixas;
        g.setColor( noite ? new Color( 30, 30, 38 ) : new Color( 55, 55, 55 ) );
        g.fillRect( inicioPista, 0, larguraPista, altura );
        g.setColor( Color.WHITE );
        g.fillRect( inicioPista, 0, 8, altura );
        g.fillRect( inicioPista + larguraPista - 8, 0, 8, altura );
        for ( int divisor = 1; divisor < quantidadeFaixas; divisor++ ) {
            int x =
                    inicioPista
                    + larguraFaixa
                    * divisor;
            for ( int y = -70 + movimentoPista; y < altura; y += 70 ) {
                g.fillRect( x - 4, y, 8, 40 );
            }
        }
    }

private void desenharCenario(Graphics g, int largura, int altura) {
        desenharCenarioTipo(g, largura, altura, cenarioAtual, 0, altura);
        if (transicaoCenarioAtiva) {
            int limite = Math.min(transicaoCenarioY, altura);
            desenharCenarioTipo(g, largura, altura, cenarioDestino, 0, limite);
            desenharBordaTransicao(g, largura, limite, cenarioDestino);
        }
    }

    private void desenharCenarioTipo(Graphics g, int largura, int altura, int tipo, int yInicio, int yFim) {
        if (yFim <= yInicio) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setClip(0, yInicio, largura, yFim - yInicio);
        if (tipo == CENARIO_TUNEL) desenharTunel(g2, largura, altura);
        else if (tipo == CENARIO_PONTE) desenharPonte(g2, largura, altura);
        else if (tipo == CENARIO_TERRA) desenharTerra(g2, largura, altura);
        else if (tipo == CENARIO_AREIA) desenharAreia(g2, largura, altura);
        else desenharCenarioNormal(g2, largura, altura);
        g2.dispose();
    }

    private void desenharCenarioNormal(Graphics g, int largura, int altura) {
        int larguraPista = larguraPista();
        int inicioPista = (largura - larguraPista) / 2;
        int xArvoreEsquerda = inicioPista - 70;
        int xArbustoEsquerda = inicioPista - 95;
        int xArvoreDireita = inicioPista + larguraPista + 20;
        int xArbustoDireita = inicioPista + larguraPista + 15;
        for (int y = -180 + movimentoCenario; y < altura; y += 180) {
            desenharArvore(g, xArvoreEsquerda, y);
            desenharArbusto(g, xArbustoEsquerda, y + 100);
            desenharArvore(g, xArvoreDireita, y);
            desenharArbusto(g, xArbustoDireita, y + 100);
        }
    }

    private void desenharBordaTransicao(Graphics g, int largura, int y, int destino) {
        if (y <= 0 || y >= getHeight()) return;
        int larguraPista = larguraPista();
        int inicioPista = (largura - larguraPista) / 2;
        if (destino == CENARIO_TUNEL) {
            g.setColor(new Color(70, 70, 76));
            g.fillRoundRect(inicioPista - 24, y - 28, larguraPista + 48, 42, 30, 30);
            g.setColor(new Color(20, 20, 24));
            g.fillRoundRect(inicioPista - 4, y - 16, larguraPista + 8, 28, 24, 24);
        } else if (destino == CENARIO_PONTE) {
            g.setColor(new Color(190, 25, 25));
            g.fillRect(inicioPista - 22, y - 6, larguraPista + 44, 12);
        } else if (destino == CENARIO_TERRA) {
            g.setColor(new Color(156, 111, 62));
            g.fillRect(0, y - 8, largura, 16);
        } else if (destino == CENARIO_AREIA) {
            g.setColor(new Color(230, 200, 135));
            g.fillRect(0, y - 10, largura, 20);
            g.setColor(new Color(188, 150, 84));
            for (int x = 0; x < largura; x += 55) {
                g.fillOval(x, y - 5, 18, 8);
            }
        }
    }

private void desenharTunel(Graphics g, int largura, int altura) {
        int larguraPista = larguraPista();
        int inicioPista = (largura - larguraPista) / 2;
        g.setColor(new Color(42, 42, 46));
        g.fillRect(0, 0, inicioPista, altura);
        g.fillRect(inicioPista + larguraPista, 0, largura - inicioPista - larguraPista, altura);
        g.setColor(new Color(92, 92, 98));
        g.fillRect(inicioPista - 20, 0, 20, altura);
        g.fillRect(inicioPista + larguraPista, 0, 20, altura);
        g.setColor(new Color(58, 58, 64));
        for (int y = -120 + movimentoCenario; y < altura; y += 150) {
            g.fillRect(inicioPista - 16, y, 14, 55);
            g.fillRect(inicioPista + larguraPista + 2, y, 14, 55);
        }
        g.setColor(new Color(25, 25, 30));
        g.fillRect(inicioPista, 0, larguraPista, 18);
    }

private void desenharPonte(Graphics g, int largura, int altura) {
        int larguraPista = larguraPista();
        int inicioPista = (largura - larguraPista) / 2;
        g.setColor(new Color(40, 125, 180));
        g.fillRect(0, 0, inicioPista, altura);
        g.fillRect(inicioPista + larguraPista, 0, largura - inicioPista - larguraPista, altura);
        g.setColor(new Color(190, 25, 25));
        g.fillRect(inicioPista - 16, 0, 12, altura);
        g.fillRect(inicioPista + larguraPista + 4, 0, 12, altura);
        for (int y = -80 + movimentoCenario; y < altura; y += 100) {
            g.fillRect(inicioPista - 28, y, 36, 7);
            g.fillRect(inicioPista + larguraPista - 8, y, 36, 7);
        }
        g.setColor(new Color(230, 230, 230));
        g.fillRect(inicioPista - 4, 0, 4, altura);
        g.fillRect(inicioPista + larguraPista, 0, 4, altura);
    }

    private void desenharTerra(Graphics g, int largura, int altura) {
        int larguraPista = larguraPista();
        int inicioPista = (largura - larguraPista) / 2;
        g.setColor(new Color(128, 88, 48));
        g.fillRect(0, 0, inicioPista, altura);
        g.fillRect(inicioPista + larguraPista, 0, largura - inicioPista - larguraPista, altura);
        g.setColor(new Color(92, 62, 34));
        for (int y = -100 + movimentoCenario; y < altura; y += 120) {
            g.fillOval(inicioPista - 75, y, 45, 22);
            g.fillOval(inicioPista + larguraPista + 30, y + 45, 50, 24);
        }
        g.setColor(new Color(155, 115, 70));
        g.fillRect(inicioPista - 8, 0, 8, altura);
        g.fillRect(inicioPista + larguraPista, 0, 8, altura);
    }
    // BIOMA FINAL: AREIA (500+) Sem caixas.
    private void desenharAreia(Graphics g, int largura, int altura) {
        int larguraPista = larguraPista();
        int inicioPista = (largura - larguraPista) / 2;
        g.setColor(new Color(214, 181, 112));
        g.fillRect(0, 0, inicioPista, altura);
        g.fillRect(inicioPista + larguraPista, 0, largura - inicioPista - larguraPista, altura);
        // Pequenas manchas onduladas dão aparência de dunas em movimento.
        g.setColor(new Color(191, 153, 86));
        for (int y = -120 + movimentoCenario; y < altura; y += 120) {
            g.fillOval(inicioPista - 95, y, 70, 18);
            g.fillOval(inicioPista + larguraPista + 25, y + 50, 75, 20);
        }
        g.setColor(new Color(235, 207, 145));
        for (int y = -70 + movimentoCenario; y < altura; y += 150) {
            g.fillOval(inicioPista - 55, y + 35, 34, 10);
            g.fillOval(inicioPista + larguraPista + 18, y, 40, 11);
        }
        g.setColor(new Color(185, 145, 78));
        g.fillRect(inicioPista - 8, 0, 8, altura);
        g.fillRect(inicioPista + larguraPista, 0, 8, altura);
    }

        private void desenharArvore( Graphics g, int x, int y ) {
        g.setColor( new Color( 100, 60, 25 ) );
        g.fillRect( x + 20, y + 45, 15, 45 );
        g.setColor( new Color( 25, 100, 30 ) );
        g.fillOval( x, y, 55, 65 );
        g.setColor( new Color( 40, 140, 45 ) );
        g.fillOval( x + 8, y - 8, 45, 55 );
    }

    private void desenharArbusto( Graphics g, int x, int y ) {
        g.setColor( new Color( 20, 105, 35 ) );
        g.fillOval( x, y, 50, 35 );
        g.fillOval( x + 25, y + 5, 45, 30 );
    }

    private void desenharNoite( Graphics g, int largura, int altura ) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite( AlphaComposite.getInstance( AlphaComposite.SRC_OVER, 0.28f ) );
        g2.setColor( new Color( 15, 20, 55 ) );
        g2.fillRect( 0, 0, largura, altura );
        g2.dispose();
    }

    private void desenharChuva( Graphics g, int largura, int altura ) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor( new Color( 180, 220, 255, 170 ) );
        for ( int x = -40; x < largura + 40; x += 28 ) {
            for ( int y = -40 + deslocamentoChuva; y < altura + 40; y += 48 ) {
                g2.drawLine( x, y, x - 8, y + 20 );
            }
        }
        g2.dispose();
    }

    private void desenharCaixas( Graphics g ) {
        for ( int faixa = 0; faixa < quantidadeFaixas; faixa++ ) {
            if (!caixaDisponivel[faixa]) {
                continue;
            }
            int x =
                    calcularXFaixa( faixa, larguraCaixa );
            g.setColor( new Color( 255, 190, 30 ) );
            g.fillRoundRect( x, caixaY, larguraCaixa, alturaCaixa, 12, 12 );
            g.setColor( Color.WHITE );
            g.drawRoundRect( x, caixaY, larguraCaixa, alturaCaixa, 12, 12 );
            g.setFont( new java.awt.Font( "Arial", java.awt.Font.BOLD, 30 ) );
            g.drawString( "?", x + 17, caixaY + 37 );
        }
    }

    private void desenharEvento( Graphics g ) {
        int x =
                calcularXFaixa( faixaEvento, 90 );
        switch (tipoEvento) {
            case 0:
                g.setColor( new Color( 255, 140, 0 ) );
                g.fillRect( x, eventoY, 90, 100 );
                g.setColor( Color.WHITE );
                g.drawString( "OBRAS", x + 20, eventoY + 55 );
                break;
            case 1:
                g.setColor( new Color( 70, 70, 70 ) );
                g.fillOval( x + 10, eventoY + 20, 70, 50 );
                g.setColor( Color.BLACK );
                g.drawString( "BURACO", x + 15, eventoY + 90 );
                break;
            case 2:
                g.setColor( new Color( 100, 100, 100 ) );
                g.fillRoundRect( x + 10, eventoY, 70, 110, 15, 15 );
                g.setColor( Color.RED );
                g.fillRect( x + 25, eventoY + 80, 40, 10 );
                break;
            case 3:
                g.setColor( new Color( 20, 20, 20 ) );
                g.fillOval( x + 5, eventoY + 30, 80, 45 );
                g.setColor( Color.WHITE );
                g.drawString( "OLEO", x + 25, eventoY + 95 );
                break;
            case 4:
                g.setColor( Color.ORANGE );
                g.fillRect( x + 20, eventoY, 15, 60 );
                g.fillRect( x + 55, eventoY, 15, 60 );
                g.setColor( Color.WHITE );
                g.drawString( "ACIDENTE", x + 5, eventoY + 90 );
                break;
            case 5:
                g.setColor( new Color( 90, 55, 20 ) );
                g.fillRect( x, eventoY + 30, 90, 25 );
                g.setColor( new Color( 30, 120, 40 ) );
                g.fillOval( x + 10, eventoY, 70, 50 );
                break;
            default:
                break;
        }
    }

    private void desenharCarro( Graphics g, int x, int y, Color cor ) {
        g.setColor( Color.BLACK );
        g.fillRect( x - 5, y + 15, 8, 25 );
        g.fillRect( x + larguraCarro - 3, y + 15, 8, 25 );
        g.fillRect( x - 5, y + 55, 8, 25 );
        g.fillRect( x + larguraCarro - 3, y + 55, 8, 25 );
        g.setColor( cor );
        g.fillRoundRect( x, y, larguraCarro, alturaCarro, 15, 15 );
        g.setColor( new Color( 120, 210, 255 ) );
        g.fillRoundRect( x + 8, y + 15, larguraCarro - 16, 35, 10, 10 );
        g.setColor( Color.WHITE );
        g.fillRect( x + 8, y + 4, larguraCarro - 16, 8 ); g.setColor(  new Color( 230, 40, 40 ) );
        g.fillRect(  x + 8,y + alturaCarro - 10,  larguraCarro - 16,  6 );
    }

    // MODOS TEMPORÁRIOS DE TESTE
    // Implementa ferramentas internas usadas para acelerar os testes durante o desenvolvimento.
    // Modo 1 encerra aos 50 pontos; modo 2 deixa os jogadores imortais; modo 0 mantém o jogo normal.
    // 0/PRETO = NORMAL | 1/AZUL = LIMITADO A 50 | 2/VERDE = IMORTAL
    // Controlado pelo circulo secreto no Menu.
    private void verificarLimiteModoTeste() {
        if (!modoTeste50 || jogoTerminado) return;
        if (maiorScoreAtual() >= 50) {
            jogoTerminado = true;
            pararTimers();
            JOptionPane.showMessageDialog( this, "MODO TESTE CONCLUÍDO!\n\nLimite temporário de 50 ultrapassagens atingido.", "FASE DE TESTE", JOptionPane.INFORMATION_MESSAGE );
            if (multiplayer) {
                finalizarPartidaMultiplayer();
            } else {
                finalizarPartidaSingle("Fim da fase de teste em 50 ultrapassagens");
            }
        }
    }
}