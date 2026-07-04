package PBL.view.jogo;

import PBL.controller.jogo.AtividadeController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**Centraliza a lógica de exibição de todos os pop-ups do jogo, como confirmações, eventos aleatórios, seleções de matérias e mensagens de erro.*/

public class PopUpsView {
    @FXML private Pane overlayPopup;
    @FXML private StackPane popupAtividade;
    @FXML private Label labelTituloAtividade;
    @FXML private Label labelDescAtividade;
    @FXML private Label labelConsequencias;

    @FXML private StackPane popupEventoAleatorio;
    @FXML private Label labelEventoNome;
    @FXML private Label labelEventoDesc;

    @FXML private StackPane popupSelecaoMateria;
    @FXML private VBox vboxListaMaterias;
    @FXML private Label lblTituloSelecaoMateria;

    @FXML private StackPane popupErro;
    @FXML private Label labelMensagemErro;

    @FXML private StackPane popupVoidPet;
    @FXML private Label lblTituloVoidPet;
    @FXML private Label lblConsqVoidPet;
    @FXML private StackPane popupWarningPet;
    @FXML private Label lblTituloWarningPet;
    @FXML private Label lblConsqWarningPet;

    @FXML private Pane overlayPause;
    @FXML private VBox menuPause;
    @FXML private StackPane popupSalvar;
    @FXML private Label lblTextoSalvar;

    @FXML private StackPane popupConfirmacao;
    @FXML private Label lblTextoConfirmacao;

    private AtividadeController atividadeController;
    private HudView hud;
    private Runnable onContinuar;
    private Runnable onConfig;
    private Runnable onSalvar;
    private Runnable onConfirmarSairComSave;
    private Runnable onSairSemSave;
    private Runnable onFecharPet;

    private Runnable acaoConfirmarSim;
    private Runnable acaoConfirmarNao;

    public void setAtividadeController(AtividadeController controller) {
        this.atividadeController = controller;
    }
    public void setHud(HudView hud) {
        this.hud = hud;
    }

    public void interceptarAcaoAtividade(String nomeAtividade) {
        if (nomeAtividade.equalsIgnoreCase("Assistir Aula") && atividadeController.conferirGreveUniversidade()) {
            abrirPopupErro("A universidade está em greve! Não há professores nas salas de aula.");
            return;
        }

        if (nomeAtividade.equals("Estudar") || nomeAtividade.equals("Estudar em Casa")) {
            abrirSelecaoMateria(nomeAtividade, atividadeController.obterMateriasCursando());
        }
        else if (nomeAtividade.equals("Assistir Aula")) {
            List<String> aulas = atividadeController.obterAulasDoLocal();
            if (aulas.size() == 1) {
                String[] detalhes = atividadeController.prepararAtividade(nomeAtividade, aulas.get(0));
                abrirPopupConfirmacao(detalhes[0], detalhes[1], detalhes[2]);
            } else if (aulas.size() > 1) {
                abrirSelecaoMateria(nomeAtividade, aulas);
            }
        }
        else if (nomeAtividade.equals("Sair para se divertir")) {
            abrirSelecaoAcompanhante(nomeAtividade, null);
        }
        else {
            String[] detalhes = atividadeController.prepararAtividade(nomeAtividade, null);
            abrirPopupConfirmacao(detalhes[0], detalhes[1], detalhes[2]);
        }
    }

    private void abrirSelecaoMateria(String nomeAtividade, List<String> materias) {
        abrirPopupSelecao("Escolha a Matéria", materias, nomeMateria -> {
            if (nomeAtividade.equals("Estudar")) {
                abrirSelecaoAcompanhante(nomeAtividade, nomeMateria);
            } else {
                String[] detalhes = atividadeController.prepararAtividade(nomeAtividade, nomeMateria);
                abrirPopupConfirmacao(detalhes[0], detalhes[1], detalhes[2]);
            }
        });
    }

    private void abrirSelecaoAcompanhante(String nomeAtividade, String nomeMateria) {
        String titulo = nomeAtividade.equals("Sair para se divertir") ? "Rolê:" : "Estudar:";
        List<String> opcoes = new ArrayList<>();
        opcoes.add("Sozinho");

        for (String colega : atividadeController.obterColegasDisponiveis()) {
            opcoes.add("com " + colega);
        }

        abrirPopupSelecao(titulo, opcoes, opcaoEscolhida -> {
            String acompanhante = opcaoEscolhida.startsWith("com ") ? opcaoEscolhida.substring(4) : opcaoEscolhida;
            String[] detalhes = atividadeController.prepararAtividade(nomeAtividade, nomeMateria, acompanhante);
            abrirPopupConfirmacao(detalhes[0], detalhes[1], detalhes[2]);
        });
    }

