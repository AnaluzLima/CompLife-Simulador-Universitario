package PBL.view.transicoes;

import PBL.controller.SaveFacade;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

/**Coordena a cena final de formatura, exibindo a animação do personagem, os créditos e a transição de encerramento do jogo.*/

public class TransicaoFormaturaView {
    @FXML private Pane cenarioFormatura;
    @FXML private ImageView imgFormanda;
    @FXML private Pane overlay;
    @FXML private Pane paneCreditos;
    @FXML private VBox vboxTextoCreditos;
    @FXML private Pane recomecar;

    private Timeline animacaoFormanda;
    private boolean frameZero = true;

    @FXML
    public void initialize() {
        overlay.setVisible(false);
        paneCreditos.setVisible(false);
        recomecar.setVisible(false);

        //inicia a animação de piscar/trocar de pose do jogador formando
        Image img0 = new Image(getClass().getResourceAsStream("/resources/skins/jogador/formatura/formada0.png"));
        Image img1 = new Image(getClass().getResourceAsStream("/resources/skins/jogador/formatura/formada1.png"));

        animacaoFormanda = new Timeline(new KeyFrame(Duration.seconds(0.5), e -> {
            if (frameZero) {
                imgFormanda.setImage(img1);
            }
            else {
                imgFormanda.setImage(img0);
            }
            frameZero = !frameZero;
        }));

        animacaoFormanda.setCycleCount(Animation.INDEFINITE);
        animacaoFormanda.play();

        montarEstruturaCreditos();

        //inicia o fim
        dispararSequenciaFinal();
    }

    private void dispararSequenciaFinal() {
        //espera 3 segundos com o jogador na tela
        PauseTransition pausaInicial = new PauseTransition(Duration.seconds(3));
        pausaInicial.setOnFinished(event -> {

            //aparece o overlay
            overlay.setOpacity(0);
            overlay.setVisible(true);
            FadeTransition fadeInOverlay = new FadeTransition(Duration.seconds(2), overlay);
            fadeInOverlay.setToValue(0.70);

            fadeInOverlay.setOnFinished(e -> {
                //inicia a subida dos créditos
                subirCreditosCinema();
            });
            fadeInOverlay.play();
        });
        pausaInicial.play();
    }

    private void subirCreditosCinema() {
        paneCreditos.setVisible(true);
        vboxTextoCreditos.setLayoutY(730); //reseta para a base externa da tela

        //calcula a distancia baseada na altura do VBox
        double alturaTexto = vboxTextoCreditos.getBoundsInLocal().getHeight();
        double destinoY = -alturaTexto - 50;

        //animação de subida
        TranslateTransition subir = new TranslateTransition(Duration.seconds(40), vboxTextoCreditos);
        subir.setFromY(0);
        subir.setToY(destinoY - 730);

        subir.setOnFinished(event -> {
            //quando os créditos saem totalmente da tela, exibe a tela de recomeçar
            animacaoFormanda.stop(); //para a animação
            recomecar.setOpacity(0);
            recomecar.setVisible(true);

            FadeTransition fadeInFim = new FadeTransition(Duration.seconds(1.5), recomecar);
            fadeInFim.setToValue(1.0);
            fadeInFim.play();
        });

        subir.play();
    }

