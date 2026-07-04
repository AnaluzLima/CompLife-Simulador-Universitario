package PBL.controller.jogo;

import PBL.controller.GameplayFacade;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.jogo.CelularView;
import PBL.view.jogo.LayoutNPCs;

import java.util.List;

/** Controla a interface do celular do jogador, gerenciando a navegação entre apps*/

public class CelularController {

    private final CelularView view;

    //callback
    private final Runnable aoAbrirCelular;
    private final Runnable aoFecharCelular;
    private final Runnable aoRecarregarCenario; //usado apos equipar acessório

    public CelularController(CelularView view, Runnable aoAbrirCelular, Runnable aoFecharCelular, Runnable aoRecarregarCenario) {
        this.view = view;
        this.aoAbrirCelular = aoAbrirCelular;
        this.aoFecharCelular = aoFecharCelular;
        this.aoRecarregarCenario = aoRecarregarCenario;
    }

    //chamado pelo JogoView quando o jogador clica no botão do celular na hud
    public void abrirCelular() {
        view.mostrarCelular();
        aoAbrirCelular.run(); //avisa JogoView para atualizar o fundo da hud
    }

    //chamado pelo botão de fechar do FXML do celular
    public void fecharCelular() {
        if (!view.isVisivelCelular()) return;

        if (view.isVisivelAppOuArmario()) {
            //se está dentro de um app volta pro menu de ícones
            view.voltarParaMenu();
        } else {
            //se está no menu principal fecha o celular
            view.esconderCelular();
            aoFecharCelular.run(); //avisa JogoView para restaurar hud normal
        }
    }

    //força o fechamento completo
    public void forcarFechamento() {
        if (view.isVisivelCelular()) {
            view.esconderCelular();
            aoFecharCelular.run();
        }
    }

    public boolean isCelularVisivel() {
        return view.isVisivelCelular();
    }

    //abre o aplicativo de contatos
    public void abrirContatos() {
        List<String> contatos = GameplayFacade.getInstance().getNomesContatos();
        view.mostrarAppContatos(contatos, this::selecionarContato);
    }

    public void selecionarContato(String nomeNPC) {
        String nomeLocal = LayoutNPCs.getLocalizacaoNPC(nomeNPC);
        //informa por mensagem se o npc está na uefs ou nao
        String localMsg = "";
        if(GameplayFacade.getInstance().isUniversidadeEmGreve()){
            localMsg = "A UEFS está em greve, não estou na Universidade.";
        }
        else{
            localMsg = "Estou na UEFS: " + nomeLocal;
        }


        int nivelRelacao = GameplayFacade.getInstance().getNivelAmizadeNPC(nomeNPC);
        view.mostrarDetalheContato(nomeNPC, localMsg, nivelRelacao, this::abrirContatos);
    }

    //abre o historico de atividades realizadas pelo jogador
    public void abrirTarefas() {
        List<String> historico = GameplayFacade.getInstance().getHistoricoTarefasCelular();
        view.mostrarAppTarefas(historico);
    }

    //abre o portal do aluno
    public void abrirPortal() {
        List<String[]> disciplinas = GameplayFacade.getInstance().getDadosPortalDisciplinas();
        double score = GameplayFacade.getInstance().getScoreGeralPortal();
        view.mostrarAppPortal(disciplinas, score);
    }

    //mostra os acessórios do jogador
    public void abrirArmario() {
        List<String> desbloqueados = GameplayFacade.getInstance().getAcessoriosDesbloqueados();
        List<String> equipados = GameplayFacade.getInstance().getAcessoriosEquipados();
        view.mostrarAppArmario(desbloqueados, equipados, this::toggleAcessorio);
    }

    //equipar e desequipar o acessorio
    private void toggleAcessorio(String acessorio) {
        try {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_CLIQUE);
            GameplayFacade.getInstance().alternarAcessorio(acessorio);
            aoRecarregarCenario.run(); //avisa JogoView para recarregar sprites do jogador
            abrirArmario(); //recarrega o armário para atualizar o destaque dos botões
        } catch (JogoException e) {
            System.err.println(e.getMessage());
        }
    }
}