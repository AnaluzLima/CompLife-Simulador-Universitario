package PBL.view.transicoes;

import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.util.List;

/**Gerencia as animações de entrada e transição entre provas de diferentes disciplinas, além de exibir o boletim final de notas*/

public class TransicaoProvaView {
    @FXML private StackPane semanaProva;

    @FXML private VBox prova;
    @FXML private Label tipoMinigame;
    @FXML private Label nomeMateria;

    @FXML private Pane boletim;
    @FXML private Label nomeJogador;
    @FXML private Label semestre;
    @FXML private GridPane notas;

    private Runnable aoTerminar;
    private Runnable aoFinalizarBoletim;

    public void setAoTerminar(Runnable aoTerminar) {
        this.aoTerminar = aoTerminar;
    }

    @FXML
    public void initialize() {
        if (prova != null) prova.setVisible(false);
        if (semanaProva != null) semanaProva.setVisible(false);
        if (boletim != null) boletim.setVisible(false);
    }

    public void iniciar() {
        semanaProva.setOpacity(0);
        semanaProva.setVisible(true);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), semanaProva);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition pausa = new PauseTransition(Duration.seconds(1));

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), semanaProva);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        SequentialTransition sequencia = new SequentialTransition(fadeIn, pausa, fadeOut);
        sequencia.setOnFinished(e -> {
            semanaProva.setVisible(false);
            if(aoTerminar != null) aoTerminar.run();
        });
        sequencia.play();
    }

    public void transicaoEntreProvas(String materia, String area, Runnable aoTerminarTransicao) {
        if (tipoMinigame != null) tipoMinigame.setText("Prova de: " + area);
        if (nomeMateria != null) nomeMateria.setText(materia);

        prova.setOpacity(0);
        prova.setVisible(true);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), prova);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition pausa = new PauseTransition(Duration.seconds(1.5));

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), prova);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        SequentialTransition sequencia = new SequentialTransition(fadeIn, pausa, fadeOut);
        sequencia.setOnFinished(e -> {
            prova.setVisible(false);
            if (aoTerminarTransicao != null) aoTerminarTransicao.run();
        });
        sequencia.play();
    }

    public void exibirBoletim(String nomeJ, String s, List<String[]> dadosMaterias, Runnable aoTerminarTransicao) {
        this.aoFinalizarBoletim = aoTerminarTransicao;

        if (nomeJogador != null) nomeJogador.setText("Discente: " + nomeJ);
        if (semestre != null) semestre.setText(s + "º Semestre");

        if (notas != null) {
            notas.getChildren().removeIf(node -> GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0);
            notas.setVgap(10.0);
            //coloca as notas no boletim
            int linhaInicial = 1;
            for (String[] d : dadosMaterias) {
                //nome da disciplina
                Label lblMateria = new Label(d[0]);
                lblMateria.setFont(new Font("Press Start 2P", 9));
                lblMateria.setWrapText(true);
                lblMateria.setMaxWidth(180);

                //nota da disciplina
                Label lblNota = new Label(d[1]);
                lblNota.setFont(new Font("Press Start 2P", 9));

                if (Double.parseDouble(d[1]) < 7.0){
                    lblNota.setStyle("-fx-text-fill: #c40000");
                }

                notas.add(lblMateria, 0, linhaInicial);
                notas.add(lblNota, 1, linhaInicial);
                linhaInicial++;
            }
        }

        boletim.setOpacity(0);
        boletim.setVisible(true);

        //da o FadeIn e para ate o jogador clicar em avançar
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), boletim);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    @FXML
    public void avancarMatricula() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);

        //quando clica executa o FadeOut e depois avança para a matrícula web
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), boletim);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            boletim.setVisible(false);
            if (aoFinalizarBoletim != null) aoFinalizarBoletim.run();
        });
        fadeOut.play();
    }
}