    @FXML
    public void clicarVoltarMenu() throws JogoException {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        SaveFacade.getInstance().salvarJogoAtual();
        overlay.setVisible(false);
        cenarioFormatura.setVisible(false);

        //fade out final para retornar ao menu
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1.5), recomecar);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> {
            recomecar.setVisible(false);
            //limpa e volta para a tela inicial
            GerenciadorDeTelas.getInstance().removerCena("FORMATURA");
            GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.MENU);
            GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_MENU);
        });
        fadeOut.play();
    }

    private void montarEstruturaCreditos() {
        vboxTextoCreditos.getChildren().clear();
        vboxTextoCreditos.setAlignment(Pos.CENTER);
        vboxTextoCreditos.setSpacing(45);

        adicionarBlocoSimples("OBRIGADA POR JOGAR", 25, true);
        adicionarBlocoSimples("Créditos", 16, true);

        adicionarBlocoCategoria("DESENVOLVIMENTO GERAL", new String[][]{
                {"Idealização, Game Design e Roteiro", "Analuz Lima"},
                {"Programação e Implementação de Sistemas", "Analuz Lima"}
        });

        adicionarBlocoCategoria("ARTE E VISUAIS", new String[][]{
                {"Direção de Arte e Cenários", "Analuz Lima"},
                {"Bases de Sprites de Gato", "bowpixel (itch.io)"},
                {"Bases de Sprites de Cachorro", "megamicrobats (itch.io)"},
                {"Bases de Sprites de Personagens", "erisesra (itch.io)"}
        });

        adicionarBlocoCategoria("SOUND DESIGN", new String[][]{
                {"Música do Menu", "Naamã Luiz Moreira"},
                {"Música Principal do Jogo", "Naamã Luiz Moreira"},
                {"Música dos Minigames", "Five Nights at Freddy's: Security Breach"},
                {"Música da Formatura", "Five Nights at Freddy's: Security Breach"},
                {"Efeitos Sonoros (SFX)", "Naamã Luiz Moreira"}
        });

        adicionarBlocoCategoria("SUPERVISÃO ACADÊMICA", new String[][]{
                {"Professora Responsável", "Bianca Santana"}
        });

        adicionarBlocoLista("PARTICIPAÇÕES ESPECIAIS", new String[]{
                "Ana Julia", "Ana Lúcia", "Bianca", "Bruna", "Carlos Daniel",
                "Gabriel", "Hellen", "João", "Julia", "Larissa", "Maeli",
                "Maike", "Mazé", "Michele", "Naamã", "Nícolas Yin",
                "Nícolas Yang", "Vivian", "Walef", "Wild", "Yarlley"
        });

        adicionarBlocoSimples("UNIVERSIDADE ESTADUAL DE FEIRA DE SANTANA (UEFS)\nSemestre 2026.1", 11, false);
    }

    private void adicionarBlocoSimples(String texto, int tamanhoFonte, boolean negrito) {
        Label label = new Label(texto);
        label.setFont(new Font("Press Start 2P", tamanhoFonte));
        label.setTextFill(Color.WHITE);
        label.setTextAlignment(TextAlignment.CENTER);
        label.setAlignment(Pos.CENTER);
        vboxTextoCreditos.getChildren().add(label);
    }

    private void adicionarBlocoCategoria(String tituloSecao, String[][] dados) {
        VBox bloco = new VBox(20);
        bloco.setAlignment(Pos.CENTER);

        Label lblTitulo = new Label(tituloSecao);
        lblTitulo.setFont(new Font("Press Start 2P", 13));
        lblTitulo.setTextFill(Color.GOLDENROD);
        bloco.getChildren().add(lblTitulo);

        for (String[] par : dados) {
            VBox subBloco = new VBox(8);
            subBloco.setAlignment(Pos.CENTER);

            Label lblCargo = new Label(par[0]);
            lblCargo.setFont(new Font("Press Start 2P", 10));
            lblCargo.setTextFill(Color.LIGHTGRAY);

            Label lblNome = new Label(par[1]);
            lblNome.setFont(new Font("Press Start 2P", 11));
            lblNome.setTextFill(Color.WHITE);

            subBloco.getChildren().addAll(lblCargo, lblNome);
            bloco.getChildren().add(subBloco);
        }
        vboxTextoCreditos.getChildren().add(bloco);
    }

    private void adicionarBlocoLista(String tituloSecao, String[] nomes) {
        VBox bloco = new VBox(15);
        bloco.setAlignment(Pos.CENTER);

        Label lblTitulo = new Label(tituloSecao);
        lblTitulo.setFont(new Font("Press Start 2P", 13));
        lblTitulo.setTextFill(Color.GOLDENROD);
        bloco.getChildren().add(lblTitulo);

        for (String nome : nomes) {
            Label lblNome = new Label(nome);
            lblNome.setFont(new Font("Press Start 2P", 11));
            lblNome.setTextFill(Color.WHITE);
            bloco.getChildren().add(lblNome);
        }
        vboxTextoCreditos.getChildren().add(bloco);
    }
}