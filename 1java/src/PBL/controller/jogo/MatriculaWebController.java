package PBL.controller.jogo;

import PBL.controller.GameplayFacade;
import PBL.controller.SaveFacade;
import PBL.exception.JogoException;
import PBL.exception.MatriculaException;
import PBL.view.jogo.MatriculaWebView;
import java.util.ArrayList;
import java.util.List;

/**Controla o processo de matrícula do jogador, gerenciando a seleção de disciplinas, validação de pré-requisitos e carga horária acadêmica.*/

public class MatriculaWebController {
    private final MatriculaWebView view;

    private final List<String> selecionadas = new ArrayList<>();
    private int cargaHorariaTotal = 0;

    public MatriculaWebController(MatriculaWebView view) {
        this.view = view;
    }

    //metodo para incializar toda a grade de materias com suas opções
    public void iniciar() {
        this.selecionadas.clear();
        this.cargaHorariaTotal = 0;

        view.prepararGrade();

        for (String d : GameplayFacade.getInstance().obterTodasDisciplinasGrade()) {
            if (GameplayFacade.getInstance().jogadorJaAprovouMateria(d)) {
                view.adicionarCard(d, "APROVADA");
            } else if (!GameplayFacade.getInstance().jogadorPodeCursarMateria(d)) {
                view.adicionarCard(d, "BLOQUEADA");
            } else {
                view.adicionarCard(d, "DISPONIVEL");
            }
        }
        atualizarResumo();
    }

    //se selecionou uma disciplina, marca, se clicou na mesma de novo, desmarca
    public void alternarDisciplina(String d) {
        if (GameplayFacade.getInstance().jogadorJaAprovouMateria(d) || !GameplayFacade.getInstance().jogadorPodeCursarMateria(d)) {
            return;
        }

        //carga horaria da disciplina selecionada
        int ch = GameplayFacade.getInstance().obterCargaHorariaMateria(d);

        //se a disciplina que o jogador clicou ja tava selecionada
        if (selecionadas.contains(d)) {
            selecionadas.remove(d); //desmarca
            cargaHorariaTotal -= ch; //remove a carga horaria
            view.atualizarEstiloCard(d, "DISPONIVEL"); //muda o estado
        } //se não estava selecionada
        else {
            //verifica se atingiu a carga horaria maxima
            if (cargaHorariaTotal + ch > 600) {
                view.exibirErro("Limite de 600h atingido!");
                return;
            }
            selecionadas.add(d); //marca
            cargaHorariaTotal += ch; //adiciona a carga horaria
            view.atualizarEstiloCard(d, "SELECIONADA"); //muda o estado
        }
        atualizarResumo(); //atualiza as infos
    }

    //painel de infos na lateral
    private void atualizarResumo() {
        view.atualizarPainelResumo(selecionadas.size(), cargaHorariaTotal);
    }

    //se clicou em finalizar
    public void finalizarMatricula() {
        try {
            GameplayFacade.getInstance().efetivarMatriculaPorNomes(selecionadas); //cadastras as materias
            view.concluirMatricula(GameplayFacade.getInstance().getSemestreAtualJogador());
            SaveFacade.getInstance().salvarJogoAtual(); //salva o jogo depois de finalizar

        }
        catch (JogoException e) {
            if(e instanceof  MatriculaException){
                view.exibirErro(e.getMessage());
            }
        }
    }
}