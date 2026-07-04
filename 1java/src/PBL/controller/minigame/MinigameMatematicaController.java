package PBL.controller.minigame;

import PBL.controller.jogo.ProvaController;
import PBL.exception.JogoException;

import java.util.function.Consumer;

/**Controla o minigame de matemática, processando a resposta numérica do jogador e o tempo gasto para calcular o desempenho.*/

public class MinigameMatematicaController extends MinigameController{

    public MinigameMatematicaController(ProvaController provaController, Consumer<Integer> aoAtualizarCronometroVisual, Runnable aoEsgotarTempoVisual) {
        super(provaController, aoAtualizarCronometroVisual, aoEsgotarTempoVisual, 20);
    }

    //pede pro prova controller avaliar
    public void finalizar(String respostaDigitada) {
        double segundosGastos = 20.0 - this.getSegundosRestantes();
        this.getProvaController().avaliarMatematica(respostaDigitada.trim(), segundosGastos);
    }

}