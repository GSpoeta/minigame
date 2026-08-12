package game;

public class EstatisticasPartida {

    // Armazena as principais estatísticas registradas durante uma partida.
    private int score;
    private int carrosUltrapassados;
    private int caixasColetadas;
    private int bonusColetados;
    private int maiorVelocidade;

    // Guarda o momento em que a partida começou e terminou.
    private long inicioPartida;
    private long fimPartida;

    // Guarda a informação que explica como a partida terminou.
    private String motivoFim;

    // Inicia automaticamente a contagem de tempo ao criar as estatísticas.
    public EstatisticasPartida() {
        inicioPartida = System.currentTimeMillis();
        motivoFim = "Partida em andamento";
    }

    // Finaliza as estatísticas salvando o score, motivo e horário do encerramento.
    public void finalizarPartida(int score, String motivoFim) {
        this.score = score;
        this.motivoFim = motivoFim;
        fimPartida = System.currentTimeMillis();
    }

    // Calcula quantos segundos a partida durou.
    // Se ela ainda estiver acontecendo, utiliza o horário atual no cálculo.
    public long getTempoSegundos() {
        long fim;

        if (fimPartida == 0) {
            fim = System.currentTimeMillis();
        } else {
            fim = fimPartida;
        }

        return (fim - inicioPartida) / 1000;
    }

    // Converte o tempo total da partida para o formato "minutos e segundos".
    public String getTempoFormatado() {
        long segundosTotais = getTempoSegundos();
        long minutos = segundosTotais / 60;
        long segundos = segundosTotais % 60;

        return minutos + " min " + segundos + " s";
    }

    // Registra cada ultrapassagem realizada durante a partida.
    public void registrarUltrapassagem() {
        carrosUltrapassados++;
    }

    // Registra cada caixa coletada pelo jogador.
    public void registrarCaixa() {
        caixasColetadas++;
    }

    // Registra cada bônus recebido durante a partida.
    public void registrarBonus() {
        bonusColetados++;
    }

    // Guarda somente a maior velocidade atingida durante toda a partida.
    public void registrarVelocidade(int velocidade) {
        if (velocidade > maiorVelocidade) {
            maiorVelocidade = velocidade;
        }
    }

    // Getters usados pela tela de resumo para consultar as estatísticas finais.
    public int getScore() { return score; }
    public int getCarrosUltrapassados() { return carrosUltrapassados; }
    public int getCaixasColetadas() { return caixasColetadas; }
    public int getBonusColetados() { return bonusColetados; }
    public int getMaiorVelocidade() { return maiorVelocidade; }
    public String getMotivoFim() { return motivoFim; }
}