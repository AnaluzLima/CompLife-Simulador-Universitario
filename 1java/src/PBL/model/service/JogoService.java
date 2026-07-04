package PBL.model.service;

import PBL.exception.*;
import PBL.model.model.*;
import PBL.model.model.minigames.*;
import PBL.model.repository.HistoricoRepository;
import PBL.model.repository.JogoRepository;
import PBL.model.repository.MinigameRepository;

import java.util.ArrayList;
import java.util.List;

/**Essa classe tem como objetivo controlar o ciclo de vida da partida e a máquina de estados do progresso acadêmico*/

public class JogoService {

    private final JogoRepository jogoR;
    private final HistoricoRepository historicoR;
    private final MinigameRepository minigameR;

    public JogoService(JogoRepository jogoR, HistoricoRepository historicoR, MinigameRepository minigameR) {
        this.jogoR = jogoR;
        this.historicoR = historicoR;
        this.minigameR = minigameR;
    }


    //comunicação com o repository:
    public void salvarJogo(Jogo jogo) throws JogoException {
        jogoR.salvar(jogo);
    }

    public void apagarJogo(String slot) throws JogoException {
        jogoR.deletar(slot);
    }

    public Jogo carregarJogo(String slot, Mapa mapa) throws JogoException {
        //impede de carregar um slot vazio
        if (!jogoR.existeSave(slot)) {
            throw new JogoException("Não há nenhum jogo neste slot.");
        }

        //carrega o jogo do arquivo
        Jogo jogoSalvo = jogoR.carregar(slot);
        Jogador jogador = jogoSalvo.getJogador();

        //jogos zerados não podem ser recarregados
        if(jogoSalvo.isFinalizado()){
            throw new JogoException("Este jogo já foi finalizado! Inicie um novo.");
        }

        historicoR.reconstruirDisciplinas(jogador.getHistorico(), mapa, minigameR);

        //coloca o jogador no local que estava antes
        if (jogador.getLocalizacao() != null) {
            String nomeLocal = jogador.getLocalizacao().getNome();
            Local local = mapa.buscarLocalPorNome(nomeLocal);
            jogador.setLocalizacao(local);
        }

        //coloca o mapa completo de volta ao Jogo
        mapa.distribuirAulas(jogador);

        return jogoSalvo;
    }

    public Jogo carregarRascunho(String slot) throws JogoException {
        if (!jogoR.existeSave(slot)) {
            throw new JogoException("Não há nenhum jogo neste slot.");
        }
        return jogoR.carregar(slot);
    }
}