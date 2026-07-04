package PBL.model.service;

import PBL.exception.JogoException;
import PBL.exception.TempoException;
import PBL.model.model.Jogador;
import PBL.model.model.Jogo;
import PBL.model.model.personagens.*;
import PBL.model.repository.NpcRepository;
import PBL.view.jogo.LayoutCenarios;
import PBL.view.jogo.LayoutNPCs;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**Essa classe tem como objetivo administrar o sistema social e de dialogos do jogo*/

public class InteracaoService {

    private NpcRepository npcR;
    private Random random;
    private Jogo jogo;

    public InteracaoService(Jogo jogo){
        this.npcR = new NpcRepository();
        this.random = new Random();
        this.jogo = jogo;
    }

    public String conversarComNPC(Jogador jogador, NPC npc) throws TempoException {
        //aplica as mudanças de status
        npc.interagir(jogador);

        //se for um colega, puxa a lista de colegas
        if (npc instanceof Colega) {
            List<String> falas = npcR.carregarFalasColegas();
            int i = random.nextInt(falas.size());
            return falas.get(i);
        }

        //se for um professor puxa a lista de professores
        else if (npc instanceof Professor) {
            List<String> falas = npcR.carregarFalasProfessores();
            int i = random.nextInt(falas.size());
            return falas.get(i);
        }

        return "...";
    }

    //passa a lógica de rejeição/aceitação do contato para o próprio NPC
    public String tentarPegarContato(Jogador jogador, NPC npc) throws TempoException {
        return npc.pedirContato(jogador);
    }

    public List<String> getNomesContatosCelular() {
        return this.jogo.getJogador().getCelular().getContatos();
    }

    public List<String> getNomesColegasNosContatos() {
        List<String> todosContatos = getNomesContatosCelular();
        List<String> apenasColegas = new ArrayList<>();
        NpcRepository repo = new NpcRepository();

        for (Colega c : repo.carregarColegas()) {
            if (todosContatos.contains(c.getNome())) {
                apenasColegas.add(c.getNome());
            }
        }
        return apenasColegas;
    }

    public Colega buscarColegaPorNome(String nome) {
        return npcR.carregarColegas().stream().filter(c ->
                c.getNome().equals(nome)).findFirst().orElse(null);
    }

    public List<String> getHistoricoTarefasCelular() {
        List<String> historico = new ArrayList<>();
        for (PBL.model.model.Celular.Registro reg : this.jogo.getJogador().getCelular().getHistoricoAtividades()) {
            historico.add(reg.getTexto());
        }
        java.util.Collections.reverse(historico);
        return historico;
    }

    private NPC buscarNPCPorNome(String nomeNPC) {
        for (Animal a : npcR.carregarAnimais()) if (a.getNome().equals(nomeNPC)) return a;
        for (Professor p : npcR.carregarProfessores()) if (p.getNome().equals(nomeNPC)) return p;
        for (Colega c : npcR.carregarColegas()) if (c.getNome().equals(nomeNPC)) return c;
        for (Funcionario f : npcR.carregarFuncionarios()) if (f.getNome().equals(nomeNPC)) return f;
        return null;
    }

    public boolean interagirComPet(String nomePet) throws JogoException, PBL.exception.DesmaioException {
        NPC npc = buscarNPCPorNome(nomePet);
        if (npc == null) throw new JogoException("Pet não encontrado.");

        //salva a saúde antes da interação
        int saudeAntes = this.jogo.getJogador().getSaude().getValor();
        npc.interagir(this.jogo.getJogador());
        int saudeDepois = this.jogo.getJogador().getSaude().getValor();

        if (saudeDepois <= 0) {
            this.jogo.getJogador().getEnergia().setValor(20);
            this.jogo.getJogador().getSaude().setValor(20);
            throw new PBL.exception.DesmaioException("Você sofreu um ataque de " + nomePet + " e apagou. A equipe médica te atendeu.");
        }

        return saudeDepois < saudeAntes;
    }

    public String getProfessorDaMateria(String nomeMateria) {

        for (Professor p : npcR.carregarProfessores()) {
            for (String d : p.getMaterias()) {
                if (d.equals(nomeMateria)) {
                    return p.getNome();
                }
            }
        }
        return "Ana Lúcia";
    }

    public String conversarComNPCString(String nomeNPC) throws JogoException {
        NPC npc = buscarNPCPorNome(nomeNPC);
        if (npc == null) throw new JogoException("NPC não encontrado.");
        return conversarComNPC(this.jogo.getJogador(), npc);
    }
    public String pedirContatoNPCString(String nomeNPC) throws JogoException {
        NPC npc = buscarNPCPorNome(nomeNPC);
        if (npc == null) throw new JogoException("NPC não encontrado.");
        return tentarPegarContato(this.jogo.getJogador(), npc);
    }
    public boolean isNPCAnimal(String nomeNPC) {
        return buscarNPCPorNome(nomeNPC) instanceof Animal;
    }

    public boolean isNPCProfessor(String nomeNPC) {
        return buscarNPCPorNome(nomeNPC) instanceof Professor;
    }
    public boolean isNPCFuncionario(String nomeNPC) {
        return buscarNPCPorNome(nomeNPC) instanceof Funcionario;
    }

    public int getNivelAmizadeNPC(String nomeNPC) {
        return this.jogo.getJogador().getCelular().getNivelAmizade(nomeNPC);
    }
}