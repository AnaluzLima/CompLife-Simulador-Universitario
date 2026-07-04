package PBL.view.minigame;

import PBL.controller.jogo.ProvaController;
import PBL.controller.minigame.MinigameHardwareController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;

/**View especializada no minigame de Hardware, gerenciando a interação com componentes de circuito e a validação das conexões pelo controlador.*/

public class MinigameHardwareView {

    @FXML private Pane positivo;
    @FXML private Pane negativo;
    @FXML private Pane parteSuperior;
    @FXML private Pane parteInferior;
    @FXML private Pane paneFios;
    @FXML private Label lblInstrucao;
    @FXML private Label lblTempo;

    private Timeline timeline;
    private MinigameHardwareController controller;

    private Button btnOrigemClicado = null;
    private Button btnDestinoClicado = null;
    private String idOrigemFinal = null;
    private String idDestinoFinal = null;

    public void iniciarMinigame(String instrucao, ProvaController provaController) {
        lblInstrucao.setText(instrucao);
        paneFios.setMouseTransparent(false);
        paneFios.setPickOnBounds(false);

        this.controller = new MinigameHardwareController(provaController, segundos -> lblTempo.setText("Tempo: " + segundos + "s"), this::clicarAvaliar);

        mapearPinos(positivo);
        mapearPinos(negativo);
        mapearPinos(parteSuperior);
        mapearPinos(parteInferior);

        iniciarTimer();
    }

    private void mapearPinos(Pane painelPrincipal) {
        if (painelPrincipal == null) return;
        painelPrincipal.setOpacity(1.0);

        for (Node caixaNode : painelPrincipal.getChildren()) {
            if (caixaNode instanceof VBox || caixaNode instanceof HBox) {
                Pane caixa = (Pane) caixaNode;
                String idLogico = caixa.getId() != null ? caixa.getId() : painelPrincipal.getId();

                for (Node btnNode : caixa.getChildren()) {
                    if (btnNode instanceof Button btn) {
                        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
                        btn.setOnAction(e -> processarCliqueNoPino(btn, idLogico));
                    }
                }
            }
        }
    }

    private void processarCliqueNoPino(Button pinoClicado, String idDaColuna) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);

        if (idDestinoFinal != null) {
            btnOrigemClicado.setStyle("-fx-background-color: transparent;");
            btnDestinoClicado.setStyle("-fx-background-color: transparent;");
            paneFios.getChildren().removeIf(node -> node instanceof Line);

            boolean clicouPraDesmarcar = (pinoClicado == btnOrigemClicado || pinoClicado == btnDestinoClicado);
            btnOrigemClicado = null;
            btnDestinoClicado = null;
            idOrigemFinal = null;
            idDestinoFinal = null;

            if (clicouPraDesmarcar) return;
        }

        if (pinoClicado == btnOrigemClicado) {
            pinoClicado.setStyle("-fx-background-color: transparent;");
            btnOrigemClicado = null;
            idOrigemFinal = null;
        }
        else {
            pinoClicado.setStyle("-fx-background-color: #ccc27d; -fx-effect: dropshadow(gaussian, rgba(255, 245, 188, 0.5), 10, 0, 0, 4)");

            if (btnOrigemClicado == null) {
                btnOrigemClicado = pinoClicado;
                idOrigemFinal = idDaColuna;
            }
            else {
                btnDestinoClicado = pinoClicado;
                idDestinoFinal = idDaColuna;
                desenharFio(btnOrigemClicado, btnDestinoClicado);
            }
        }
    }

    private void desenharFio(Button inicio, Button fim) {
        Bounds bInicio = inicio.localToScene(inicio.getBoundsInLocal());
        Bounds bFim = fim.localToScene(fim.getBoundsInLocal());

        Line fio = new Line(bInicio.getCenterX(), bInicio.getCenterY(), bFim.getCenterX(), bFim.getCenterY());
        fio.setStroke(Color.web("#8dff80"));
        fio.setStrokeWidth(6.0);
        fio.setStyle("-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 10, 0, 0, 4);");
        paneFios.getChildren().add(fio);
    }

    private void iniciarTimer() {
        lblTempo.setText("Tempo: " + controller.getSegundosRestantes() + "s");
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> controller.processarSegundoDecorrido()));
        timeline.setCycleCount(20);
        timeline.play();
    }

    @FXML
    public void clicarAvaliar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        if (timeline != null) timeline.stop();

        String origem = idOrigemFinal != null ? idOrigemFinal : "";
        String destino = idDestinoFinal != null ? idDestinoFinal : "";
        controller.finalizar(origem, destino);
    }
}