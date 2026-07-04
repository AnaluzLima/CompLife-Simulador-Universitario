package PBL.view.gerenciadores;

import PBL.view.transicoes.TransicaoSemestreView;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**Gerenciador Singleton que controla a troca de cenas e a navegação entre as diferentes telas do jogo.*/

public class GerenciadorDeTelas {
    private static GerenciadorDeTelas instance;

    private String telaAtual;
    private String telaAnterior; //foi necessario fazer a tela anterior para as configurações conhecerem o caminho de volta

    //palco para todas as cenas
    private Stage stage;
    //map de cenas
    private final Map<String, Scene> cenas = new HashMap<>();

    //telas
    public static final String MENU = "menu";
    public static final String NOVO_JOGO = "novoJogo";
    public static final String CARREGAR = "carregar";
    public static final String CONFIGURACOES = "configuracoes";
    public static final String JOGO = "jogo";
    public static final String ESCOLHER_SPAWN = "escolherSpawn";

    public static final String MATRICULA = "matricula";
    public static final String MINIGAME = "minigame";

    //transições
    public static final String T_SEMESTRE = "inicioSemestre";
    public static final String T_PROVA = "prova";

    //singleton
    public static GerenciadorDeTelas getInstance() {
        if (instance == null) {
            instance = new GerenciadorDeTelas();
        }
        return instance;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    //carrega um fxml e guarda a scene no map com o nome
    public void adicionarCena(String nome, String caminhoFxml) throws IOException {
        if (!this.cenas.containsKey(nome)) {
            Parent root = FXMLLoader.load(getClass().getResource(caminhoFxml)); //instancia cada componente e cria uma árvore
            this.cenas.put(nome, new Scene(root, 1280, 720));
        }
    }

    public void adicionarCenaComScene(String nome, Scene scene) {
        this.cenas.put(nome, scene);
    }

    public void trocarPara(String nome) {
        Scene cena = this.cenas.get(nome);

        if (cena == null) {
            System.err.println("Tela '" + nome + "' não foi carregada");
            return;
        }

        this.telaAnterior = this.telaAtual;
        this.telaAtual = nome;

        this.stage.setScene(cena);
    }

    public void removerCena(String nome) {
        this.cenas.remove(nome);
    }

    public void trocarParaInicioSemestre(int numeroSemestre) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("PBL/view/fxmls/transicoes/InicioSemestre.fxml"));

        //sempre recarrega para atualizar o semestre
        Parent root = loader.load();

        //acessa o controller para colocar o número do semestre
        TransicaoSemestreView ctrl = loader.getController();
        ctrl.setSemestre(numeroSemestre);

        this.cenas.put(GerenciadorDeTelas.T_SEMESTRE, new Scene(root, 1280, 720));
        this.stage.setScene(cenas.get(GerenciadorDeTelas.T_SEMESTRE));
    }

    public String getTelaAnterior() {
        return this.telaAnterior;
    }

}