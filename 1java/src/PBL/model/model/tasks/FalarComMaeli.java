package PBL.model.model.tasks;

import PBL.exception.TempoException;
import PBL.model.model.Jogador;

public class FalarComMaeli extends Atividade{

    public FalarComMaeli() {
        super("Pedir ajuda à Maeli", "Ao conversar com a grande Mãeli, você se inspira e se sente mais motivado.", "-3 Pontos de Tempo|+15 de Motivação|+5 de Conhecimento");
    }

    //ao falar com a diva da Maeli, você fica mais motivado

    @Override
    public void executar(Jogador jogador) throws TempoException {
        jogador.modificarTempo(-3); //gasta 3 pontos de tempo

        jogador.getMotivacao().modificar(15); //ganha 15 de motivação
        jogador.getConhecimento().modificar(5); //ganha 5 de conhecimento

    }
}