    public void exibirDadosEventoOuErroOcorrente(String[] dados) {
        if (dados[0].equals("ERRO")) {
            fecharPopupConfirmacao();
            abrirPopupErro(dados[1]);
        } else {
            fecharPopupConfirmacao();
            abrirPopupEvento(dados[0], dados[1]);
        }
    }

    @FXML public void clicarConfirmarAtividade() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        atividadeController.confirmarAtividade();
    }

    @FXML public void clicarFecharPopupAtividade() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        fecharPopupConfirmacao();
        atividadeController.cancelarAtividade();
    }

    @FXML public void clicarFecharSelecaoMateria() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        fecharPopupSelecao();
    }

    @FXML public void clicarContinuarEvento() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        fecharPopupEvento();
        atividadeController.conferirFilaPosEvento();
    }

    @FXML public void clicarFecharEvento() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        fecharPopupEvento();
        atividadeController.conferirFilaPosEvento();
    }

    @FXML public void clicarFecharErro() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        atividadeController.fecharErro();
    }

    public void abrirPopupConfirmacao(String mensagem, Runnable aoConfirmar, Runnable aoCancelar) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        hud.esconderHud();
        overlayPopup.setVisible(true);

        if (lblTextoConfirmacao != null) {
            lblTextoConfirmacao.setText(mensagem);
        }

        this.acaoConfirmarSim = aoConfirmar;
        this.acaoConfirmarNao = aoCancelar;

        popupConfirmacao.setVisible(true);
        popupConfirmacao.toFront();
    }

    public void fecharPopupConfirmacaoGeral() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        popupConfirmacao.setVisible(false);
        overlayPopup.setVisible(false);
    }

    @FXML public void clicarConfirmarSim() {
        if (this.acaoConfirmarSim != null) {
            this.acaoConfirmarSim.run();
        }
    }

    @FXML public void clicarConfirmarNao() {
        if (this.acaoConfirmarNao != null) {
            this.acaoConfirmarNao.run();
        }
    }

    @FXML public void clicarCancelarConfirmacao() {
        fecharPopupConfirmacaoGeral();
        if (this.acaoConfirmarNao != null) {
            this.acaoConfirmarNao.run();
        } else {
            hud.mostrarHud();
        }
    }

    public void setEventosSistema(Runnable onContinuar, Runnable onConfig, Runnable onSalvar, Runnable onConfirmarSairComSave, Runnable onSairSemSave, Runnable onFecharPet) {
        this.onContinuar = onContinuar;
        this.onConfig = onConfig;
        this.onSalvar = onSalvar;
        this.onConfirmarSairComSave = onConfirmarSairComSave;
        this.onSairSemSave = onSairSemSave;
        this.onFecharPet = onFecharPet;
    }

    @FXML public void clicarContinuar() {
        if (onContinuar != null) onContinuar.run();
    }

    @FXML public void clicarConfig() {
        if (onConfig != null) {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
            onConfig.run();
        }
    }

    @FXML public void clicarSalvar() {
        if (onSalvar != null) {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
            onSalvar.run();
        }
    }

    @FXML public void clicarSair() {
        abrirPopupSalvar();
    }

    @FXML public void clicarCancelarSair() {
        fecharPopupSalvar();
    }

    @FXML public void clicarConfirmarSairComSave() {
        if (onConfirmarSairComSave != null) {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_SAIR);
            onConfirmarSairComSave.run();
        }
    }

    @FXML public void clicarSairSemSave() {
        if (onSairSemSave != null) {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_SAIR);
            onSairSemSave.run();
        }
    }

    @FXML public void clicarFecharPopupPet() {
        popupVoidPet.setVisible(false);
        popupWarningPet.setVisible(false);
        if (onFecharPet != null) {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
            onFecharPet.run();
        }
    }

    public void abrirPopupSelecao(String titulo, List<String> opcoes, Consumer<String> aoSelecionar) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        if (lblTituloSelecaoMateria != null) lblTituloSelecaoMateria.setText(titulo);
        vboxListaMaterias.getChildren().clear();

        for (String opcao : opcoes) {
            Button btn = new Button(opcao);
            estilizarBotaoSelecao(btn);
            btn.setOnAction(e -> { fecharPopupSelecao(); aoSelecionar.accept(opcao); });
            vboxListaMaterias.getChildren().add(btn);
        }
        hud.esconderHud();
        overlayPopup.setVisible(true);
        popupSelecaoMateria.setVisible(true);
        popupSelecaoMateria.toFront();
    }

    public void fecharPopupSelecao() {
        hud.mostrarHud();
        overlayPopup.setVisible(false);
        popupSelecaoMateria.setVisible(false);
    }

    public void abrirPopupConfirmacao(String titulo, String desc, String consq) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        labelTituloAtividade.setText(titulo);
        labelDescAtividade.setText(desc);
        labelTituloAtividade.setWrapText(true);
        labelDescAtividade.setWrapText(true);
        labelConsequencias.setWrapText(true);
        hud.esconderHud();
        labelConsequencias.setText(consq != null && !consq.isEmpty() ? formatarConsq(consq) : "Nenhum efeito conhecido.");
        overlayPopup.setVisible(true);
        popupAtividade.setVisible(true);
        popupAtividade.toFront();
    }

    public void fecharPopupConfirmacao() {
        hud.mostrarHud();
        overlayPopup.setVisible(false);
        popupAtividade.setVisible(false);
    }

    public void abrirPopupEvento(String nome, String desc) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        hud.esconderHud();
        labelEventoNome.setText(nome);
        labelEventoDesc.setText(desc != null && !desc.isEmpty() ? formatarConsq(desc) : "");
        popupEventoAleatorio.setVisible(true);
        popupEventoAleatorio.toFront();
    }

    public void fecharPopupEvento() {
        hud.mostrarHud();
        popupEventoAleatorio.setVisible(false);
    }

    public void abrirPopupErro(String message) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_NEGAR);
        hud.esconderHud();
        fecharPopupConfirmacao();
        labelMensagemErro.setText(message);
        overlayPopup.setVisible(true);
        popupErro.setVisible(true);
        popupErro.toFront();
    }

    public void fecharPopupErro() {
        hud.mostrarHud();
        overlayPopup.setVisible(false);
        popupErro.setVisible(false);
    }

    public void abrirPause() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        overlayPause.setVisible(true);
        menuPause.setVisible(true);
    }

    public void fecharPause() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        overlayPause.setVisible(false);
        menuPause.setVisible(false);
    }

    public void abrirPopupSalvar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        menuPause.setVisible(false);
        popupSalvar.setVisible(true);
        popupSalvar.toFront();
    }

    public void fecharPopupSalvar() {
        popupSalvar.setVisible(false);
        menuPause.setVisible(true);
    }

    public StackPane getPopupVoidPet() { return popupVoidPet; }
    public Label getLblTituloVoidPet() { return lblTituloVoidPet; }
    public Label getLblConsqVoidPet() { return lblConsqVoidPet; }
    public StackPane getPopupWarningPet() { return popupWarningPet; }
    public Label getLblTituloWarningPet() { return lblTituloWarningPet; }
    public Label getLblConsqWarningPet() { return lblConsqWarningPet; }

    public boolean isQualquerPopupAberto() {
        return popupAtividade.isVisible() || popupEventoAleatorio.isVisible() ||
                popupSelecaoMateria.isVisible() || popupErro.isVisible() ||
                popupSalvar.isVisible() || popupVoidPet.isVisible() ||
                popupWarningPet.isVisible() || (popupConfirmacao != null && popupConfirmacao.isVisible());
    }

    private void estilizarBotaoSelecao(Button btn) {
        btn.getStyleClass().add("botao-retro");
        btn.setStyle(
                "-fx-font-family: 'Press Start 2P'; -fx-font-size: 11px; " + "-fx-background-color: #e2b781; -fx-border-color: #372600; " +
                        "-fx-border-width: 4px; -fx-border-radius: 0px; " + "-fx-background-radius: 0px; -fx-text-fill: #372600; -fx-padding: 12px;");

        btn.setAlignment(javafx.geometry.Pos.CENTER);
        btn.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        btn.setPrefWidth(320);
        btn.setWrapText(true);
    }

    private String formatarConsq(String consq) {
        StringBuilder sb = new StringBuilder();
        for (String parte : consq.split("\\|")) sb.append(parte.trim()).append("\n");
        return sb.toString();
    }
}