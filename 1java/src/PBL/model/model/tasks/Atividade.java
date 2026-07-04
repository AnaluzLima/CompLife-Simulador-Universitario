package PBL.model.model.tasks;

import PBL.exception.JogoException;
import PBL.model.model.Jogador;
import PBL.model.model.evento.EventoAleatorio;

import java.util.ArrayList;
import java.util.List;

/**Essa classe é o molde para todas as demais atividades que podem ser executadas no campus*/

public abstract class Atividade {
    private String nome;
    private final String descricao;
    private String consequencia;
    private List<EventoAleatorio> eventosAcionados = new ArrayList<>();

    public Atividade(String nome, String descricao, String consequencia) {
        this.nome = nome;
        this.descricao = descricao;
        this.consequencia = consequencia;
    }

    public String getNome() {
        return this.nome;
    }
    protected void setNome(String newNome){
        this.nome = newNome;
    }
    public String getDescricao() {
        return this.descricao;
    }
    public String getConsequencia() {
        return this.consequencia;
    }

    public List<EventoAleatorio> getEventosAcionados() {
        return this.eventosAcionados;
    }
    protected void registrarEvento(EventoAleatorio evento) {
        this.eventosAcionados.add(evento);
    }
    protected void limparEventos() {
        this.eventosAcionados.clear();
    }

    public abstract void executar(Jogador jogador)throws JogoException;
}