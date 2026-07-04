package PBL.view.jogo;

import PBL.controller.GameplayFacade;
import PBL.controller.jogo.SemestreController;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import PBL.view.transicoes.TransicaoGeralView;
import PBL.view.transicoes.TransicaoProvaView;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.io.IOException;
import java.util.List;

/**Classe utilitária que coordena a transição de encerramento do semestre, exibindo o boletim e direcionando para a matrícula ou formatura.*/

public class FimSemestre{

    public static void exibirBoletimEFormatura(Runnable aoFinalizarAcoesDoBoletim) {
        try {
            FXMLLoader loader = new FXMLLoader(FimSemestre.class.getResource("/PBL/view/fxmls/transicoes/Provas.fxml"));
            Parent root = loader.load();
            TransicaoProvaView ctrl = loader.getController();

            Scene cenaBoletim = new Scene(root, 1280, 720);
            GerenciadorDeTelas.getInstance().adicionarCenaComScene("BOLETIM_FIM_SEMESTRE", cenaBoletim);
            GerenciadorDeTelas.getInstance().trocarPara("BOLETIM_FIM_SEMESTRE");

            String discente = java.util.Objects.requireNonNull(GameplayFacade.getInstance().getJogoAtual().getJogador().getNome());
            String periodoAtual = String.valueOf(GameplayFacade.getInstance().getJogoAtual().getJogador().getHistorico().getAprovadas().size() / 4 + 1);
            List<String[]> dadosNotas = GameplayFacade.getInstance().boletim();

            ctrl.exibirBoletim(discente, periodoAtual, dadosNotas, () -> {
                GerenciadorDeTelas.getInstance().removerCena("BOLETIM_FIM_SEMESTRE");
                aoFinalizarAcoesDoBoletim.run();
            });
        }
        catch (IOException e) {
            System.err.println(e.getMessage());
            aoFinalizarAcoesDoBoletim.run();
        }
    }

    public static void processarCenaMatriculaOuFormatura() {
        if (GameplayFacade.getInstance().getJogoAtual().getJogador().getHistorico().isFormado()) {
            try {
                FXMLLoader formaturaLoader = new FXMLLoader(FimSemestre.class.getResource("/PBL/view/fxmls/transicoes/formatura.fxml"));
                Parent formaturaRoot = formaturaLoader.load();
                Scene cenaFormatura = new Scene(formaturaRoot, 1280, 720);

                GerenciadorDeTelas.getInstance().adicionarCenaComScene("FORMATURA", cenaFormatura);
                GerenciadorDeTelas.getInstance().trocarPara("FORMATURA");
                GerenciadorDeAudio.getInstance().tocarMusica(GerenciadorDeAudio.MUSICA_FORMATURA);
            }
            catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
        else {
            try {
                GerenciadorDeTelas.getInstance().adicionarCena(GerenciadorDeTelas.MATRICULA, "/PBL/view/fxmls/jogo/MatriculaWeb.fxml");
                GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.MATRICULA);
            }
            catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
    }
}