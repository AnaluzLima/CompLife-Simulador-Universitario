package PBL.controller.menu;

import PBL.controller.SaveFacade;
import PBL.exception.JogoException;

import java.util.function.Consumer;

/**Coordena a inicialização de uma nova partida, processando a escolha de local de spawn e iniciando o fluxo do primeiro semestre.*/

public class ResidenciaController {

    private final SaveFacade persistencia;
    private final Consumer<Integer> aoIniciarJogoVisual;

    public ResidenciaController(Consumer<Integer> aoIniciarJogoVisual) {
        this.aoIniciarJogoVisual = aoIniciarJogoVisual;
        this.persistencia = SaveFacade.getInstance();
    }

    public void iniciarNovaPartida(boolean spawnF6) throws JogoException {
        SessaoNovoJogo sessaoMenu = SessaoNovoJogo.getInstancia();
        String nomeJogador = sessaoMenu.getNomeJogador();
        String nomePartida = sessaoMenu.getNomePartida();

        persistencia.iniciarNovoJogo(nomeJogador, nomePartida, spawnF6);
        //limpa as variaveis temporarias de cadastro da memoria
        sessaoMenu.limpar();
        aoIniciarJogoVisual.accept(1);

    }
}