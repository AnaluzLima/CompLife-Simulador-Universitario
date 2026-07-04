package PBL.controller.jogo;

import PBL.controller.GameplayFacade;
import PBL.exception.DesmaioException;
import PBL.exception.JogoException;
import PBL.view.jogo.DialogoView;
import PBL.view.jogo.JogoView;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Controla as interações de diálogo entre o jogador e os NPCs, gerenciando o estado da conversa e o acionamento de atividades.*/

public class DialogoController {

    private final DialogoView view;

    //callbacks
    private final Runnable aoAbrirDialogo;   //esconde hud, fecha celular etc
    private final Runnable aoFecharDialogo;  //restaura hud
    private final Consumer<String> aoAnimarDesmaio;
    private final Consumer<String> aoMostrarErro;
    private final BiConsumer<String, String> aoIniciarAtividade;

    private String npcSelecionado = null;

    public DialogoController(DialogoView view, Runnable aoAbrirDialogo, Runnable aoFecharDialogo,
            Consumer<String> aoAnimarDesmaio, Consumer<String> aoMostrarErro, BiConsumer<String, String> aoIniciarAtividade) {

        this.view = view;
        this.aoAbrirDialogo = aoAbrirDialogo;
        this.aoFecharDialogo = aoFecharDialogo;
        this.aoAnimarDesmaio = aoAnimarDesmaio;
        this.aoMostrarErro = aoMostrarErro;
        this.aoIniciarAtividade = aoIniciarAtividade;
    }

    //chamado quando o jogador clica em um npc no cenario
    public void abrirDialogo(String nomeNPC) {

        //mãeli é tratada como atividade não como diálogo
        if ((nomeNPC.equals("Mãeli")) || nomeNPC.equals("Maeli")) {
            JogoView.getInstance().getPopupsController().interceptarAcaoAtividade("Conversar com Maeli");
            return;
        }

        this.npcSelecionado = nomeNPC;
        String tipoNPC = getTipoNPC(nomeNPC);
        int nivel = GameplayFacade.getInstance().getNivelAmizadeNPC(nomeNPC);

        aoAbrirDialogo.run(); //JogoView esconde hud fecha celular/atributos etc
        view.abrirDialogo(nomeNPC, tipoNPC, nivel);
    }

    public String getTipoNPC(String nomeNPC){
        if (GameplayFacade.getInstance().isNPCProfessor(nomeNPC)){
            return "Professor";
        }
        else if (GameplayFacade.getInstance().isNPCAnimal(nomeNPC)){
            return "Animal";
        }
        else if (GameplayFacade.getInstance().isNPCFuncionario(nomeNPC)){
            return "Funcionario";
        }
        else{
            return "Colega";
        }
    }

    public void fecharDialogo() {
        if (!view.isVisivel()) return;

        this.npcSelecionado = null;
        view.fecharDialogo();
        aoFecharDialogo.run(); //restaura hud
    }

    //ao clicar em conversar com o npc, faz o tratamento para saber se esta interagindo com uma pessoa ou pet
    public void conversar() {
        if (npcSelecionado == null) return;

        try {
            if (GameplayFacade.getInstance().isNPCAnimal(npcSelecionado)) {
                interagirComPet();
            }
            else {
                String resposta = GameplayFacade.getInstance().conversarComNPC(npcSelecionado);
                view.mostrarResposta(resposta);
                JogoView.getInstance().getHudLogic().atualizarHud();
            }
        }
        catch (JogoException e) {
            fecharDialogo();
            if (e instanceof DesmaioException) {
                aoAnimarDesmaio.accept(e.getMessage());
            } else {
                aoMostrarErro.accept(e.getMessage());
            }
        }
    }

    //ao escolher pedir o contato do npc
    public void pedirContato() {
        if (npcSelecionado == null) return;

        try {
            String resposta = GameplayFacade.getInstance().pedirContatoNPC(npcSelecionado);
            view.mostrarResposta(resposta);
        }
        catch (JogoException e) {
            fecharDialogo();
            aoMostrarErro.accept(e.getMessage());
        }
    }

    //ao escolher tentr fazer carinho com o pet
    private void interagirComPet() throws JogoException {
        String nomeDoPet = npcSelecionado;
        fecharDialogo();

        boolean atacou = GameplayFacade.getInstance().interagirComPet(nomeDoPet);
        JogoView.getInstance().getHudLogic().atualizarHud();
        view.mostrarResultadoPet(nomeDoPet, atacou);
    }
}