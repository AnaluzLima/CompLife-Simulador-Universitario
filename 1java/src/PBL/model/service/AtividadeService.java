package PBL.model.service;

import PBL.exception.*;
import PBL.model.model.Disciplina;
import PBL.model.model.Jogador;
import PBL.model.model.Jogo;
import PBL.model.model.evento.EventoAleatorio;
import PBL.model.model.personagens.Colega;
import PBL.model.model.tasks.*;
import PBL.model.repository.NpcRepository;

import java.util.ArrayList;
import java.util.List;

/**Essa classe garante que, ao executar uma atividade, os eventos paralelos sejam testados, o registro no celular seja feito,
 * o desempenho acadêmico seja atualizado e monitora a redução dos atributos vitais para acionar o sistema de "emergência"
 * (Desmaio) caso a saúde ou energia cheguem a zero.*/

public class AtividadeService {
    private Jogo jogo;
    private HistoricoService historicoS;
    private InteracaoService interacaoS;


    public AtividadeService(Jogo jogo){
        this.jogo = jogo;
        this.historicoS = new HistoricoService(jogo);
        this.interacaoS = new InteracaoService(jogo);
    }

    public void realizarAtividade(Jogador jogador, Atividade atividade) throws JogoException {

        //executa a ação da atividade passando o service de eventos para lidar com surpresas
        atividade.executar(jogador);
        jogador.atualizarDesempenho();
        jogador.getCelular().adicionarRegistro(atividade.getNome());

        //se o jogador for levado ao limite, ele sofre punições e o jogo será momentaneamente é interrompido.
        if (jogador.getEnergia().getValor() == 0) {
            jogador.getEnergia().setValor(20);
            jogador.getSaude().modificar(-20);
            throw new DesmaioException("Sua visão escureceu... Você desmaiou de exaustão e foi levado ao Hospital.");

        } else if (jogador.getSaude().getValor() == 0) {
            jogador.getEnergia().setValor(20);
            jogador.getSaude().setValor(20);
            throw new DesmaioException("Você não aguentou e apagou... A equipe médica te atendeu.");
        }
    }

    public List<String> getNomesAtividadesLocalAtual() {
        List<String> nomes = new ArrayList<>();
        for (Atividade atv : this.jogo.getJogador().getLocalizacao().getAtvLocais()) {
            nomes.add(atv.getNome());
        }

        HistoricoService h = new HistoricoService(jogo);

        if (!h.getAulasNesteLocal().isEmpty()) {
            nomes.add("Assistir Aula");
        }

        if (this.jogo.getJogador().getLocalizacao().getNome().equals("Feirinha")) {
            nomes.addAll(java.util.Arrays.asList("blushed", "flor", "folhas", "luva", "oculos", "camisaEcomp"));
        }

        return nomes;
    }

    public String[] getDetalhesAtividade(String nomeAtividade, String nomeMateria) {
        int precoAcessorio = getPrecoAcessorio(nomeAtividade);

        if (precoAcessorio != -1) {
            String titulo = "Comprar: " + nomeAtividade;
            String desc = "Deseja comprar e equipar este item?";
            String consq = "-" + precoAcessorio + " Moedas|-2 Pontos de Tempo|+10 Energia|+15 Motivação";
            return new String[]{titulo, desc, consq};
        }
        if (nomeAtividade.equals("Conversar com Maeli")) {
            FalarComMaeli atv = new FalarComMaeli();
            return new String[]{atv.getNome(), atv.getDescricao(), atv.getConsequencia()};
        }

        Disciplina disciplina = historicoS.buscarDisciplinaPorNome(nomeMateria);

        if (nomeAtividade.equals("Assistir Aula") && disciplina != null) {
            AssistirAula atv = new AssistirAula();
            atv.setMateria(disciplina);
            return new String[]{atv.getNome(), atv.getDescricao(), atv.getConsequencia()};
        }
        else if (nomeAtividade.equals("Estudar") && disciplina != null) {
            Estudar atv = new Estudar();
            atv.setMateria(disciplina);
            return new String[]{atv.getNome() + ": " + disciplina.getNome(), atv.getDescricao(), atv.getConsequencia()};
        }
        else if (nomeAtividade.equals("Estudar em Casa") && disciplina != null) {
            CasaEstudar atv = new CasaEstudar();
            atv.setMateria(disciplina);
            return new String[]{atv.getNome() + ": " + disciplina.getNome(), atv.getDescricao(), atv.getConsequencia()};
        }

        for (Atividade atv : this.jogo.getJogador().getLocalizacao().getAtvLocais()) {
            if (atv.getNome().equals(nomeAtividade)) {
                return new String[]{atv.getNome(), atv.getDescricao(), atv.getConsequencia()};
            }
        }
        return new String[]{"Desconhecido", "Sem descrição.", ""};
    }

