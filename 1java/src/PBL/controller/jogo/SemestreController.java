package PBL.controller.jogo;

import PBL.controller.GameplayFacade;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import PBL.view.jogo.JogoView;

import java.util.function.Consumer;

/**Gerencia a transição entre semestres, processando o fechamento de notas e coordenando a preparação para o próximo período.*/

public class SemestreController {

    private final Consumer<String> aoMostrarErro;
    private final Runnable aoBloquearHud;
    private final Runnable aoFinalizarSemestreVisual;
    private ProvaController provaController;

    public SemestreController(ProvaController provaController, Runnable aoBloquearHud, Consumer<String> aoMostrarErro, Runnable aoFinalizarSemestreVisual) {

        this.provaController = provaController;
        this.aoBloquearHud = aoBloquearHud;
        this.aoMostrarErro = aoMostrarErro;
        this.aoFinalizarSemestreVisual = aoFinalizarSemestreVisual;
    }

    //chamado quando o jogador clica em "Avançar Semestre" no JogoView
    //roda a transição e depois começa as provas
    public void iniciarSemanaDeProvas() {
        try {
            GameplayFacade.getInstance().prepararFilaDeProvas();
            aoBloquearHud.run();
            provaController.executarProximaProvaDaFila();
        }
        catch (JogoException e) {
            aoMostrarErro.accept(e.getMessage());
        }
    }

    //chamado quando não tem maais prova na fila
    public void finalizarSemestre() {
        try {
            aoFinalizarSemestreVisual.run();
        }
        catch (Exception e) {
            aoMostrarErro.accept(e.getMessage());
        }
    }

    public void setProvaController(ProvaController provaController) {
        this.provaController = provaController;
    }

    //metodo para ver de qual semestre é cada materia
    //confesso que fiz isso por preguiça de mudar o repository......
    public static int descobrirSemestre(String nome) {
        if (nome.matches("Tópicos de Formação Humanística|MI Algoritmos|Introdução à Engenharia de Computação|Algoritmos e Programação I|Introdução ao Cálculo|Introdução à Eletrônica|Produção de Textos Técnicos e Acadêmicos")) return 1;
        if (nome.matches("Cálculo Diferencial e Integral I E|Estrutura de Dados|Tópicos de Formação Complementar|Circuitos Digitais|MI Projeto de Circuitos Digitais")) return 2;
        if (nome.matches("Química Geral e de Materiais|Álgebra Vetorial e Geometria Analítica|Cálculo Diferencial e Integral II E|Estruturas Discretas|MI Programação|Algoritmos e Programação II")) return 3;
        if (nome.matches("Equações Diferenciais I E|Física I|Arquitetura de Computadores|Sistemas Operacionais|MI Sistemas Digitais")) return 4;
        if (nome.matches("Álgebra Linear I E|Física III|Redes de Computadores|MI Concorrência e Conectividade|Probabilidade e Estatística I-E")) return 5;
        if (nome.matches("Banco de Dados|MI Engenharia de Software|Empreendedorismo I|Engenharia de Software|Métodos Computacionais|Circuitos Elétricos")) return 6;
        if (nome.matches("Sinais e Sistemas|MI Projetos de Circuitos Eletrônicos|Eletrônica Geral")) return 7;
        if (nome.matches("Ética em Computação|Processamento Digital de Sinais|MI Processamento Digital de Sinais|Metodologia da Pesquisa e Desenvolvimento em Engenharia de Computação|Eletrônica para Processamento Digital de Sinais")) return 8;
        if (nome.matches("Linguagens Formais e Compiladores|Análise e Projeto de Algoritmos|Trabalho de Conclusão de Curso I|Extensão em Computação I")) return 9;
        if (nome.matches("Estágio|Trabalho de Conclusão de Curso II|Extensão em Computação II")) return 10;
        return 1;
    }
}