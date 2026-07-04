package PBL.controller.minigame;

import PBL.controller.jogo.ProvaController;

import java.util.function.Consumer;

/**Classe base abstrata para todos os minigames, controlando o cronômetro e a delegação de resultados ao ProvaController.*/

public abstract class MinigameController {
    private final Consumer<Integer> aoAtualizarCronometroVisual;
    private final Runnable aoEsgotarTempoVisual;
    private final ProvaController provaController;
    private int segundosRestantes;

    public MinigameController(ProvaController provaController, Consumer<Integer> aoAtualizarCronometroVisual, Runnable aoEsgotarTempoVisual, int s) {
        this.aoAtualizarCronometroVisual = aoAtualizarCronometroVisual;
        this.aoEsgotarTempoVisual = aoEsgotarTempoVisual;
        this.segundosRestantes = s;
        this.provaController = provaController;
    }

    public void processarSegundoDecorrido() {
        segundosRestantes--;
        aoAtualizarCronometroVisual.accept(segundosRestantes);

        if (segundosRestantes <= 0) {
            aoEsgotarTempoVisual.run();
        }
    }

    public int getSegundosRestantes() {
        return segundosRestantes;
    }

    public ProvaController getProvaController() {
        return provaController;
    }
}
