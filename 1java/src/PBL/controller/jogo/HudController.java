package PBL.controller.jogo;

import PBL.controller.GameplayFacade;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.jogo.HudView;
import PBL.view.jogo.JogoView;
import PBL.view.jogo.OpcaoBotaoJogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Gerencia a lógica de atualização e interação da interface principal (HUD)*/

public class HudController {

    private final HudView view;

    //callbacks
    private final Consumer<String> aoViajarPara;
    private final Consumer<String> aoInterceptarAtividade;
    private final Runnable aoAbrirCelular;
    private final Runnable aoAvancarSemestre;


    private boolean atributosAbertos = false;

    public HudController(HudView view, Consumer<String> aoViajarPara, Consumer<String> aoInterceptarAtividade,
            Runnable aoAbrirCelular, Runnable aoAvancarSemestre) {

        this.view = view;
        this.aoViajarPara = aoViajarPara;
        this.aoInterceptarAtividade = aoInterceptarAtividade;
        this.aoAbrirCelular = aoAbrirCelular;
        this.aoAvancarSemestre = aoAvancarSemestre;
    }

    //se o atributo ta fechado, abre, se ta aberto, fecha
    public void alternarAtributos() {
        atributosAbertos = !atributosAbertos;
        JogoView.getInstance().getCelularLogic().forcarFechamento();

        if (atributosAbertos) {
            Map<String, Integer> atributos = GameplayFacade.getInstance().getAtributosJogador();
            view.mostrarAtributos(atributos);
            view.fecharPainelLateral();
            JogoView.getInstance().getCelularLogic().fecharCelular();
            view.atualizarFundoHUD("atributos"); //muda o hud para a tela de atributo
        }
        else {
            view.esconderAtributos();
            view.atualizarFundoHUD("normal"); //muda o hud para a tela padrao
        }
    }

    //chamado quando clica em outro elemento da hud
    public void forcarFechamentoAtributos() {
        if (atributosAbertos) {
            atributosAbertos = false;
            view.esconderAtributos();
            view.atualizarFundoHUD("normal");
        }
    }

    public boolean isAtributosAbertos() {
        return atributosAbertos;
    }


    public void abrirCelular() {
        forcarFechamentoAtributos();
        view.fecharPainelLateral();
        view.atualizarFundoHUD("celular"); //muda a hud para a com o celular
        aoAbrirCelular.run();
    }

    //chamado pelos pontos de interesse do cenario
    //monta as listas de rotas e atividades e abre ou fecha o painel lateral
    public void clicarPontoDeInteresse(List<String> rotasDisponiveis, List<String> atividadesDisponiveis) {
        //se ta aberto, fecha
        if (view.isPainelLateralVisivel()) {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);
            view.fecharPainelLateral();
            return;
        }

        //mostra as opções de caminho
        List<OpcaoBotaoJogo> opcRotas = new ArrayList<>();
        for (String destino : rotasDisponiveis) {
            opcRotas.add(new OpcaoBotaoJogo(destino, () -> aoViajarPara.accept(destino)));
        }

        //mostra as opções de atividade
        List<OpcaoBotaoJogo> opcAtvs = new ArrayList<>();
        for (String atv : atividadesDisponiveis) {opcAtvs.add(new OpcaoBotaoJogo(atv, () -> aoInterceptarAtividade.accept(atv)));
        }

        view.abrirPainelLateral(opcRotas, opcAtvs);
        forcarFechamentoAtributos();
        JogoView.getInstance().getCelularLogic().forcarFechamento();
    }

    public void fecharPainelLateral() {
        view.fecharPainelLateral();
    }

    public boolean isPainelLateralVisivel() {
        return view.isPainelLateralVisivel();
    }

    //ao clicar no botao de avancar semestre
    public void avancarSemestre() {
        JogoView.getInstance().getCelularLogic().forcarFechamento();
        aoAvancarSemestre.run(); //JogoView cuida da animação e delega ao SemestreController
    }

    public void atualizarHud() {
        if (view != null) {
            view.atualizarHUD(
                    GameplayFacade.getInstance().getDinheiroAtual(),
                    GameplayFacade.getInstance().getTempoAtual()
            );
        }
    }

}