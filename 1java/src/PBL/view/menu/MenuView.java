package PBL.view.menu;

import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import java.io.IOException;

/**Controla a interface do menu principal, implementando o efeito visual de parallax e gerenciando a navegação inicial entre as telas do sistema.*/

public class MenuView {

    @FXML private ImageView imagemFundo;
    @FXML private StackPane stackPrincipal;

    @FXML
    public void initialize() {
        Platform.runLater(() -> configurarParallax(stackPrincipal, imagemFundo));
    }

    private void configurarParallax(StackPane stackPrincipal, ImageView imagemFundo) {
        imagemFundo.setScaleX(1.08);
        imagemFundo.setScaleY(1.08);
        imagemFundo.setFitWidth(1280);
        imagemFundo.setFitHeight(720);

        stackPrincipal.setOnMouseMoved(event -> {
            double dx = (event.getX() / stackPrincipal.getWidth() - 0.5) * 2;
            double dy = (event.getY() / stackPrincipal.getHeight() - 0.5) * 2;

            imagemFundo.setTranslateX(-dx * 20);
            imagemFundo.setTranslateY(-dy * 20);
        });
    }

    @FXML
    public void clicarNovoJogo() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        try {
            GerenciadorDeTelas.getInstance().adicionarCena(GerenciadorDeTelas.NOVO_JOGO, "/PBL/view/fxmls/menu/NovoJogo.fxml");
            GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.NOVO_JOGO);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    @FXML
    public void clicarCarregar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        try {
            GerenciadorDeTelas.getInstance().adicionarCena(GerenciadorDeTelas.CARREGAR, "/PBL/view/fxmls/menu/CarregarJogo.fxml");
            GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.CARREGAR);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    @FXML
    public void clicarConfig() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        try {
            GerenciadorDeTelas.getInstance().adicionarCena(GerenciadorDeTelas.CONFIGURACOES, "/PBL/view/fxmls/menu/Configuracoes.fxml");
            GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.CONFIGURACOES);
        }
        catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    @FXML
    public void clicarSair() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_SAIR);
        Platform.exit();
    }
}