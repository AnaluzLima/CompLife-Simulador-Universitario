package PBL.view.jogo;

import PBL.controller.GameplayFacade;
import PBL.controller.jogo.MatriculaWebController;
import PBL.controller.jogo.SemestreController;
import PBL.view.gerenciadores.*;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import java.util.HashMap;
import java.util.Map;

/**View da tela de matrícula, gerenciando a renderização da grade de disciplinas e o feedback visual de seleção para o usuário.*/

public class MatriculaWebView {
    @FXML private HBox hboxGradeCurricular;
    @FXML private Label lblQuantidade, lblCargaHoraria, lblErroMatricula;
    @FXML private Button btnFinalizarMatricula;

    private MatriculaWebController controller;
    private final Map<String, VBox> cardsMap = new HashMap<>();

    @FXML
    public void initialize() {
        this.controller = new MatriculaWebController(this);
        controller.iniciar();
    }

    public void prepararGrade() {
        hboxGradeCurricular.getChildren().clear();
        cardsMap.clear();

        for (int i = 1; i <= 10; i++) {
            VBox coluna = new VBox(15);
            coluna.setPrefWidth(160);
            coluna.setAlignment(Pos.TOP_CENTER);
            Label titulo = new Label(i + "º SEM");
            titulo.setFont(new Font("Press Start 2P", 12));
            titulo.setStyle("-fx-text-fill: #c69e76;");
            coluna.getChildren().add(titulo);
            hboxGradeCurricular.getChildren().add(coluna);
        }
    }

    public void adicionarCard(String d, String estado) {
        int semestre = SemestreController.descobrirSemestre(d);
        VBox coluna = (VBox) hboxGradeCurricular.getChildren().get(semestre - 1);

        VBox card = new VBox();
        card.setPrefSize(140, 80);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(5));

        Label nome = new Label(d);
        nome.setFont(new Font("Press Start 2P", 7));
        nome.setWrapText(true);
        nome.setTextAlignment(TextAlignment.CENTER);
        nome.setStyle("-fx-text-fill: #372705;");
        card.getChildren().add(nome);

        cardsMap.put(d, card);
        coluna.getChildren().add(card);

        atualizarEstiloCard(d, estado);

        //só libera o clique se a matéria estiver pendente e com os pré-requisitos cumpridos
        if (estado.equals("DISPONIVEL") || estado.equals("SELECIONADA")) {
            card.setOnMouseClicked(e -> {
                GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
                controller.alternarDisciplina(d);
            });
        }
    }

    public void atualizarEstiloCard(String d, String estado) {
        VBox card = cardsMap.get(d);
        if (card == null) return;

        String base = "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 10, 0, 0, 4);";

        switch (estado) {
            case "APROVADA":
                base += "-fx-background-color: #9bc291; -fx-opacity: 0.4; -fx-cursor: default;";
                break;
            case "BLOQUEADA":
                base += "-fx-background-color: #e2b781; -fx-opacity: 0.4; -fx-cursor: default;";
                break;
            case "DISPONIVEL":
                base += "-fx-background-color: #e2b781; -fx-cursor: hand; -fx-border-width: 2; -fx-border-color: #372705FF";
                break;
            case "SELECIONADA":
                base += "-fx-background-color: #d6ad7a; -fx-cursor: hand; -fx-border-width: 2; -fx-border-color: #372705FF;";
                break;
        }
        card.setStyle(base);
        lblErroMatricula.setText("");
    }

    public void atualizarPainelResumo(int qtd, int ch) {
        lblQuantidade.setText(String.valueOf(qtd));
        lblCargaHoraria.setText(ch + "h / 600h");
        btnFinalizarMatricula.setDisable(qtd == 0);
    }

    public void exibirErro(String msg) {
        lblErroMatricula.setText(msg);
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_NEGAR);
    }

    public void concluirMatricula(int semestre) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        try {
            //dispara a transição de início de semestre
            GerenciadorDeTelas.getInstance().trocarParaInicioSemestre(semestre);

            PauseTransition esperarTransicao = new PauseTransition(javafx.util.Duration.seconds(3.5));

            esperarTransicao.setOnFinished(event -> {
                //a transição acabou, muda para a tela do jogo principal
                GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.JOGO);

                //redesenha a hud, cenário e carrega os npcs normais
                JogoView.getInstance().carregarCenarioAtualPublico();

                //testa se a universidade entrou em greve
                boolean greveEstourou = GameplayFacade.getInstance().testarSurgimentoDeGreve();

                if (greveEstourou) {
                    //força os NPCs a sumirem
                    JogoView.getInstance().carregarCenarioAtualPublico();
                    Platform.runLater(() -> {
                        JogoView.getInstance().getPopupsController().abrirPopupEvento(
                                "Greve",
                                "Todas as aulas do semestre estão suspensas."
                        );
                    });
                }
            });

            esperarTransicao.play();

        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void clicarFinalizar() {
        controller.finalizarMatricula();
    }
}