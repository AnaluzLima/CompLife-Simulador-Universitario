package PBL.controller.jogo;

import PBL.controller.GameplayFacade;
import PBL.exception.DesmaioException;
import PBL.exception.JogoException;
import PBL.view.jogo.JogoView;
import PBL.view.transicoes.TransicaoGeralView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Gerencia a execução das atividades acadêmicas e sociais do jogador, coordenando o fluxo de estados, transições e eventos gerados.*/

public class AtividadeController {

    private final TransicaoGeralView transicao;

    //callbacks
    private final Runnable aoIniciarAtividade;    //esconde hud e fecha panes
    private final Runnable aoFinalizarAtividade;  //restaura hud
    private final Runnable aoRecarregarCenario;
    private final Runnable aoRecarregarHud;
    private final Consumer<String> aoAnimarDesmaio;
    private final BiConsumer<String, Runnable> aoPreparaSalaDeAula;
    private final Consumer<String[]> aoDispararErroNoPopup;

    //variaveis de estado da atividade
    private String atividadePendente = null;
    private String materiaPendente = null;
    private String acompanhantePendente = null;
    private boolean emTransicao = false;
    private boolean redirecionarParaProvaSurpresa = false;

    //fila de eventos ja que mais de um evento pode ser disparado de uma vez
    private List<String[]> filaDeEventos = new ArrayList<>();

    //titulo e consequencias da atividade atual
    private String tituloAtual = null;
    private String consqAtual  = null;

    public AtividadeController(TransicaoGeralView transicao, Runnable aoIniciarAtividade,
            Runnable aoFinalizarAtividade, Runnable aoRecarregarCenario, Runnable aoRecarregarHud,
            Consumer<String> aoAnimarDesmaio, BiConsumer<String, Runnable> aoPreparaSalaDeAula, Consumer<String[]> aoDispararErroNoPopup) {

        this.transicao = transicao;
        this.aoIniciarAtividade = aoIniciarAtividade;
        this.aoFinalizarAtividade = aoFinalizarAtividade;
        this.aoRecarregarCenario = aoRecarregarCenario;
        this.aoRecarregarHud = aoRecarregarHud;
        this.aoAnimarDesmaio = aoAnimarDesmaio;
        this.aoPreparaSalaDeAula = aoPreparaSalaDeAula;
        this.aoDispararErroNoPopup = aoDispararErroNoPopup;
    }

    //preparar atividade com acompanhante
    public String[] prepararAtividade(String nomeAtividade, String materia, String acompanhante) {
        this.atividadePendente = nomeAtividade;
        this.materiaPendente = materia;
        this.acompanhantePendente = acompanhante;

        String[] detalhes = GameplayFacade.getInstance().getDetalhesAtividade(nomeAtividade, materia, acompanhante);
        //nome
        this.tituloAtual = detalhes[0];
        //consequencia
        this.consqAtual  = detalhes[2];

        aoIniciarAtividade.run(); //JogoView esconde hud e fecha panes
        return detalhes;
    }

    //preparar atividade sem acompanhante
    public String[] prepararAtividade(String nomeAtividade, String materia) {
        return prepararAtividade(nomeAtividade, materia, "Sozinho");
    }

    //se o jogador clicar em confirmar
    public void confirmarAtividade() {
        if (atividadePendente == null) return;

        try {
            this.emTransicao = true;
            this.filaDeEventos = GameplayFacade.getInstance().executarAtividadeFormatada(atividadePendente, materiaPendente, acompanhantePendente);

            aoRecarregarHud.run();
            JogoView.getInstance().getPopupsController().fecharPopupConfirmacao();

            //a transição é diferente pra assistir a aula
            if (atividadePendente.equals("Assistir Aula")) {
                aoPreparaSalaDeAula.accept(materiaPendente, () -> transicao.iniciarTransicaoFeedback(tituloAtual, consqAtual, this::processarProximoEvento));

            } //se não é aula, roda a transição normal
            else {
                transicao.iniciarTransicaoFeedback(tituloAtual, consqAtual, this::processarProximoEvento);
            }

        } catch (JogoException e) {
            this.emTransicao = false;
            JogoView.getInstance().getPopupsController().fecharPopupConfirmacao();

            //se o jogador desmaiou
            if (e instanceof DesmaioException) {
                //lança a animação de desmaio
                aoAnimarDesmaio.accept(e.getMessage());
            }
            else {
                aoDispararErroNoPopup.accept(new String[]{"ERRO", e.getMessage()});
            }
        }
    }

