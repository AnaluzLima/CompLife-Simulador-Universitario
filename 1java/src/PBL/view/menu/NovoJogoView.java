package PBL.view.menu;

import PBL.controller.menu.NovoJogoController;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/**View da tela de criação de nova partida, gerenciando a entrada de dados do jogador e a exibição de avisos em caso de dados inválidos.*/

public class NovoJogoView {

    @FXML private TextField campoNomePartida;
    @FXML private TextField campoNomeJogador;
    @FXML private StackPane popupErro;
    @FXML private Label labelMensagemErro;
    @FXML private Pane overlay;

    private NovoJogoController controller;

    @FXML
    public void initialize() {
        this.controller = new NovoJogoController(
                this::avancarParaTelaResidencia,
                this::exibirAlertaDeValidacao
        );
    }

    @FXML
    public void clicarProximo() throws JogoException {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);

        String nomePartida = campoNomePartida.getText().trim();
        String nomeJogador = campoNomeJogador.getText().trim();

        //envia os dados para o controller
        controller.validarEConfigurarSessao(nomePartida, nomeJogador);
    }

    private void avancarParaTelaResidencia() {
        try {
            GerenciadorDeTelas.getInstance().adicionarCena(GerenciadorDeTelas.ESCOLHER_SPAWN, "/PBL/view/fxmls/menu/Residencia.fxml");
            GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.ESCOLHER_SPAWN);
        }
        catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    private void exibirAlertaDeValidacao(String mensagemErro) {
        labelMensagemErro.setText(mensagemErro);
        overlay.setVisible(true);
        popupErro.setVisible(true);
        popupErro.toFront();

        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_NEGAR);
    }
    @FXML
    public void clicarFecharErro() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        overlay.setVisible(false);
        popupErro.setVisible(false);
    }

    @FXML
    public void clicarFechar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.MENU);
    }

}