package PBL.view.jogo;

import PBL.controller.GameplayFacade;
import PBL.controller.jogo.HudController;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**Responsável por renderizar o ambiente do jogo, configurando o fundo, a posição do jogador e os pontos de interação do cenário atual.*/

public class CenarioView {
    @FXML private Pane paneMundo;
    @FXML private ImageView imgMapa;
    @FXML private StackPane containerJogador;


    public void setImagem(String caminho) {
        try {
            imgMapa.setImage(new Image(getClass().getResourceAsStream(caminho)));
        }
        catch (NullPointerException e) {
            System.err.println("Imagem não encontrada: " + caminho);
        }
    }

    public void limparCamadasJogador() {
        containerJogador.getChildren().clear();
    }

    public StackPane getContainerJogador() {
        return containerJogador;
    }

    public Pane getPaneMundo() {
        return this.paneMundo;
    }

    public void renderizarAmbienteAtual(AnimacaoView animacao, PontoInteresseView pontoInteresseView, HudController hudLogic,
                                        Consumer<String> aoDispararDialogo) {

        String nomeLocal = GameplayFacade.getInstance().getNomeLocalAtual();
        var visual = LayoutCenarios.getVisualCenario(nomeLocal);

        this.setImagem(visual.caminhoImagem);
        containerJogador.setPrefSize(visual.tamanhoJogador, visual.tamanhoJogador);
        containerJogador.setLayoutX(visual.spawnX);
        containerJogador.setLayoutY(visual.spawnY);
        this.limparCamadasJogador();

        animacao.inicializarCamadasJogador(containerJogador, visual.tamanhoJogador);
        animacao.setAcessoriosEquipados(GameplayFacade.getInstance().getAcessoriosEquipados());
        animacao.iniciarAnimacaoIdle();

        pontoInteresseView.limparBotoes(paneMundo);
        boolean emGreve = GameplayFacade.getInstance().isUniversidadeEmGreve();

        if (emGreve) {
            paneMundo.getChildren().removeIf(node ->
                    node instanceof ImageView && node != containerJogador && node.getId() == null
            );
        }
        else {
            List<LayoutNPCs.DadosNPC> npcs = LayoutNPCs.getNPCsDoLocal(nomeLocal);
            animacao.renderizarNPCs(paneMundo, npcs, npcClicado -> aoDispararDialogo.accept(npcClicado));
        }

        hudLogic.fecharPainelLateral();

        Map<String, LayoutCenarios.DirecaoCenario> direcoes = LayoutCenarios.getDirecoesLocal(nomeLocal);
        List<String> conexoes = GameplayFacade.getInstance().getNomesConexoesLocalAtual();
        List<String> atividades = GameplayFacade.getInstance().getNomesAtividadesLocalAtual();

        for (LayoutCenarios.DirecaoCenario dir : direcoes.values()) {
            pontoInteresseView.criarPontoInteracao(paneMundo, dir.x, dir.y, () -> {
                List<String> rotasAqui = conexoes.stream().filter(dir.itensNestaDirecao::contains).toList();
                List<String> atvsAqui = atividades.stream().filter(dir.itensNestaDirecao::contains).toList();
                hudLogic.clicarPontoDeInteresse(rotasAqui, atvsAqui);
            });
        }
    }

}