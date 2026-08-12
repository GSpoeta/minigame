package main;

import utils.BancoUtils;
import view.TelaInicial;

public class Main {

    // Método principal responsável por iniciar todo o programa.
    public static void main(String[] args) {

        // Verifica e cria automaticamente as tabelas necessárias no MySQL.
        BancoUtils.criarTabelas();

        // Inicia a interface gráfica abrindo a tela inicial animada do jogo.
        java.awt.EventQueue.invokeLater(() -> new TelaInicial().setVisible(true));
    }
}