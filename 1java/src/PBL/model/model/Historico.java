package PBL.model.model;

import PBL.exception.MatriculaException;

import java.util.*;

/**Essa classe tem como objetivo ser o que vai definir o semestre do jogador*/

public class Historico {
    private int cargaHorariaTotal; //total de horas concluidas pelo jogador
    private static final int CARGA_HORARIA_FINAL = 2970; //carga horaria fixa maxima do curso
    private int cargaHorariaSemestre; //carga horaria do semestre que o jogador está cursando
    private List<Disciplina> cursando;
    private List<Disciplina> aprovadas;
    private List<Disciplina> pendentes;
    private boolean semestreGreve;

    //para poder calcular o score
    private double somaNotasGeral;
    private int totalDisciplinasCursadas;
    private double score;

    public Historico(){
        this.pendentes = new ArrayList<>();
        this.cursando = new ArrayList<>();
        this.aprovadas = new ArrayList<>();
        this.cargaHorariaTotal = 0;
        this.cargaHorariaSemestre = 0;
        this.semestreGreve = false;
        this.somaNotasGeral = 0;
        this.totalDisciplinasCursadas = 0;
        this.score = 0;

    }

    public double getScore() {
        return this.score;
    }

    public boolean isSemestreGreve() {
        return this.semestreGreve;
    }

    public void setSemestreGreve(boolean estado) {
        this.semestreGreve = estado;
    }

    public List<Disciplina> getCursando(){
        return this.cursando;
    }
    public List<Disciplina> getAprovadas(){
        return this.aprovadas;
    }
    public List<Disciplina> getPendentes(){
        return this.pendentes;
    }

    public void matricular(List<Disciplina> materiasSelecionadas) throws MatriculaException {
        int horas = this.cargaHorariaSemestre;

        for (Disciplina d : materiasSelecionadas) {
            horas += d.getCargaHoraria();

            //validação de pré-requisitos
            if (!podeCursarComSelecao(d, materiasSelecionadas)) {
                throw new MatriculaException("Você não tem os pré-requisitos para cursar " + d.getNome() + ".");
            }

            //validação de co-requisitos
            for (Disciplina co : d.getCoRequisitos()) {
                boolean coRequisitoAprovado = false;
                boolean coRequisitoSelecionado = false;

                //verifica se já passou
                for (Disciplina aprovada : this.aprovadas) {
                    if (aprovada.getNome().equalsIgnoreCase(co.getNome())) {
                        coRequisitoAprovado = true;
                        break;
                    }
                }

                //verifica se marcou agora
                if (!coRequisitoAprovado) {
                    for (Disciplina selecionada : materiasSelecionadas) {
                        if (selecionada.getNome().equalsIgnoreCase(co.getNome())) {
                            coRequisitoSelecionado = true;
                            break;
                        }
                    }
                }

                if (!coRequisitoAprovado && !coRequisitoSelecionado) {
                    throw new MatriculaException("Para cursar " + d.getNome() + ", você precisa selecionar também " + co.getNome() + " (Co-requisito).");
                }
            }
        }

        if (horas > 600) {
            throw new MatriculaException("Carga horária máxima do semestre excedida! O limite é de 600h.");
        }

        //efetivando a matricula
        for (Disciplina d : materiasSelecionadas) {
            this.cursando.add(d);

            // Remove da lista de pendentes pelo nome
            Disciplina pendenteParaRemover = null;
            for(Disciplina pendente : this.pendentes) {
                if(pendente.getNome().equalsIgnoreCase(d.getNome())) {
                    pendenteParaRemover = pendente;
                    break;
                }
            }
            if(pendenteParaRemover != null) {
                this.pendentes.remove(pendenteParaRemover);
            }

            this.cargaHorariaSemestre += d.getCargaHoraria();
        }
    }

    public boolean podeCursar(Disciplina materia) {
        return podeCursarComSelecao(materia, new ArrayList<>());
    }

    public boolean podeCursarComSelecao(Disciplina materia, List<Disciplina> selecionadas) {
        for(Disciplina d : this.aprovadas) {
            if(d.getNome().equalsIgnoreCase(materia.getNome())) return false;
        }

        for(Disciplina d : this.cursando) {
            if(d.getNome().equalsIgnoreCase(materia.getNome())) return false;
        }

        if (this.cargaHorariaTotal < (materia.getPreRequisitoTempo() / 100.0 * CARGA_HORARIA_FINAL)) {
            return false;
        }

        //validação de pré-requisitos
        for (Disciplina pre : materia.getPreRequisitos()) {
            boolean preAprovado = false;
            boolean preSelecionado = false;

            for (Disciplina aprovada : this.aprovadas) {
                if (aprovada.getNome().equalsIgnoreCase(pre.getNome())) {
                    preAprovado = true;
                    break;
                }
            }

            if (!preAprovado && selecionadas != null) {
                for (Disciplina selecionada : selecionadas) {
                    if (selecionada.getNome().equalsIgnoreCase(pre.getNome())) {
                        preSelecionado = true;
                        break;
                    }
                }
            }

            if (!preAprovado && !preSelecionado) {
                return false;
            }
        }
        return true;
    }

    public void fimSemestre(){
        //pega todas as materias que o jogador está cursando, verifica a nota, e o aprova ou reprova
        for (Disciplina d : this.cursando) {
            this.somaNotasGeral += d.getNota();
            this.totalDisciplinasCursadas++;

            if (d.getNota() >= 7) {
                this.aprovadas.add(d); //adiciona a matéria em aprovadas
                this.cargaHorariaTotal += d.getCargaHoraria(); //soma a carga horaria da matéria a carga horaria total
            }
            else {
                //se o jogador não foi aprovado, todos os atributos da disciplina são resetados
                d.setNota(0);
                d.setDesempenho(0);
                d.setProvaFeita(false);
                d.setMilagreAcademico(false);
                this.pendentes.add(d);
            }
        }

        //calcula a média para atualizar o score
        if(this.totalDisciplinasCursadas > 0){
            this.score = this.somaNotasGeral / this.totalDisciplinasCursadas;
        }

        this.cursando.clear(); //limpa a grade de materias sendo cursadas
        this.cargaHorariaSemestre = 0;
        this.semestreGreve = false;

    }

    public boolean isFormado() {
        return this.cursando.isEmpty() && this.pendentes.isEmpty();
    }

    public int getCargaHorariaTotal(){
        return this.cargaHorariaTotal;
    }
    public int getCargaHorariaFinal(){
        return CARGA_HORARIA_FINAL;
    }
}

