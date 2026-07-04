package PBL.model.model;

import PBL.model.model.personagens.NPC;

import java.util.*;

/**Essa classe tem como objetivo armazenar os contatos dos NPCs que o jogador salvar para conseguir encontra-los com facilidade depois,
 * ver o histórico de atividades realizadas pelo jogador e o seu score.
 * A parte de visualização do histórico será feita no controller*/

public class Celular {
    private Set<String> contatos; //lista de contatos do jogador
    private List<Registro> historicoAtividades; //historico das atividades feitas
    private Map<String, Integer> nivelAmizade;

    public Celular() {
        this.contatos = new HashSet<>();
        this.historicoAtividades = new ArrayList<>();
        this.nivelAmizade = new HashMap<>();
    }

    public List<String> getContatos(){
        return new ArrayList<String>(contatos);
    }

    public List<Registro> getHistoricoAtividades(){
        return new ArrayList<>(historicoAtividades);
    }

    public boolean adicionarContato(NPC npc) {
        return this.contatos.add(npc.getNome());
    }


    public static class Registro { //classe interna registrar as atividade do jogador
        private String texto;

        public Registro(String texto, int tempo) {
            this.texto = texto;
        }

        public String getTexto() {
            return texto;
        }

    }

    public void adicionarRegistro(String texto) {
        this.historicoAtividades.add(new Registro(texto, 0));
    }

    public int getNivelAmizade(String nomeNpc) {
        return this.nivelAmizade.getOrDefault(nomeNpc, 0); //se não conhecer, é 0
    }

    public void modificarAmizade(String nomeNpc, int valor) {
        int amizadeAtual = getNivelAmizade(nomeNpc);
        int novaAmizade = amizadeAtual + valor;

        // Trava entre 0 e 10
        if (novaAmizade < 0) novaAmizade = 0;
        if (novaAmizade > 10) novaAmizade = 10;

        this.nivelAmizade.put(nomeNpc, novaAmizade);
    }
}