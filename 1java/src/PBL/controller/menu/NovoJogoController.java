package PBL.controller.menu;

import PBL.controller.SaveFacade;
import PBL.exception.JogoException;

/**Valida os dados de entrada para criação de uma nova partida, garantindo a integridade dos nomes e checando duplicidade de slots de salvamento.*/

public class NovoJogoController {

    private final SaveFacade persistencia;
    private final Runnable aoAvancarParaResidencia;
    private final java.util.function.Consumer<String> aoFalharValidacao;

    public NovoJogoController(Runnable aoAvancarParaResidencia, java.util.function.Consumer<String> aoFalharValidacao) {
        this.aoAvancarParaResidencia = aoAvancarParaResidencia;
        this.aoFalharValidacao = aoFalharValidacao;
        this.persistencia = SaveFacade.getInstance();
    }


    public void validarEConfigurarSessao(String nomePartida, String nomeJogador) {
        if (nomePartida == null || nomePartida.trim().isEmpty() || nomeJogador == null || nomeJogador.trim().isEmpty()) {
            aoFalharValidacao.accept("Preencha todos os campos!");
            return;
        }

        if ((nomePartida.trim()).length() > 20) {
            aoFalharValidacao.accept("O nome da partida deve ter no máximo 20 caracteres!");
            return;
        }
        if ((nomeJogador.trim()).length() > 20) {
            aoFalharValidacao.accept("O nome do jogador deve ter no máximo 20 caracteres!");
            return;
        }

        try {
            if (persistencia != null && persistencia.saveExiste(nomePartida.trim())) {
                aoFalharValidacao.accept("Erro: Já existe um save com o nome '" + nomePartida.trim() + "'!");
                return;
            }

            //salva os dados
            SessaoNovoJogo.getInstancia().salvar(nomeJogador.trim(), nomePartida.trim());
            aoAvancarParaResidencia.run();

        }
        catch (JogoException e) {
            System.err.println(e.getMessage());
        }
    }
}