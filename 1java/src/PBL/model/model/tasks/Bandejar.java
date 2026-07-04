package PBL.model.model.tasks;

import PBL.exception.DinheiroException;
import PBL.exception.JogoException;
import PBL.exception.TempoException;
import PBL.model.model.Jogador;
import PBL.model.model.evento.EventoAleatorio;
import PBL.model.model.evento.FilaGigante;
import PBL.model.model.evento.PassarMal;

public class Bandejar extends Atividade {

    //Indo comer no RU

    public Bandejar() {
        super("Comer", "...", "-3 Pontos de Tempo|-2 Moedas|+30 de Energia|+10 de Saúde|+10 de Motivação");
    }

    @Override
    public void executar(Jogador jogador) throws JogoException {

        if (jogador.getDinheiro() < 2) {
            throw new DinheiroException("Saldo Insuficiente!");
        }
        if (jogador.getTempo() < 3){
            throw new TempoException("Você está sem tempo");
        }

        jogador.modificarDinheiro(-2);
        jogador.modificarTempo(-3);

        EventoAleatorio filaGrande = new FilaGigante();
        EventoAleatorio passarMal = new PassarMal();

        try {
            if (filaGrande.tentarAtivar(jogador)) {
                this.registrarEvento(filaGrande);
            }
        }
        catch (TempoException e) {
            jogador.setTempo(0);
            this.registrarEvento(filaGrande);
        }

        boolean passouMal = false;
        if (passarMal.tentarAtivar(jogador)) {
            this.registrarEvento(passarMal);
            passouMal = true;
        }

        if (!passouMal){ //se não passou mal
            jogador.getEnergia().modificar(30);
            jogador.getSaude().modificar(10);
            jogador.getMotivacao().modificar(10);
        }
    }
}