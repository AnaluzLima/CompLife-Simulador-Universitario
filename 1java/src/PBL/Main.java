package PBL;

import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.scene.text.Font;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_MENU);

        Font.loadFont(getClass().getResourceAsStream("/resources/fontes/PressStart2P.ttf"), 16);

        GerenciadorDeTelas g = GerenciadorDeTelas.getInstance();
        g.setStage(stage);
        g.adicionarCena(GerenciadorDeTelas.MENU, "/PBL/view/fxmls/menu/Menu.fxml");
        g.trocarPara(GerenciadorDeTelas.MENU);

        stage.setTitle("CompLife");
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}