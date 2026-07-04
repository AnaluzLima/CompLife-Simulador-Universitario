package PBL.view.jogo;

import PBL.controller.jogo.HudController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**Gerencia a interface gráfica da HUD, atualizando indicadores de tempo/moedas, o painel de atributos e o menu lateral de ações do jogo.*/

public class HudView {
    @FXML private ImageView imgFundoHud;
    @FXML private Label labelMoedas;
    @FXML private Label labelTempo;
    @FXML private Pane controlesHud;

    @FXML private VBox painelAtributos;

    @FXML private Pane painelAcoesLateral;
    @FXML private VBox vboxNavegacao;
    @FXML private VBox vboxAtividades;

    private HudController controller;

    //cache de imagens do fundo da HUD
    private final Map<String, Image> cacheHud = new HashMap<>();

    public void setController(HudController controller) {
        this.controller = controller;
    }

    @FXML public void clicarAtributos() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        controller.alternarAtributos();
    }

    @FXML public void clicarCelular() {
        controller.abrirCelular();
    }

    @FXML public void avancarSemestre() {
        controller.avancarSemestre();
    }


    public void atualizarHUD(int moedas, int tempo) {
        labelMoedas.setText(String.valueOf(moedas));
        labelTempo.setText(String.valueOf(tempo));
    }


    public void atualizarFundoHUD(String estado) {
        String caminho = switch (estado) {
            case "atributos" -> "/resources/HUD/HUD_atributos.png";
            case "celular" -> "/resources/HUD/HUD_celular.png";
            default -> "/resources/HUD/HUD.png";
        };

        try {
            if (!cacheHud.containsKey(caminho)) {
                cacheHud.put(caminho, new Image(getClass().getResourceAsStream(caminho)));
            }
            imgFundoHud.setImage(cacheHud.get(caminho));
        }
        catch (Exception e) {
            System.err.println("Imagem não encontrada: " + caminho);
        }
    }

    public void mostrarAtributos(Map<String, Integer> atributos) {
        painelAtributos.getChildren().clear();
        painelAtributos.setPadding(new Insets(15, 0, 0, 15));
        painelAtributos.setSpacing(12);

        for (Map.Entry<String, Integer> entry : atributos.entrySet()) {
            painelAtributos.getChildren().add(criarBlocoAtributo(entry.getKey(), entry.getValue()));
        }

        painelAtributos.setVisible(true);
    }

    public void esconderAtributos() {
        painelAtributos.setVisible(false);
    }

    private VBox criarBlocoAtributo(String nome, int valor) {
        VBox bloco = new VBox(6);
        bloco.setPrefWidth(230);

        Label lblNome = new Label(nome);
        lblNome.setStyle("-fx-font-family: 'Press Start 2P'; " + "-fx-font-size: 9px; " + "-fx-text-fill: #372600;");
        lblNome.setMaxWidth(Double.MAX_VALUE);
        lblNome.setAlignment(Pos.CENTER_LEFT);

        HBox linhaBarra = new HBox(8);
        linhaBarra.setAlignment(Pos.CENTER_RIGHT);

        Pane bordaBarra = new Pane();
        bordaBarra.setPrefSize(165, 14);
        bordaBarra.setStyle("-fx-border-color: #372600; " + "-fx-border-width: 2px; " + "-fx-background-color: transparent;");

        Pane preenchimento = new Pane();
        preenchimento.setPrefSize(155.0 * (valor / 100.0), 10);
        preenchimento.setLayoutX(2);
        preenchimento.setLayoutY(2);
        preenchimento.setStyle("-fx-background-color: #372600;");
        bordaBarra.getChildren().add(preenchimento);

        Label lblPorcentagem = new Label(valor + "%");
        lblPorcentagem.setStyle("-fx-font-family: 'Press Start 2P'; " + "-fx-font-size: 7px; " + "-fx-text-fill: #372600;");
        lblPorcentagem.setPrefWidth(35);
        lblPorcentagem.setAlignment(Pos.CENTER_RIGHT);

        linhaBarra.getChildren().addAll(bordaBarra, lblPorcentagem);
        bloco.getChildren().addAll(lblNome, linhaBarra);
        return bloco;
    }

    public void abrirPainelLateral(List<OpcaoBotaoJogo> rotas, List<OpcaoBotaoJogo> atividades) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        renderizarListaPainel(vboxNavegacao, rotas, "Nenhum local próximo.");
        renderizarListaPainel(vboxAtividades, atividades, "Nada para fazer aqui.");
        painelAcoesLateral.setVisible(true);
    }

    public void fecharPainelLateral() {
        painelAcoesLateral.setVisible(false);
    }

    public boolean isPainelLateralVisivel() {
        return painelAcoesLateral != null && painelAcoesLateral.isVisible();
    }

    private void renderizarListaPainel(VBox vbox, List<OpcaoBotaoJogo> opcoes, String msgVazia) {
        vbox.getChildren().clear();

        if (opcoes.isEmpty()) {
            Label lblVazio = new Label(msgVazia);
            lblVazio.setStyle("-fx-font-family: 'Press Start 2P'; " + "-fx-font-size: 9px; " + "-fx-text-fill: #372600;");
            lblVazio.setPadding(new Insets(10, 0, 0, 10));
            vbox.getChildren().add(lblVazio);
            return;
        }

        for (OpcaoBotaoJogo opcao : opcoes) {
            vbox.getChildren().add(criarBotaoPainel(opcao.getNome(), opcao.getAcao()));
        }
    }

    private Button criarBotaoPainel(String texto, Runnable acao) {
        Button btn = new Button(texto);
        btn.setPrefSize(250, 45);
        btn.setMaxSize(250, 45);

        try {
            ImageView imgFundo = new ImageView(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/resources/botoes/btnGeral.png"))));
            imgFundo.setFitWidth(250);
            imgFundo.setFitHeight(45);
            imgFundo.setPreserveRatio(false);
            btn.setGraphic(imgFundo);
            btn.setContentDisplay(javafx.scene.control.ContentDisplay.CENTER);
        } catch (Exception e) {
            btn.getStyleClass().add("botao-retro");
        }

        btn.setStyle("-fx-background-color: transparent; -fx-padding: 0; " + "-fx-text-fill: #372600; -fx-font-family: 'Press Start 2P'; " + "-fx-font-size: 10px; -fx-cursor: hand;");

        btn.setOnAction(e -> { e.consume(); acao.run(); });
        btn.setOnMouseEntered(e -> btn.setOpacity(0.8));
        btn.setOnMouseExited(e  -> btn.setOpacity(1.0));
        return btn;
    }


    public void esconderHud() {
        this.controlesHud.setVisible(false);
        this.painelAcoesLateral.setVisible(false);
        this.imgFundoHud.setVisible(false);
    }

    public void mostrarHud() {
        this.controlesHud.setVisible(true);
        this.imgFundoHud.setVisible(true);
    }
}