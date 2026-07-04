package PBL.model.service;

import PBL.model.model.Jogo;
import PBL.model.model.Local;
import PBL.model.repository.NpcRepository;

import java.util.*;

public class JogadorService {
    private Jogo jogo;

    public JogadorService(Jogo jogo){
        this.jogo = jogo;
    }

    public Map<String, Integer> getAtributosJogador() {
        Map<String, Integer> atributos = new LinkedHashMap<>();
        var jogador = this.jogo.getJogador();
        atributos.put("Energia", jogador.getEnergia().getValor());
        atributos.put("Saúde", jogador.getSaude().getValor());
        atributos.put("Motivação", jogador.getMotivacao().getValor());
        atributos.put("Conhecimento", jogador.getConhecimento().getValor());
        atributos.put("Desempenho Acad.", jogador.getDesempenhoAcademico().getValor());
        return atributos;
    }

    public List<String> getNomesConexoesLocalAtual() {
        List<String> nomes = new ArrayList<>();
        for (Local local : this.jogo.getJogador().getLocalizacao().getConexoes()) {
            nomes.add(local.getNome());
        }
        return nomes;
    }

    public void viajarPara(String nomeDestino) {
        for (Local local : this.jogo.getJogador().getLocalizacao().getConexoes()) {
            if (local.getNome().equals(nomeDestino)) {
                this.jogo.getJogador().setLocalizacao(local);
                break;
            }
        }
    }

    public void forcarTeleporte(String nomeDestino) {
        //faz uma varredura nas conexoes do mapa a partir de onde o jogador está
        Set<Local> visitados = new HashSet<>();
        Queue<Local> fila = new LinkedList<>();
        fila.add(this.jogo.getJogador().getLocalizacao());

        while (!fila.isEmpty()) {
            Local atual = fila.poll();
            if (atual.getNome().equals(nomeDestino)) {
                this.jogo.getJogador().setLocalizacao(atual);
                return;
            }
            visitados.add(atual);
            if (atual.getConexoes() != null) {
                for (Local vizinho : atual.getConexoes()) {
                    if (!visitados.contains(vizinho)) fila.add(vizinho);
                }
            }
        }
    }
}
