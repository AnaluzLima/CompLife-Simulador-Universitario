package PBL.view.jogo;

import PBL.controller.GameplayFacade;
import PBL.controller.SaveFacade;
import PBL.controller.jogo.*;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import PBL.view.transicoes.TransicaoGeralView;
import PBL.view.transicoes.TransicaoProvaView;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**Singleton
 * View principal do jogo que coordena a injeção de dependências entre controladores e view-parts, gerenciando o estado visual da cena principal*/

public class JogoView {

    @FXML private CenarioView cenarioController;
    @FXML private HudView hudController;
    @FXML private CelularView celularController;
    @FXML private DialogoView dialogoNPCController;
    @FXML private PopUpsView popupsController;
    @FXML private TransicaoGeralView transicaoController;

    private AnimacaoView animacao;
    private PontoInteresseView pontoInteresseView;

    private CelularController celularLogic;
    private AtividadeController atividadeLogic;
    private SemestreController semestreLogic;
    private ProvaController provaLogic;
    private DialogoController dialogoLogic;
    private HudController hudLogic;

    private boolean jogoPausado = false;
    private boolean minigameAtivo = false;

    private static JogoView instance;
    public static JogoView getInstance() { return instance; }

    @FXML
    public void initialize() {
        instance = this;
        this.animacao = new AnimacaoView();
        this.pontoInteresseView = new PontoInteresseView();

        this.celularLogic = new CelularController(celularController,
                () -> hudController.atualizarFundoHUD("celular"),
                () -> hudController.atualizarFundoHUD("normal"),
                this::carregarCenarioAtual
        );
        celularController.setController(celularLogic);

        this.atividadeLogic = new AtividadeController(transicaoController, this::bloquearHud, this::restaurarHud, this::carregarCenarioAtual,
                () -> hudLogic.atualizarHud(), this::animarDesmaio, this::prepararCenaSalaDeAula,
                dados -> popupsController.exibirDadosEventoOuErroOcorrente(dados)
        );
        popupsController.setAtividadeController(atividadeLogic);
        popupsController.setEventosSistema(this::alternarPause, this::abrirConfiguracoes, this::salvarJogoAtual, this::confirmarSairSalvar, this::sairSemSalvar, this::restaurarHud);

        this.dialogoLogic = new DialogoController(dialogoNPCController,
                () -> { bloquearHud(); celularLogic.forcarFechamento(); },
                this::restaurarHud, this::animarDesmaio, this::mostrarErro,
                (nomeAtiv, acompanhante) -> atividadeLogic.prepararAtividade(nomeAtiv, null, acompanhante)
        );
        dialogoNPCController.setController(dialogoLogic);
        dialogoNPCController.setPopupsPet(popupsController.getPopupVoidPet(), popupsController.getLblTituloVoidPet(), popupsController.getLblConsqVoidPet(), popupsController.getPopupWarningPet(), popupsController.getLblTituloWarningPet(), popupsController.getLblConsqWarningPet());

        this.semestreLogic = new SemestreController(null, this::bloquearHud, this::mostrarErro, this::exibirTelaDeNotas);
        this.provaLogic = new ProvaController(this::bloquearHud, this::restaurarHud, this::carregarMinigameHardware, this::carregarMinigameTexto,
                this::carregarMinigameMatematica, this::carregarMinigameSoftware, this::removerMinigameAtivo, semestreLogic::finalizarSemestre, this::exibirTransicaoEntreProvas,
                FimSemestre::exibirBoletimEFormatura);

        semestreLogic.setProvaController(provaLogic);

        this.hudLogic = new HudController(hudController, this::viajarComTransicao,
                atividade -> popupsController.interceptarAcaoAtividade(atividade),
                () -> celularLogic.abrirCelular(), this::iniciarAnimacaoSemana);

        hudController.setController(hudLogic);
        popupsController.setHud(hudController);

        carregarCenarioAtual();
        hudLogic.atualizarHud();

        Platform.runLater(() -> {
            configurarRastreamentoDeMouse();
            configurarTeclasAtalho();
        });
    }

