package PBL.controller.menu;

/**Singleton que armazena temporariamente os dados do novo jogador durante o fluxo de criação da partida.*/

public class SessaoNovoJogo {

    private static SessaoNovoJogo instancia;

    private String nomeJogador;
    private String nomePartida;

    private SessaoNovoJogo() {}

    public static SessaoNovoJogo getInstancia() {
        if (instancia == null) {
            instancia = new SessaoNovoJogo();
        }
        return instancia;
    }

    //chamado pelo NovoJogoController ao clicar Próximo
    public void salvar(String nomeJogador, String nomePartida) {
        this.nomeJogador = nomeJogador;
        this.nomePartida = nomePartida;
    }

    //chamado pelo ResidenciaController ao escolher o spawn
    public String getNomeJogador(){
        return nomeJogador;
    }
    public String getNomePartida(){
        return nomePartida;
    }

    //limpa os dados após o jogo ser criado
    public void limpar() {
        this.nomeJogador = null;
        this.nomePartida = null;
    }
}
