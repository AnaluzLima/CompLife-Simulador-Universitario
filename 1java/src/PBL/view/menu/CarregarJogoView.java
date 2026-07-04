package PBL.view.menu;

import PBL.controller.menu.CarregarJogoController;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.io.IOException;
import java.util.List;

/**Gerencia a interface da tela de carregamento de saves, listando as partidas disponíveis e processando a deleção de slots.*/

public class CarregarJogoView {

    @FXML private VBox listaSaves;
    @FXML private StackPane popupConfirmacao;
    @FXML private Label labelNomeSave;
    @FXML private Pane overlay;
    @FXML private StackPane popupErro;
    @FXML private Label labelMensagemErro;

    private CarregarJogoController controller;
    private String slotParaDeletar;

    @FXML
    public void initialize() throws JogoException {
        this.popupConfirmacao.setVisible(false);
        this.popupErro.setVisible(false);
        this.overlay.setVisible(false);

        this.controller = new CarregarJogoController(this::carregarListaDeSaves, this::encaminharJogadorParaUEFS, this::abrirPopupErro);

        carregarListaDeSaves();
    }

    private void carregarListaDeSaves() {
        this.listaSaves.getChildren().clear();

        try {
            List<String> slots = controller.obterSlotsSaves();

            if (slots.isEmpty()) {
                this.listaSaves.getChildren().add(criarMensagemVazia());
                return;
            }

            for (String slot : slots) {
                this.listaSaves.getChildren().add(criarLinhaSave(slot, () -> controller.carregarPartida(slot), s -> abrirPopupConfirmacao(s)));
            }
        } catch (JogoException e) {
            System.err.println(e.getMessage());
        }
    }

    private void encaminharJogadorParaUEFS(int semestre) {
        try {
            GerenciadorDeTelas.getInstance().adicionarCena(GerenciadorDeTelas.JOGO, "/PBL/view/fxmls/jogo/Jogo.fxml");
            GerenciadorDeTelas.getInstance().removerCena(GerenciadorDeTelas.CARREGAR);
            GerenciadorDeAudio.getInstance().pararMusica();

            GerenciadorDeTelas.getInstance().trocarParaInicioSemestre(semestre);
            GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_JOGO);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void abrirPopupErro(String mensagem) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_NEGAR);
        labelMensagemErro.setText(mensagem);
        overlay.setVisible(true);
        popupErro.setVisible(true);
        popupErro.toFront();
    }

    @FXML
    public void clicarFecharErro() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        overlay.setVisible(false);
        popupErro.setVisible(false);
    }

    private void abrirPopupConfirmacao(String slot) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        this.slotParaDeletar = slot;
        this.labelNomeSave.setText("Tem certeza que deseja excluir o save \"" + slot + "\"?");
        this.overlay.setVisible(true);
        this.popupConfirmacao.setVisible(true);
    }

    @FXML
    public void clicarConfirmarDelecao() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        controller.deletarPartida(slotParaDeletar);

        this.overlay.setVisible(false);
        this.popupConfirmacao.setVisible(false);
        this.slotParaDeletar = null;
    }

    @FXML
    public void clicarCancelarDelecao() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_NEGAR);
        this.overlay.setVisible(false);
        this.popupConfirmacao.setVisible(false);
        this.slotParaDeletar = null;
    }

    @FXML
    public void clicarFechar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.MENU);
    }

    private Label criarMensagemVazia() {
        Label vazio = new Label("Nenhuma partida encontrada");
        vazio.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 20; -fx-text-fill: #372600;");
        vazio.setPadding(new Insets(20));
        return vazio;
    }

    private StackPane criarLinhaSave(String slot, Runnable aoClicarNome, java.util.function.Consumer<String> aoClicarLixo) {
        StackPane container = new StackPane();
        container.setPrefSize(980, 75);
        container.setMaxSize(980, 75);
        container.setOnMouseClicked(e -> aoClicarNome.run());
        container.setStyle("-fx-cursor: hand;");

        ImageView bg = new ImageView(new Image(getClass().getResourceAsStream("/resources/outros/textBox.png")));
        bg.setFitWidth(980);
        bg.setFitHeight(75);
        bg.setPreserveRatio(false);

        Label nome = new Label(slot);
        nome.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 20; -fx-text-fill: #2B1810;");
        nome.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nome, Priority.ALWAYS);

        ImageView imgLixeira = new ImageView(new Image(getClass().getResourceAsStream("/resources/botoes/btnLixeira.png")));
        imgLixeira.setFitWidth(30);
        imgLixeira.setPreserveRatio(true);

        Button lixeira = new Button();
        lixeira.setGraphic(imgLixeira);
        lixeira.getStyleClass().add("botao-retro");
        lixeira.setOnAction(e -> {
            e.consume(); //impede o clique de ativar a linha do save por baixo
            aoClicarLixo.accept(slot);
        });

        HBox conteudo = new HBox();
        conteudo.setAlignment(Pos.CENTER_LEFT);
        conteudo.setPadding(new Insets(0, 40, 0, 40));
        conteudo.setPickOnBounds(false);
        conteudo.getChildren().addAll(nome, lixeira);

        container.getChildren().addAll(bg, conteudo);
        return container;
    }
}