package PBL.view.minigame;

import PBL.controller.jogo.ProvaController;
import PBL.view.minigame.MinigameHardwareView;
import PBL.view.minigame.MinigameMatematicaView;
import PBL.view.minigame.MinigameSoftwareView;
import PBL.view.minigame.MinigameTextView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/**View que gerencia a injeção e transição entre os diferentes minigames acadêmicos, carregando seus respectivos FXMLs.*/

public class MinigamesView {

    @FXML private StackPane stackPrincipal;

    public void carregar(String caminhoFXML, String enunciado, ProvaController provaLogic) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(caminhoFXML));
            Parent root = loader.load();

            //instância gerenciadora do fxml correspondente
            Object viewCarregada = loader.getController();

            if (viewCarregada instanceof MinigameHardwareView hw) {
                hw.iniciarMinigame(enunciado, provaLogic);
            }
            else if (viewCarregada instanceof MinigameMatematicaView mat) {
                mat.iniciarMinigame(enunciado, provaLogic);
            }
            else if (viewCarregada instanceof MinigameSoftwareView sw) {
                sw.iniciarMinigame(enunciado, provaLogic);
            }
            else if (viewCarregada instanceof MinigameTextView txt) {
                txt.iniciarMinigame(enunciado, provaLogic);
            }

            //limpa o nó antigo e joga o novo minigame na tela
            if (stackPrincipal != null) {
                stackPrincipal.getChildren().clear();
                stackPrincipal.getChildren().add(root);
            }

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}