package PBL.view.jogo;

/**Representa um modelo de dados para botões, vinculando um nome de exibição a uma ação a ser executada no clique.*/

public class OpcaoBotaoJogo {
    private final String nome;
    private final Runnable acao; //armazena o metodo para ser executado depois

    public OpcaoBotaoJogo(String nome, Runnable acao) {
        this.nome = nome;
        this.acao = acao;
    }

    public String getNome() { return nome; }
    public Runnable getAcao() {
        return acao;
    }
}