    public String[] getDetalhesAtividade(String nomeAtividade, String nomeMateria, String nomeAcompanhante) {

        Colega acompanhante = interacaoS.buscarColegaPorNome(nomeAcompanhante);

        if (nomeAtividade.equals("Sair para se divertir")) {
            DarRole atv = (acompanhante != null) ? new DarRole(acompanhante) : new DarRole();
            String titulo = acompanhante != null ? "Rolê com " + nomeAcompanhante : "Sair para se divertir";
            return new String[]{titulo, atv.getDescricao(), atv.getConsequencia()};
        }

        Disciplina disciplina = historicoS.buscarDisciplinaPorNome(nomeMateria);

        if (nomeAtividade.equals("Estudar") && disciplina != null) {
            Estudar atv = (acompanhante != null) ? new Estudar(acompanhante) : new Estudar();
            atv.setMateria(disciplina);
            String titulo = acompanhante != null ? "Estudar com " + nomeAcompanhante : "Estudar: " + disciplina.getNome();
            return new String[]{titulo, atv.getDescricao(), atv.getConsequencia()};
        }

        return getDetalhesAtividade(nomeAtividade, nomeMateria);
    }

    private List<EventoAleatorio> executarAtividade(String nomeAtividade, String nomeMateria, String nomeAcompanhante) throws JogoException {

        Colega acompanhante = interacaoS.buscarColegaPorNome(nomeAcompanhante);

        if (nomeAtividade.equals("Sair para se divertir")) {
            DarRole atv = (acompanhante != null) ? new DarRole(acompanhante) : new DarRole();
            realizarAtividade(this.jogo.getJogador(), atv);
            return atv.getEventosAcionados();
        }

        Disciplina disciplina = historicoS.buscarDisciplinaPorNome(nomeMateria);
        if (nomeAtividade.equals("Estudar") && disciplina != null) {
            Estudar atv = (acompanhante != null) ? new Estudar(acompanhante) : new Estudar();
            atv.setMateria(disciplina);
            realizarAtividade(this.jogo.getJogador(), atv);
            return atv.getEventosAcionados();
        }

        return this.executarAtividade(nomeAtividade, nomeMateria);
    }

    private List<EventoAleatorio> executarAtividade(String nomeAtividade, String nomeMateria) throws JogoException {
        int precoAcessorio = getPrecoAcessorio(nomeAtividade);
        if (precoAcessorio != -1) {
            ComprarFeirinha atv = new ComprarFeirinha(nomeAtividade, precoAcessorio);
            realizarAtividade(this.jogo.getJogador(), atv);
            return atv.getEventosAcionados();
        }

        if (nomeAtividade.equals("Conversar com Maeli")) {
            FalarComMaeli atv = new FalarComMaeli();
            realizarAtividade(this.jogo.getJogador(), atv);
            return atv.getEventosAcionados();
        }

        Disciplina disciplina = historicoS.buscarDisciplinaPorNome(nomeMateria);

        if (nomeAtividade.equals("Assistir Aula") && disciplina != null) {
            AssistirAula atv = new AssistirAula();
            atv.setMateria(disciplina);
            realizarAtividade(this.jogo.getJogador(), atv);
            return atv.getEventosAcionados();
        }
        else if (nomeAtividade.equals("Estudar") && disciplina != null) {
            Estudar atv = new Estudar();
            atv.setMateria(disciplina);
            realizarAtividade(this.jogo.getJogador(), atv);
            return atv.getEventosAcionados();
        }
        else if (nomeAtividade.equals("Estudar em Casa") && disciplina != null) {
            CasaEstudar atv = new CasaEstudar();
            atv.setMateria(disciplina);
            realizarAtividade(this.jogo.getJogador(), atv);
            return atv.getEventosAcionados();
        }

        for (Atividade atv : this.jogo.getJogador().getLocalizacao().getAtvLocais()) {
            if (atv.getNome().equals(nomeAtividade)) {
                realizarAtividade(this.jogo.getJogador(), atv);
                return atv.getEventosAcionados();
            }
        }

        throw new JogoException("Atividade não encontrada neste local.");
    }

    private int getPrecoAcessorio(String item) {
        switch (item) {
            case "flor": return 30;
            case "folhas": return 50;
            case "blushed": return 10;
            case "luva": return 15;
            case "oculos": return 40;
            case "camisaEcomp": return 90;
            default: return -1;
        }
    }

    public List<String[]> executarAtividadeFormatada(String nomeAtividade, String nomeMateria, String nomeAcompanhante) throws JogoException {
        List<EventoAleatorio> eventosRaw = this.executarAtividade(nomeAtividade, nomeMateria, nomeAcompanhante);
        List<String[]> eventosFormatados = new ArrayList<>();

        for (EventoAleatorio e : eventosRaw) {
            if (e.getDescricao().equals("SEM_DINHEIRO")) {
                eventosFormatados.add(new String[]{"Material Caro", "-50 moedas|-15 de Motivação"});
                eventosFormatados.add(new String[]{"ERRO", "Você não tem dinheiro para comprar o material!"});
                eventosFormatados.add(new String[]{"Material Caro", "Você não conseguiu comprar o material e ficou atrasado na matéria\n\n-35 de Motivação"});
            } else {
                eventosFormatados.add(new String[]{e.getNome(), e.getDescricao()});
            }
        }
        return eventosFormatados;
    }
}