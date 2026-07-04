package PBL.view.menu;

import PBL.controller.menu.ResidenciaController;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import javafx.fxml.FXML;
import java.io.IOException;

/**Controla a tela de escolha de spawn do personagem, capturando a seleção do jogador para iniciar a partida.*/

public class ResidenciaView {

    private ResidenciaController controller;

    @FXML
    public void initialize() {
        this.controller = new ResidenciaController(this::carregarInterfaceMundoDoJogo);
    }

    @FXML
    public void clicarLadoUniversidade() throws JogoException {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_INICIAR);
        controller.iniciarNovaPartida(true); //spawn F6 = true
    }

    @FXML
    public void clicarOutroBairro() throws JogoException {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_INICIAR);
        controller.iniciarNovaPartida(false); //spawn F6 = false
    }

    private void carregarInterfaceMundoDoJogo(int semestreInicial) {
        try {
            GerenciadorDeTelas.getInstance().removerCena(GerenciadorDeTelas.JOGO);

            GerenciadorDeTelas.getInstance().adicionarCena(GerenciadorDeTelas.JOGO, "/PBL/view/fxmls/jogo/Jogo.fxml");
            GerenciadorDeTelas.getInstance().removerCena(GerenciadorDeTelas.CARREGAR);
            GerenciadorDeAudio.getInstance().pararMusica();

            //inicia a transição pro jogo
            GerenciadorDeTelas.getInstance().trocarParaInicioSemestre(semestreInicial);
            GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_JOGO);

        }
        catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    @FXML
    public void clicarFechar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.NOVO_JOGO);
    }
}