package PBL.controller.jogo;

import PBL.controller.GameplayFacade;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import PBL.view.jogo.JogoView;
import PBL.view.transicoes.TransicaoProvaView;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**Coordena o fluxo das avaliações do semestre, gerenciando a fila de provas, a transição entre minigames e o encerramento do período letivo.*/

public class ProvaController {

    //callbacks
    private final Runnable aoBloquearHud;
    private final Runnable aoRestaurarHud;
    private final BiConsumer<String, String> aoCarregarMinigameHardware;
    private final Consumer<String> aoCarregarMinigameTexto;
    private final Consumer<String> aoCarregarMinigameMatematica;
    private final Consumer<String> aoCarregarMinigameSoftware;
    private final Runnable aoRemoverMinigame;
    private final Runnable aoFinalizarSemestre;
    private final Consumer<String[]> aoExibirTransicaoProva;
    private final Consumer<Runnable> aoExibirBoletimVisual;

    public ProvaController(Runnable aoBloquearHud, Runnable aoRestaurarHud, BiConsumer<String, String> aoCarregarMinigameHardware,
                           Consumer<String> aoCarregarMinigameTexto, Consumer<String> aoCarregarMinigameMatematica, Consumer<String> aoCarregarMinigameSoftware,
                           Runnable aoRemoverMinigame, Runnable aoFinalizarSemestre, Consumer<String[]> aoExibirTransicaoProva,
                           Consumer<Runnable> aoExibirBoletimVisual) {

        this.aoBloquearHud = aoBloquearHud;
        this.aoRestaurarHud = aoRestaurarHud;
        this.aoCarregarMinigameHardware = aoCarregarMinigameHardware;
        this.aoCarregarMinigameTexto = aoCarregarMinigameTexto;
        this.aoCarregarMinigameMatematica = aoCarregarMinigameMatematica;
        this.aoCarregarMinigameSoftware = aoCarregarMinigameSoftware;
        this.aoRemoverMinigame = aoRemoverMinigame;
        this.aoFinalizarSemestre = aoFinalizarSemestre;
        this.aoExibirTransicaoProva = aoExibirTransicaoProva;
        this.aoExibirBoletimVisual = aoExibirBoletimVisual;
    }

    //são realizadas uma sequencia de provas do semestre, então cria uma fila
    public void executarProximaProvaDaFila() {

        if (!GameplayFacade.getInstance().temProvaPendente()) {
            boolean existeMateriaSemProva = GameplayFacade.getInstance().getNomesMateriasCursando().stream().anyMatch(nomeMat -> !GameplayFacade.getInstance().isProvaConcluida(nomeMat));
            //se o semestre não acabou de verdade (era só prova surpresa), volta pro jogo normal
            if (existeMateriaSemProva) {
                GerenciadorDeAudio.getInstance().pararMusica();
                GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_JOGO);
                JogoView.getInstance().getPopupsController().fecharPopupConfirmacao();
                GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.JOGO);

                aoRemoverMinigame.run();
                aoRestaurarHud.run();

                JogoView.getInstance().carregarCenarioAtualPublico();
                return;
            }

            aoRemoverMinigame.run();

            //delega a exibição gráfica para a view
            aoExibirBoletimVisual.accept(() -> {
                GerenciadorDeAudio.getInstance().pararMusica();
                GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_JOGO);
                aoRestaurarHud.run();

                //roda quando o jogador clica em AVANÇAR dentro do boletim:
                aoFinalizarSemestre.run();
            });
            return;
        }

        //puxa a proxima prova da fila
        String[] dados = GameplayFacade.getInstance().obterDadosProvaAtual();
        aoBloquearHud.run();
        aoExibirTransicaoProva.accept(dados);
    }

    //metodo para ver qual o tipo de prova da materia
    public void carregarProvaAtual(String tipo, String dificuldade, String instrucao) {
        if (tipo.equals("Hardware")) {
            aoCarregarMinigameHardware.accept(dificuldade, instrucao);
        }
        else if (tipo.equals("Texto")) {
            aoCarregarMinigameTexto.accept(instrucao);
        }
        else if (tipo.equals("Matemática")) {
            aoCarregarMinigameMatematica.accept(instrucao);
        }
        else if (tipo.equals("Software")) {
            aoCarregarMinigameSoftware.accept(instrucao);
        }
        else {
            GameplayFacade.getInstance().pularProvaNaoImplementada();
            executarProximaProvaDaFila();
        }
    }

    //delega facade para mandar o model calcular as notas
    public void avaliarHardware(String origem, String destino) {
        GameplayFacade.getInstance().avaliarProvaHardwareAtual(origem, destino);
        executarProximaProvaDaFila();
    }
    public void avaliarTexto(String textoDigitado) {
        GameplayFacade.getInstance().avaliarProvaTextoAtual(textoDigitado);
        executarProximaProvaDaFila();
    }
    public void avaliarMatematica(String respostaDigitada, double segundosGastos) {
        GameplayFacade.getInstance().avaliarProvaMatematicaAtual(respostaDigitada, segundosGastos);
        executarProximaProvaDaFila();
    }
    public void avaliarSoftware(int indiceSelecionado, double segundosGastos) {
        GameplayFacade.getInstance().avaliarProvaSoftwareAtual(indiceSelecionado, segundosGastos);
        executarProximaProvaDaFila();
    }
}