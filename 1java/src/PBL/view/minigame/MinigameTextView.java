package PBL.view.minigame;

import PBL.controller.jogo.ProvaController;
import PBL.controller.minigame.MinigameTextoController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.util.Duration;

public class MinigameTextView {

    @FXML private Label texto;
    @FXML private TextArea resposta;
    @FXML private Button finalizar;
    @FXML private Label timer;

    private Timeline timeline;
    private MinigameTextoController controller;

    public void iniciarMinigame(String textoSorteado, ProvaController provaController) {
        this.texto.setText(textoSorteado);
        this.resposta.setText("");

        this.controller = new MinigameTextoController(provaController,
                segundos -> { if (timer != null) timer.setText("Tempo: " + segundos + "s"); },
                () -> clicarFinalizar()
        );

        Platform.runLater(() -> resposta.requestFocus());
        iniciarTimer();
    }

    private void iniciarTimer() {
        if (timer != null) timer.setText("Tempo: " + controller.getSegundosRestantes() + "s");
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> controller.processarSegundoDecorrido()));
        timeline.setCycleCount(45);
        timeline.play();
    }

    @FXML
    public void clicarFinalizar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        if (timeline != null) timeline.stop();
        controller.finalizar(resposta.getText());
    }
}