package PBL.controller.menu;

import PBL.controller.SaveFacade;
import PBL.exception.JogoException;
import PBL.view.gerenciadores.GerenciadorDeAudio;
import java.util.List;
import java.util.function.Consumer;

/**Gerencia as operações de carregamento e exclusão de arquivos de salvamento, servindo de ponte entre a persistência e a interface do usuário.*/

public class CarregarJogoController {

    private final SaveFacade persistencia;
    private final Runnable aoAtualizarListaVisual;
    private final Consumer<Integer> aoIniciarSessaoVisual;
    private final Consumer<String> aoExibirErro;

    public CarregarJogoController(Runnable aoAtualizarListaVisual, Consumer<Integer> aoIniciarSessaoVisual, Consumer<String> aoExibirErro){
        this.aoAtualizarListaVisual = aoAtualizarListaVisual;
        this.aoIniciarSessaoVisual = aoIniciarSessaoVisual;
        this.aoExibirErro = aoExibirErro;
        this.persistencia = SaveFacade.getInstance();
    }

    //pega do arquivo os saves
    public List<String> obterSlotsSaves() throws JogoException {
        return persistencia.listarSalvesDisponiveis();
    }

    public void carregarPartida(String slot) {
        try {
            persistencia.setJogoAtivo(persistencia.carregarJogoExistente(slot));
            aoIniciarSessaoVisual.accept(persistencia.getJogoAtivo().getJogador().getSemestre());
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_INICIAR);

        }
        catch (JogoException e) {
            aoExibirErro.accept("Você já zerou este jogo, inicie um novo!");
        }
    }

    public void deletarPartida(String slot) {
        try {
            persistencia.apagarSave(slot);
            aoAtualizarListaVisual.run();
        }
        catch (JogoException e) {
            GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_NEGAR);
            System.err.println(e.getMessage());
        }
    }
}