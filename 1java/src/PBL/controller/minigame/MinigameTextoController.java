package PBL.controller.minigame;

import PBL.controller.jogo.ProvaController;
import PBL.exception.JogoException;

import java.util.function.Consumer;

/**Controla o minigame de texto, gerenciando a entrada de digitação do jogador e enviando o resultado para avaliação*/

public class MinigameTextoController extends MinigameController{

    public MinigameTextoController(ProvaController provaController, Consumer<Integer> aoAtualizarCronometroVisual, Runnable aoEsgotarTempoVisual) {
        super(provaController, aoAtualizarCronometroVisual, aoEsgotarTempoVisual, 45);
    }

    //pede pro prova controller avaliar
    public void finalizar(String textoDigitado) {
        this.getProvaController().avaliarTexto(textoDigitado);
    }

}