package PBL.controller.minigame;

import PBL.controller.jogo.ProvaController;

import java.util.function.Consumer;

/**Controla a lógica específica do minigame de hardware, gerenciando a conexão entre pinos e validando a resposta final do circuito.*/

public class MinigameHardwareController extends MinigameController {
    public MinigameHardwareController(ProvaController provaController, Consumer<Integer> aoAtualizarCronometroVisual, Runnable aoEsgotarTempoVisual) {
        super(provaController, aoAtualizarCronometroVisual, aoEsgotarTempoVisual, 20);
    }
    //pede pro prova controller avaliar
    public void finalizar(String origem, String destino) {
        this.getProvaController().avaliarHardware(origem, destino);
    }

}