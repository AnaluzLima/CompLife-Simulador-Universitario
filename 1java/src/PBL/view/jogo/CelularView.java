package PBL.view.jogo;

import PBL.controller.GameplayFacade;
import PBL.controller.jogo.CelularController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/**Controla a interface gráfica do celular, processando a exibição de contatos, tarefas, portal e guarda-roupa.*/

public class CelularView {
    @FXML private Pane painelCelular;
    @FXML private FlowPane gradeAppsCelular;
    @FXML private VBox telaAppCelular;
    @FXML private Label labelTituloApp;
    @FXML private VBox conteudoAppCelular;
    @FXML private VBox telaAppArmario;
    @FXML private FlowPane gradeAcessorios;
    @FXML private ImageView imgPapelDeParede;
    @FXML private ImageView imgPapelDeParedeBranco;
    @FXML private ImageView imgPapelDeParedeVerde;
    @FXML private ImageView imgPapelDeParedeAzul;
    @FXML private ImageView imgPapelDeParedeRosa;

    private CelularController controller;

    public void setController(CelularController controller) {
        this.controller = controller;
    }

    @FXML
    public void abrirAppContatos() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        controller.abrirContatos();
    }

    @FXML
    public void abrirAppTarefas() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        controller.abrirTarefas();
    }

    @FXML
    public void abrirAppPortal() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        controller.abrirPortal();
    }

    @FXML
    public void abrirAppArmario() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        controller.abrirArmario();
    }

    @FXML
    public void fecharCelular() {
        controller.fecharCelular();
    }


    public void mostrarCelular() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_POPUP);
        painelCelular.setVisible(true);
        telaAppCelular.setVisible(false);
        telaAppArmario.setVisible(false);
        gradeAppsCelular.setVisible(true);
        imgPapelDeParede.setVisible(true);
        imgPapelDeParedeBranco.setVisible(false);
        imgPapelDeParedeVerde.setVisible(false);
        imgPapelDeParedeAzul.setVisible(false);
        imgPapelDeParedeRosa.setVisible(false);
    }

    public void esconderCelular() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
        painelCelular.setVisible(false);
        resetarEstadoInterno();
    }

    //fecha o app atual e volta pro menu de ícones sem fechar o celular inteiro
    public void voltarParaMenu() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        telaAppCelular.setVisible(false);
        telaAppArmario.setVisible(false);
        gradeAppsCelular.setVisible(true);
        imgPapelDeParede.setVisible(true);
        imgPapelDeParedeBranco.setVisible(false);
        imgPapelDeParedeVerde.setVisible(false);
        imgPapelDeParedeAzul.setVisible(false);
        imgPapelDeParedeRosa.setVisible(false);
    }

    //reseta o estado interno sem esconder o painel
    public void resetarEstadoInterno() {
        telaAppCelular.setVisible(false);
        telaAppArmario.setVisible(false);
        gradeAppsCelular.setVisible(true);
        imgPapelDeParede.setVisible(true);
        imgPapelDeParedeBranco.setVisible(false);
        imgPapelDeParedeVerde.setVisible(false);
        imgPapelDeParedeAzul.setVisible(false);
        imgPapelDeParedeRosa.setVisible(false);
    }

    public boolean isVisivelCelular() {
        return painelCelular.isVisible();
    }

    public boolean isVisivelAppOuArmario() {
        return telaAppCelular.isVisible() || telaAppArmario.isVisible();
    }


    public void mostrarAppContatos(List<String> contatos, Consumer<String> aoClicarContato) {
        gradeAppsCelular.setVisible(false);
        telaAppArmario.setVisible(false);
        telaAppCelular.setVisible(true);
        labelTituloApp.setText("Contatos");
        labelTituloApp.setStyle("-fx-text-fill: #0a00a7;");
        imgPapelDeParede.setVisible(false);
        imgPapelDeParedeVerde.setVisible(false);
        imgPapelDeParedeAzul.setVisible(false);
        imgPapelDeParedeRosa.setVisible(false);
        imgPapelDeParedeBranco.setVisible(true);

        renderizarListaContatos(conteudoAppCelular, contatos, aoClicarContato);
    }

    public void mostrarDetalheContato(String nomeNPC, String mensagemLocal, int nivelRelacao, Runnable acaoVoltar) {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        conteudoAppCelular.getChildren().clear();
        conteudoAppCelular.setSpacing(15);

        Label lblRelacao = new Label("Relação: Lvl " + nivelRelacao + "/10");
        lblRelacao.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 8px; -fx-text-fill: #0a00a7;");
        lblRelacao.setWrapText(true);

        Label lblContato = new Label(nomeNPC);
        lblContato.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 11px; -fx-text-fill: #0a00a7;");
        Label lblMensagem = new Label(mensagemLocal);
        lblMensagem.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 9px; -fx-text-fill: #372600;");
        lblMensagem.setWrapText(true);
        lblMensagem.setPrefWidth(170);

        Button btnVoltar = new Button("< Voltar");
        btnVoltar.getStyleClass().add("botao-retro");
        btnVoltar.setStyle("-fx-background-color: #8c2a2a; -fx-text-fill: white; " +
                "-fx-font-family: 'Press Start 2P'; -fx-font-size: 8px; -fx-padding: 6px;");
        btnVoltar.setOnAction(e -> {
            acaoVoltar.run();
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
        });

        conteudoAppCelular.getChildren().addAll(lblRelacao, lblContato, lblMensagem, btnVoltar);
    }

    public void mostrarAppTarefas(List<String> historico) {
        gradeAppsCelular.setVisible(false);
        imgPapelDeParedeAzul.setVisible(false);
        imgPapelDeParedeRosa.setVisible(false);
        telaAppArmario.setVisible(false);
        telaAppCelular.setVisible(true);
        labelTituloApp.setText("Histórico");
        labelTituloApp.setStyle("-fx-text-fill: #3c7415;");
        imgPapelDeParede.setVisible(false);
        imgPapelDeParedeBranco.setVisible(false);
        imgPapelDeParedeVerde.setVisible(true);

        renderizarHistoricoTarefas(conteudoAppCelular, historico);
    }

    public void mostrarAppPortal(List<String[]> disciplinas, double scoreGeral) {
        gradeAppsCelular.setVisible(false);
        imgPapelDeParedeRosa.setVisible(false);
        telaAppArmario.setVisible(false);
        telaAppCelular.setVisible(true);
        labelTituloApp.setText("Portal");
        labelTituloApp.setStyle("-fx-text-fill: #7fcbd2;");
        imgPapelDeParede.setVisible(false);
        imgPapelDeParedeBranco.setVisible(false);
        imgPapelDeParedeVerde.setVisible(false);
        imgPapelDeParedeAzul.setVisible(true);

        double progressoCurso = GameplayFacade.getInstance().andamentoCurso();

        // Repassa os dados para o renderizador gráfico montar a tela do celular
        renderizarPortal(conteudoAppCelular, disciplinas, scoreGeral, progressoCurso);
    }

    public void mostrarAppArmario(List<String> desbloqueados, List<String> equipados, Consumer<String> acaoToggle) {
        gradeAppsCelular.setVisible(false);
        telaAppCelular.setVisible(false);
        telaAppArmario.setVisible(true);
        imgPapelDeParede.setVisible(false);
        imgPapelDeParedeBranco.setVisible(false);
        imgPapelDeParedeVerde.setVisible(false);
        imgPapelDeParedeAzul.setVisible(false);
        imgPapelDeParedeRosa.setVisible(true);

        renderizarArmario(gradeAcessorios, desbloqueados, equipados, acaoToggle);
    }


    private void renderizarListaContatos(VBox container, List<String> contatos, Consumer<String> aoClicarContato) {
        container.getChildren().clear();

        if (contatos.isEmpty()) {
            Label vazio = new Label("Você não tem nenhum contato.");
            vazio.setWrapText(true);
            vazio.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 8px; -fx-text-fill: #372600;");
            container.getChildren().add(vazio);
            return;
        }

        for (String nome : contatos) {
            Button btn = new Button(nome);
            btn.getStyleClass().add("botao-retro");
            btn.setStyle(
                    "-fx-background-color: #d3d3d3; -fx-border-color: #a0a0a0; " +
                            "-fx-border-width: 2px; -fx-text-fill: #372600; " +
                            "-fx-font-family: 'Press Start 2P'; -fx-font-size: 9px; -fx-padding: 8px;"
            );
            btn.setPrefWidth(180);
            btn.setOnAction(e -> aoClicarContato.accept(nome));
            container.getChildren().add(btn);
        }
    }

    private void renderizarHistoricoTarefas(VBox container, List<String> historico) {
        container.getChildren().clear();

        if (historico.isEmpty()) {
            Label vazio = new Label("Nenhuma tarefa realizada.");
            vazio.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 8px; -fx-text-fill: #372600;");
            vazio.setWrapText(true);
            container.getChildren().add(vazio);
            return;
        }

        for (String tarefa : historico) {
            Label lbl = new Label(tarefa);
            lbl.setStyle(
                    "-fx-background-color: #c1d93a; -fx-border-color: #3c7415; " +
                            "-fx-border-width: 2px; -fx-text-fill: #3c7415; " +
                            "-fx-font-family: 'Press Start 2P'; -fx-font-size: 8px; -fx-padding: 8px;"
            );
            lbl.setPrefWidth(160);
            lbl.setWrapText(true);
            container.getChildren().add(lbl);
        }
    }

    private void renderizarPortal(VBox container, List<String[]> disciplinas, double scoreGeral, double progressoCurso) {
        container.getChildren().clear();

        if (disciplinas.isEmpty()) {
            Label vazio = new Label("Sem histórico ou matrículas.");
            vazio.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 8px; -fx-text-fill: white;");
            container.getChildren().add(vazio);
        } else {
            for (String[] d : disciplinas) {
                String situacao = d.length >= 5 ? d[4] : "Cursando";

                VBox card = new VBox(4);
                card.setPrefWidth(180);

                Label lblNome = new Label(d[0]);
                lblNome.setWrapText(true);

                Label lblNota = new Label("Nota: " + d[2]);
                Label lblDesempenho = new Label("Desempenho: " + d[3]);

                if (situacao.equalsIgnoreCase("Cursando")) {
                    card.setStyle("-fx-background-color: #7fcbd2; -fx-padding: 8px; -fx-background-radius: 2px;");
                    lblNome.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 8px; -fx-text-fill: #1a1a1a;");
                    lblNota.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 7px; -fx-text-fill: #1a1a1a;");
                    lblDesempenho.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 7px; -fx-text-fill: #1a1a1a;");

                    Label lblSala = new Label("Local: " + d[1]);
                    lblSala.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 7px; -fx-text-fill: #1a1a1a;");

                    card.getChildren().addAll(lblNome, lblSala, lblNota, lblDesempenho);
                } else {
                    card.setStyle("-fx-background-color: #a2d9a5; -fx-padding: 8px; -fx-background-radius: 2px; -fx-opacity: 0.9;");
                    lblNome.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 8px; -fx-text-fill: #0e3a11; -fx-font-weight: bold;");
                    lblNota.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 7px; -fx-text-fill: #0e3a11;");
                    lblDesempenho.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 7px; -fx-text-fill: #0e3a11;");

                    Label lblStatus = new Label("[APROVADO]");
                    lblStatus.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 6px; -fx-text-fill: #1f6f24;");

                    card.getChildren().addAll(lblNome, lblStatus, lblNota, lblDesempenho);
                }

                container.getChildren().add(card);
            }
        }

        Label lblScore = new Label("SCORE: " + scoreGeral);
        lblScore.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 10px; -fx-text-fill: #7fcbd2;");
        lblScore.setPadding(new javafx.geometry.Insets(15, 0, 0, 0));
        container.getChildren().add(lblScore);

        Label lblProgresso = new Label("CONCLUÍDO: " + progressoCurso + "%");
        lblProgresso.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 7px; -fx-text-fill: #7fcbd2;");
        lblProgresso.setPadding(new javafx.geometry.Insets(0, 0, 15, 0));
        container.getChildren().add(lblProgresso);
    }

    private void renderizarArmario(FlowPane grade, List<String> desbloqueados, List<String> equipados, Consumer<String> acaoToggle) {
        grade.getChildren().clear();

        for (String acessorio : desbloqueados) {
            if (acessorio.equals("padrão")) continue;

            Button btnItem = new Button();
            btnItem.getStyleClass().add("botao-retro");
            btnItem.setPrefSize(80, 80);

            if (equipados.contains(acessorio)) {
                btnItem.setStyle("-fx-background-color: #d46fac; -fx-border-color: #8c2a2a; " +
                        "-fx-border-width: 3px; -fx-padding: 0;");
            } else {
                btnItem.setStyle("-fx-background-color: #f8c5e6; -fx-border-color: #8c2a2a; " +
                        "-fx-border-width: 3px; -fx-padding: 0;");
            }

            try {
                String caminho = "/resources/skins/jogador/" + acessorio + "/idle/frente0.png";
                javafx.scene.image.ImageView icone = new javafx.scene.image.ImageView(new javafx.scene.image.Image(getClass().getResourceAsStream(caminho)));
                icone.setFitWidth(65);
                icone.setFitHeight(65);
                icone.setPreserveRatio(true);
                btnItem.setGraphic(icone);
            } catch (Exception e) {
                btnItem.setText(acessorio);
            }

            btnItem.setOnAction(e -> acaoToggle.accept(acessorio));
            grade.getChildren().add(btnItem);
        }
    }
}