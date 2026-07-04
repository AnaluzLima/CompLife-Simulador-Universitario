package PBL.controller.minigame;

import PBL.controller.jogo.ProvaController;
import PBL.exception.JogoException;

import java.util.function.Consumer;

/**Controla o minigame de software, processando a alternativa selecionada pelo jogador e o tempo de resposta.*/

public class MinigameSoftwareController extends MinigameController{

    public MinigameSoftwareController(ProvaController provaController, Consumer<Integer> aoAtualizarCronometroVisual, Runnable aoEsgotarTempoVisual) {
        super(provaController, aoAtualizarCronometroVisual, aoEsgotarTempoVisual, 20);
    }

    //para facilitar a vida
    public String[] quebrarInstrucoesEnunciado(String instrucaoCompleta) {
        String[] partes = instrucaoCompleta.split("\\|");
        if (partes.length >= 5) {
            return new String[]{partes[0].trim(), partes[1].trim(), partes[2].trim(), partes[3].trim(), partes[4].trim()};
        }
        return new String[]{instrucaoCompleta, "", "", "", ""};
    }

    //pede pro prova controller avaliar
    public void finalizar(int alternativaSelecionada) {
        double segundosGastos = 20.0 - this.getSegundosRestantes();
        this.getProvaController().avaliarSoftware(alternativaSelecionada, segundosGastos);
    }

}