package PBL.view.transicoes;

import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**Controla as transições visuais de feedback e efeitos de tela, garantindo uma experiência fluida entre diferentes estados do jogo.*/

public class TransicaoGeralView {

    @FXML private StackPane geral;
    @FXML private Pane overlayTransicao;
    @FXML private StackPane overlayFeedbackAtividade;
    @FXML private Label labelFeedbackTitulo;
    @FXML private Label labelFeedbackConsq;

    //transição normal para viagens
    public void animarTransicaoRapida(Runnable acaoNoEscuro) {
        animarTransicaoRapida(acaoNoEscuro, null);
    }

    //transição estendida para chamar algo depois que a tela clarear
    public void animarTransicaoRapida(Runnable acaoNoEscuro, Runnable acaoAoTerminar) {
        overlayTransicao.setOpacity(0.0);
        geral.setVisible(true);
        overlayTransicao.setVisible(true);
        overlayTransicao.toFront();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), overlayTransicao);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        fadeIn.setOnFinished(e -> {
            if (acaoNoEscuro != null) acaoNoEscuro.run();
            PauseTransition espera = new PauseTransition(Duration.millis(200));
            espera.setOnFinished(ev -> {
                FadeTransition fadeOut = new FadeTransition(Duration.millis(300), overlayTransicao);
                fadeOut.setFromValue(1.0);
                fadeOut.setToValue(0.0);
                fadeOut.setOnFinished(event -> {
                    overlayTransicao.setVisible(false);
                    geral.setVisible(false);
                    if (acaoAoTerminar != null) acaoAoTerminar.run();
                });
                fadeOut.play();
            });
            espera.play();
        });
        fadeIn.play();
    }

    public void animarFeedback(String titulo, String consq, boolean skipFadeIn, Runnable acaoFinal) {
        labelFeedbackTitulo.setText(titulo);
        labelFeedbackConsq.setText(consq != null && !consq.isEmpty() ? formatarConsq(consq) : "");

        PauseTransition pausa = new PauseTransition(Duration.millis(3500));
        pausa.setOnFinished(ev -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(400), overlayFeedbackAtividade);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(event -> {
                overlayFeedbackAtividade.setVisible(false);
                geral.setVisible(false);
                if(acaoFinal != null) acaoFinal.run();
            });
            fadeOut.play();
        });

        if (skipFadeIn) {
            overlayFeedbackAtividade.setOpacity(1.0);
            geral.setVisible(true);
            overlayFeedbackAtividade.setVisible(true);
            overlayFeedbackAtividade.toFront();
            pausa.play();
        } else {
            overlayFeedbackAtividade.setOpacity(0.0);
            geral.setVisible(true);
            overlayFeedbackAtividade.setVisible(true);
            overlayFeedbackAtividade.toFront();

            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), overlayFeedbackAtividade);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.setOnFinished(e -> pausa.play());
            fadeIn.play();
        }
    }

    public void iniciarTransicaoFeedback(String titulo, String consq, Runnable acaoNoEscuro) {
        labelFeedbackTitulo.setText(titulo);
        labelFeedbackConsq.setText(consq != null && !consq.isEmpty() ? formatarConsq(consq) : "");

        overlayFeedbackAtividade.setOpacity(0.0);
        geral.setVisible(true);
        overlayFeedbackAtividade.setVisible(true);
        overlayFeedbackAtividade.toFront();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), overlayFeedbackAtividade);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.setOnFinished(e -> {
            if(acaoNoEscuro != null) acaoNoEscuro.run();
        });
        fadeIn.play();
    }

    public void animarTransicaoSala(Runnable acaoNoEscuro) {
        animarTransicaoRapida(acaoNoEscuro);
    }

    public void animarDesmaio(Runnable acaoNoEscuro) {
        overlayTransicao.setOpacity(0.0);
        geral.setVisible(true);
        overlayTransicao.setVisible(true);
        overlayTransicao.toFront();

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), overlayTransicao);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        fadeIn.setOnFinished(e -> {
            //executa a ação de ir para o ponto de onibus no escuro
            if (acaoNoEscuro != null) acaoNoEscuro.run();

            if (overlayFeedbackAtividade != null) overlayFeedbackAtividade.setVisible(false);

            // CORREÇÃO: Dá um tempo curto e clareia a tela de volta de forma suave!
            FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), overlayTransicao);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setDelay(Duration.seconds(2)); //espera um pouquinho
            fadeOut.setOnFinished(ev -> {
                overlayTransicao.setVisible(false);
                geral.setVisible(false);
            });
            fadeOut.play();
        });

        fadeIn.play();
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_SAIR);
    }

    public void fecharFeedback() {
        if(overlayFeedbackAtividade != null) overlayFeedbackAtividade.setVisible(false);
        if (geral != null) geral.setVisible(false);
    }

    private String formatarConsq(String consq) {
        StringBuilder sb = new StringBuilder();
        for (String parte : consq.split("\\|")) sb.append(parte.trim()).append("\n");
        return sb.toString();
    }

    public boolean isVisivel() {
        return (overlayTransicao != null && overlayTransicao.isVisible()) || (overlayFeedbackAtividade != null && overlayFeedbackAtividade.isVisible());
    }

    public StackPane getGeral(){
        return this.geral;
    }
}