    private void configurarRastreamentoDeMouse() {
        if (cenarioController.getPaneMundo() == null) return;
        cenarioController.getPaneMundo().setOnMouseMoved(e -> {
            if (!jogoPausado) animacao.direcaoSprite(e.getX(), e.getY(), cenarioController.getContainerJogador());
        });
        cenarioController.getPaneMundo().setOnMouseClicked(e -> {
            if (isTelaBloqueadaPorPopup()) e.consume();
            else if (hudController.isPainelLateralVisivel()) hudController.fecharPainelLateral();
        });
    }

    private void configurarTeclasAtalho() {
        if (cenarioController.getPaneMundo().getScene() == null) return;
        cenarioController.getPaneMundo().getScene().setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE && !isTelaBloqueadaPorPopup()) {
                if (celularLogic.isCelularVisivel()) celularLogic.fecharCelular();
                else if (hudLogic.isAtributosAbertos()) hudLogic.alternarAtributos();
                else if (hudLogic.isPainelLateralVisivel()) hudLogic.fecharPainelLateral();
                else alternarPause();
            }
        });
    }

    private void alternarPause() {
        jogoPausado = !jogoPausado;
        if (jogoPausado) {
            dialogoLogic.fecharDialogo();
            animacao.pausarAnimacao();
            GerenciadorDeAudio.getInstance().pausarMusica();
            bloquearHud();
            popupsController.abrirPause();
        } else {
            animacao.retomarAnimacao();
            GerenciadorDeAudio.getInstance().continuarMusica();
            restaurarHud();
            popupsController.fecharPause();
        }
    }

    private void carregarCenarioAtual() {
        cenarioController.renderizarAmbienteAtual(animacao, pontoInteresseView, hudLogic, npcClicado -> dialogoLogic.abrirDialogo(npcClicado));
        if (this.minigameAtivo) bloquearHud(); else restaurarHud();
    }

    public void carregarCenarioAtualPublico() {
        carregarCenarioAtual();
        hudLogic.atualizarHud();
        hudLogic.forcarFechamentoAtributos();
        celularLogic.forcarFechamento();
        hudLogic.fecharPainelLateral();
    }

    private void viajarComTransicao(String nomeDestino) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        hudLogic.fecharPainelLateral();
        transicaoController.animarTransicaoSala(() -> {
            GameplayFacade.getInstance().viajarPara(nomeDestino);
            hudLogic.forcarFechamentoAtributos();
            carregarCenarioAtual();
        });
    }

    private void prepararCenaSalaDeAula(String materiaPendente, Runnable aoFinalizarAula) {
        transicaoController.animarTransicaoRapida(() -> {
            pontoInteresseView.limparBotoes(cenarioController.getPaneMundo());
            bloquearHud();
            String localAtual = GameplayFacade.getInstance().getNomeLocalAtual();
            double tamJogador = localAtual.equals("LEDS") ? 253.0 : 145.0;
            double posXJogador = localAtual.equals("LEDS") ? 513.0 : 208.0;
            double posYJogador = localAtual.equals("LEDS") ? 435.0 : 182.0;
            double tamProf = localAtual.equals("LEDS") ? 235.0 : 142.0;
            double posXProf = localAtual.equals("LEDS") ? 909.0 : 709.0;
            double posYProf = localAtual.equals("LEDS") ? 273.0 : 152.0;

            if (localAtual.equals("LEDS")) cenarioController.setImagem(LayoutCenarios.getVisualCenario(localAtual).caminhoImagem);
            else cenarioController.setImagem("/resources/Locais/Sala.png");

            cenarioController.getContainerJogador().setPrefSize(tamJogador, tamJogador);
            cenarioController.getContainerJogador().setLayoutX(posXJogador);
            cenarioController.getContainerJogador().setLayoutY(posYJogador);
            animacao.redimensionarJogador(tamJogador);

            String nomeProf = GameplayFacade.getInstance().getProfessorDaMateria(materiaPendente);
            List<LayoutNPCs.DadosNPC> profNaSala = new ArrayList<>();
            profNaSala.add(new LayoutNPCs.DadosNPC(nomeProf, posXProf, posYProf, tamProf, "/resources/skins/Professores/" + nomeProf.toLowerCase().replace(" ", "") + "0.png"));
            animacao.renderizarNPCs(cenarioController.getPaneMundo(), profNaSala, n -> {});
        }, () -> {
            javafx.animation.PauseTransition espera = new javafx.animation.PauseTransition(javafx.util.Duration.millis(1500));
            espera.setOnFinished(e -> { if (aoFinalizarAula != null) aoFinalizarAula.run(); });
            espera.play();
        });
    }

    private void iniciarAnimacaoSemana() {
        popupsController.abrirPopupConfirmacao("Tem certeza que deseja começar a semana de provas e avançar de semestre?", () -> {
            popupsController.fecharPopupConfirmacaoGeral();
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_INICIAR);

            if (GameplayFacade.getInstance().isUniversidadeEmGreve()) {
                transicaoController.animarFeedback("SEMESTRE ENCERRADO", "Devido à greve, as avaliações deste período foram canceladas.", false, () -> semestreLogic.finalizarSemestre());
                return;
            }
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/PBL/view/fxmls/transicoes/Provas.fxml"));
                Parent root = loader.load();
                TransicaoProvaView ctrl = loader.getController();
                ctrl.setAoTerminar(() -> {
                    GerenciadorDeTelas.getInstance().removerCena(GerenciadorDeTelas.T_PROVA);
                    Platform.runLater(() -> semestreLogic.iniciarSemanaDeProvas());
                });
                GerenciadorDeTelas.getInstance().adicionarCenaComScene(GerenciadorDeTelas.T_PROVA, new Scene(root, 1280, 720));
                GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.T_PROVA);
                ctrl.iniciar();
            } catch (IOException e) {
                semestreLogic.iniciarSemanaDeProvas();
            }
        }, () -> {
            popupsController.fecharPopupConfirmacaoGeral();
            hudController.mostrarHud();
        });
    }

    private void animarDesmaio(String mensagem) {
        transicaoController.animarDesmaio(() -> {
            GameplayFacade.getInstance().forcarTeleporte("Ponto de Ônibus");
            carregarCenarioAtual();
            hudLogic.atualizarHud();
            transicaoController.fecharFeedback();
            restaurarHud();
            mostrarErro(mensagem);
        });
    }

    public void mostrarErro(String mensagem) {
        popupsController.abrirPopupErro(mensagem);
    }

    public void carregarMinigameHardware(String diff, String inst) { exibirTelaMinigame("/PBL/view/fxmls/minigame/hardware_" + diff.toLowerCase().replace("á","a").replace("é","e").replace("í","i").replace("ó","o").replace("ú","u") + ".fxml", inst); }
    public void carregarMinigameTexto(String inst) { exibirTelaMinigame("/PBL/view/fxmls/minigame/texto.fxml", inst); }
    public void carregarMinigameMatematica(String inst) { exibirTelaMinigame("/PBL/view/fxmls/minigame/matematica.fxml", inst); }
    public void carregarMinigameSoftware(String inst) { exibirTelaMinigame("/PBL/view/fxmls/minigame/software.fxml", inst); }

    private void exibirTelaMinigame(String caminho, String inst) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PBL/view/fxmls/minigame/Minigames.fxml"));
            Parent root = loader.load();
            ((PBL.view.minigame.MinigamesView) loader.getController()).carregar(caminho, inst, provaLogic);
            GerenciadorDeTelas.getInstance().adicionarCenaComScene("MINIGAME", new Scene(root, 1280, 720));
            GerenciadorDeTelas.getInstance().trocarPara("MINIGAME");
            this.minigameAtivo = true;
            bloquearHud();
        }
        catch (IOException e) {
            GameplayFacade.getInstance().pularProvaNaoImplementada();
            provaLogic.executarProximaProvaDaFila();
        }
    }

    public void dispararCicloProvaSurpresa() { Platform.runLater(() -> this.provaLogic.executarProximaProvaDaFila()); }

    public void bloquearHud() { hudController.esconderHud(); celularLogic.forcarFechamento(); }
    public void restaurarHud() { if (!this.minigameAtivo && !atividadeLogic.isEmTransicao()) { hudController.mostrarHud(); transicaoController.fecharFeedback(); } }

    public boolean isTelaBloqueadaPorPopup() { return atividadeLogic.isEmTransicao() || popupsController.isQualquerPopupAberto() || dialogoNPCController.isVisivel() || this.minigameAtivo || transicaoController.isVisivel(); }

    public void abrirConfiguracoes() {
        try {
            GerenciadorDeTelas.getInstance().adicionarCena(GerenciadorDeTelas.CONFIGURACOES, "/PBL/view/fxmls/menu/Configuracoes.fxml");
            GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.CONFIGURACOES);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void salvarJogoAtual() {
        try {
            SaveFacade.getInstance().salvarJogoDaSessao();
        }
        catch (JogoException e) {
            mostrarErro(e.getMessage());
        }
    }

    public void confirmarSairSalvar() {
        try {
            salvarJogoAtual();
            executarSaidaDoJogo();
        }
        catch (JogoException j) {
            mostrarErro("Não foi possível salvar o jogo antes de sair: " + j.getMessage());
        }
    }

    public void sairSemSalvar() {
        try {
            executarSaidaDoJogo();
        }
        catch (JogoException j) {
            mostrarErro("Não foi possível sair do jogo: " + j.getMessage());
        }
    }

    public void executarSaidaDoJogo() throws JogoException {
        popupsController.fecharPause();
        SaveFacade.getInstance().fecharJogo();

        GerenciadorDeTelas.getInstance().removerCena(GerenciadorDeTelas.JOGO);
        GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.MENU);
        GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_MENU);
    }

    private void exibirTransicaoEntreProvas(String[] d) {
        try {
            GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_MINIGAME);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PBL/view/fxmls/transicoes/Provas.fxml"));
            Parent root = loader.load();
            GerenciadorDeTelas.getInstance().adicionarCenaComScene("TRANSICAO_ENTRE_PROVAS", new Scene(root, 1280, 720));
            GerenciadorDeTelas.getInstance().trocarPara("TRANSICAO_ENTRE_PROVAS");
            ((TransicaoProvaView) loader.getController()).transicaoEntreProvas(d[0], d[1], () -> {
                GerenciadorDeTelas.getInstance().removerCena("MINIGAME");
                Platform.runLater(() -> provaLogic.carregarProvaAtual(d[1], d[2], d[3]));
            });
        } catch (IOException e) {
            provaLogic.carregarProvaAtual(d[1], d[2], d[3]);
        }
    }

    public void removerMinigameAtivo() {
        GerenciadorDeTelas.getInstance().removerCena("MINIGAME");
        GerenciadorDeTelas.getInstance().removerCena("TRANSICAO_ENTRE_PROVAS");

        this.minigameAtivo = false;

        hudLogic.atualizarHud();
    }

    private void exibirTelaDeNotas() {
        try {
            GameplayFacade.getInstance().encerrarSemestreLetivo();
            FimSemestre.processarCenaMatriculaOuFormatura();
        }
        catch (JogoException e){
            mostrarErro("Erro ao processar fim de semestre: " + e.getMessage());
        }
    }

    public CelularController getCelularLogic() {
        return this.celularLogic;
    }
    public PopUpsView getPopupsController(){
        return this.popupsController;
    }
    public HudController getHudLogic(){
        return this.hudLogic;
    }

}