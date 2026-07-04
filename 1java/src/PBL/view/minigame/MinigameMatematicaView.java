package PBL.view.minigame;

import PBL.controller.jogo.ProvaController;
import PBL.controller.minigame.MinigameMatematicaController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.util.Duration;

/**View do minigame de Matemática, responsável pela exibição de equações e captura da resposta do jogador via campo de texto.*/

public class MinigameMatematicaView {

    @FXML private Label enunciado;
    @FXML private TextArea resposta;
    @FXML private Label timer;

    private Timeline timeline;
    private MinigameMatematicaController controller;

    public void iniciarMinigame(String instrucao, ProvaController provaController) {
        this.enunciado.setText(instrucao);
        this.resposta.setText("");

        this.controller = new MinigameMatematicaController(provaController,
                segundos -> { if (timer != null) timer.setText("Tempo: " + segundos + "s"); }, this::clicarFinalizar);

        Platform.runLater(() -> resposta.requestFocus());
        iniciarTimer();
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
        controller.finalizar(resposta.getText());
    }
}