    //se o jogador apertou em cancelar a atividade
    public void cancelarAtividade() {
        limparEstadoAtividade();
        aoFinalizarAtividade.run();
    }

    //pode ser que, ao rodar uma atividade, dispare mais de um evento ao mesmo tempo
    public void processarProximoEvento() {
        if (!filaDeEventos.isEmpty()) {
            String[] dadosEvento = filaDeEventos.remove(0);

            if (dadosEvento[0].equalsIgnoreCase("Prova Surpresa")) {
                //verifica se a prova dessa matéria já foi concluída
                boolean jaFezProva = GameplayFacade.getInstance().isProvaConcluida(materiaPendente);

                if (jaFezProva) { //se o jogador já fez a prova surpresa da matera, o evento não roda de novo
                    processarProximoEvento();
                    return;
                }

                //se não fez a prova ainda, vai ter que fazer hehehe
                this.redirecionarParaProvaSurpresa = true;
            }

            aoDispararErroNoPopup.accept((dadosEvento));
        }
        else {
            //fila vazia encerrada e da o feedback final
            aoRecarregarCenario.run();
            transicao.animarFeedback(tituloAtual, consqAtual, true, this::encerrarAtividadeLimpamente);
        }
    }

    public void fecharErro() {
        JogoView.getInstance().getPopupsController().fecharPopupErro();

        if (!filaDeEventos.isEmpty()) {
            processarProximoEvento();
            return;
        }

        limparEstadoAtividade();
        aoFinalizarAtividade.run();
    }

    public void conferirFilaPosEvento() {
        if (filaDeEventos.isEmpty() && this.redirecionarParaProvaSurpresa) {
            aoRecarregarCenario.run();
            encerrarAtividadeLimpamente();
        }
        else {
            processarProximoEvento();
        }
    }

    private void encerrarAtividadeLimpamente() {
        //volta tudo pro estado inicial e roda o que tiver que rodar
        this.emTransicao = false;
        this.atividadePendente = null;

        if (this.redirecionarParaProvaSurpresa) {
            this.redirecionarParaProvaSurpresa = false;
            GameplayFacade.getInstance().prepararProvaSurpresa(materiaPendente);
            this.materiaPendente = null;
            this.acompanhantePendente = null;
            JogoView.getInstance().dispararCicloProvaSurpresa();
        } else {
            this.materiaPendente = null;
            this.acompanhantePendente = null;
            aoFinalizarAtividade.run();
        }
    }

    private void limparEstadoAtividade() {
        this.atividadePendente = null;
        this.materiaPendente = null;
        this.acompanhantePendente = null;
        this.emTransicao = false;
    }

    //se ta rolando transição
    public boolean isEmTransicao() {
        return emTransicao;
    }

    public List<String> obterMateriasCursando() {
        return GameplayFacade.getInstance().getNomesMateriasCursando();
    }

    public List<String> obterAulasDoLocal() {
        return GameplayFacade.getInstance().getNomesAulasNesteLocal();
    }

    public List<String> obterColegasDisponiveis() {
        return GameplayFacade.getInstance().getNomesColegasNosContatos();
    }

    public boolean conferirGreveUniversidade() {
        return GameplayFacade.getInstance().isUniversidadeEmGreve();
    }
}