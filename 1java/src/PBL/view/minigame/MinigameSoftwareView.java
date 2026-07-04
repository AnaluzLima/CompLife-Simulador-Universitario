package PBL.view.minigame;

import PBL.controller.jogo.ProvaController;
import PBL.controller.minigame.MinigameSoftwareController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**View do minigame de Software, exibindo questões e gerenciando a seleção de alternativas pelo jogador.*/

public class MinigameSoftwareView {

    @FXML private Label enunciado;
    @FXML private Label timer;
    @FXML private Button r1, r2, r3, r4;

    private Timeline timeline;
    private MinigameSoftwareController controller;
    private int alternativaSelecionada = -1;
    private Button botaoSelecionado = null;

    public void iniciarMinigame(String instrucao, ProvaController provaController) {
        this.controller = new MinigameSoftwareController(provaController,
                segundos -> { if (timer != null) timer.setText("Tempo: " + segundos + "s"); },
                this::clicarFinalizar);

        String[] partes = controller.quebrarInstrucoesEnunciado(instrucao);
        if (!partes[1].isEmpty()) {
            enunciado.setText(partes[0]);
            r1.setText("A)\n" + partes[1]);
            r2.setText("B)\n" + partes[2]);
            r3.setText("C)\n" + partes[3]);
            r4.setText("D)\n" + partes[4]);
        }
        else {
            enunciado.setText(instrucao);
        }

        configurarBotoes();
        iniciarTimer();
    }

    private void configurarBotoes() {
        Button[] botoes = {r1, r2, r3, r4};
        for (int i = 0; i < botoes.length; i++) {
            int indice = i;
            Button btn = botoes[i];

            btn.setOnAction(e -> {
                GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
                if (botaoSelecionado != null) {
                    botaoSelecionado.setStyle("-fx-background-color: black; -fx-border-width: 10; -fx-text-fill: white;");
                }
                botaoSelecionado = btn;
                alternativaSelecionada = indice;
                btn.setStyle("-fx-background-color: #c69e76; -fx-border-width: 10; -fx-text-fill: black;");
            });
        }
    }

    private void iniciarTimer() {
        if (timer != null) timer.setText("Tempo: " + controller.getSegundosRestantes() + "s");
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> controller.processarSegundoDecorrido()));
        timeline.setCycleCount(30);
        timeline.play();
    }

    @FXML
    public void clicarFinalizar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        if (timeline != null) timeline.stop();
        controller.finalizar(alternativaSelecionada);
    }
}