package PBL.view.jogo;

import PBL.controller.jogo.DialogoController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**Gerencia a exibição visual de diálogos e interações com NPCs, controlando a transição de estados dos pop-ups de conversa.*/

public class DialogoView {

    @FXML private Pane overlayDialogoNPC;
    @FXML private Label lblTipoNPC;
    @FXML private Label lblNomeDialogoNPC;
    @FXML private Label lblRelacaoNPC;
    @FXML private Label lblRespostaNPC;
    @FXML private HBox hboxBotoesNPC;
    @FXML private Button btnConversarNPC;
    @FXML private Button btnContatoNPC;

    private StackPane popupVoidPet;
    private StackPane popupWarningPet;

    private Label lblTituloVoidPet;
    private Label lblConsqVoidPet;
    private Label lblTituloWarningPet;
    private Label lblConsqWarningPet;

    private DialogoController controller;

    public void setController(DialogoController controller) {
        this.controller = controller;
    }

    public void setPopupsPet(StackPane popupVoidPet, Label lblTituloVoidPet, Label lblConsqVoidPet,
            StackPane popupWarningPet, Label lblTituloWarningPet, Label lblConsqWarningPet) {

        this.popupVoidPet = popupVoidPet;
        this.lblTituloVoidPet = lblTituloVoidPet;
        this.lblConsqVoidPet = lblConsqVoidPet;
        this.popupWarningPet = popupWarningPet;
        this.lblTituloWarningPet = lblTituloWarningPet;
        this.lblConsqWarningPet = lblConsqWarningPet;
    }

    @FXML
    public void fecharDialogoNPC() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        controller.fecharDialogo();
    }

    @FXML
    public void clicarConversarNPC() {
        controller.conversar();
    }

    @FXML
    public void clicarPedirContatoNPC() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        controller.pedirContato();
    }

    public void abrirDialogo(String nomeNPC, String tipoNPC, int nivelRelacao) {
        if (JogoView.getInstance().isTelaBloqueadaPorPopup()) {
            return;
        }
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        lblTipoNPC.setText(tipoNPC);
        lblNomeDialogoNPC.setText(nomeNPC);
        lblRelacaoNPC.setText("Relação: Lvl " + nivelRelacao + "/10");

        lblRespostaNPC.setVisible(false);
        lblRespostaNPC.setManaged(false);
        hboxBotoesNPC.setVisible(true);
        hboxBotoesNPC.setManaged(true);
        lblRelacaoNPC.setVisible(true);
        lblRelacaoNPC.setManaged(true);

        if (tipoNPC.equals("Animal")) {
            btnConversarNPC.setText("FAZER CARINHO");
            btnContatoNPC.setVisible(false);
            btnContatoNPC.setManaged(false);
        }
        else {
            btnConversarNPC.setText("CONVERSAR");
            btnContatoNPC.setVisible(true);
            btnContatoNPC.setManaged(true);
        }

        overlayDialogoNPC.setOpacity(0.0);
        overlayDialogoNPC.setVisible(true);
        overlayDialogoNPC.toFront();

        FadeTransition fade = new FadeTransition(Duration.millis(200), overlayDialogoNPC);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    public void fecharDialogo() {
        overlayDialogoNPC.setVisible(false);
    }

    public boolean isVisivel() {
        return overlayDialogoNPC != null && overlayDialogoNPC.isVisible();
    }

    public void mostrarResposta(String resposta) {
        hboxBotoesNPC.setVisible(false);
        hboxBotoesNPC.setManaged(false);
        lblRelacaoNPC.setVisible(false);
        lblRelacaoNPC.setManaged(false);
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        lblRespostaNPC.setText(resposta);
        lblRespostaNPC.setVisible(true);
        lblRespostaNPC.setManaged(true);
    }

    public void mostrarResultadoPet(String nomeDoPet, boolean atacou) {
        if (atacou) {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_NEGAR);
            lblTituloWarningPet.setText(nomeDoPet + " te atacou!");
            lblConsqWarningPet.setText(formatarConsq("-1 Ponto de Tempo|-30 de Saúde|-5 de Energia|-2 de Relação"));
            popupWarningPet.setVisible(true);
            popupWarningPet.toFront();
        }
        else {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
            lblTituloVoidPet.setText("Você fez carinho em " + nomeDoPet);
            lblConsqVoidPet.setText(formatarConsq("-1 Ponto de Tempo|+10 de Motivação|+5 de Energia|+1 de Relação"));
            popupVoidPet.setVisible(true);
            popupVoidPet.toFront();
        }
    }

    private String formatarConsq(String consq) {
        StringBuilder sb = new StringBuilder();
        for (String parte : consq.split("\\|")) {
            sb.append(parte.trim()).append("\n");
        }
        return sb.toString();
    }

}