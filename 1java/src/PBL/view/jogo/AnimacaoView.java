package PBL.view.jogo;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**Gerencia a renderização e animação dos sprites do jogador e NPCs, incluindo o controle de camadas, direções e cache de imagens.*/

public class AnimacaoView {
    private final Map<String, ImageView> camadasVisuais = new HashMap<>();

    //pra não ficar recarregando a imagem o tempo todo
    private static final Map<String, Image> cacheImagens = new HashMap<>();

    private String direcaoAtual = "frente";
    private int frameIdle = 0;
    private Timeline animacaoIdle;
    private List<String> roupasAtuais = new ArrayList<>();
    private final List<ImageView> npcsRenderizados = new ArrayList<>();

    public void inicializarCamadasJogador(StackPane containerJogador, double tamanhoDinamico) {
        String[] ordemDeRenderizacao = {"base", "camisaEcomp", "oculos", "luva", "folhas", "flor", "blushed", "damage"};

        for (String nomeCamada : ordemDeRenderizacao) {
            ImageView imgLayer = new ImageView();
            imgLayer.setFitWidth(tamanhoDinamico);
            imgLayer.setFitHeight(tamanhoDinamico);
            imgLayer.setPreserveRatio(true);

            camadasVisuais.put(nomeCamada, imgLayer);
            containerJogador.getChildren().add(imgLayer);
        }
    }

    public void iniciarAnimacaoIdle() {
        if (animacaoIdle != null) {
            animacaoIdle.stop();
        }

        atualizarSprites("idle", direcaoAtual, frameIdle);

        animacaoIdle = new Timeline(new KeyFrame(Duration.millis(500), event -> {
            frameIdle = (frameIdle == 0) ? 1 : 0;
            atualizarSprites("idle", direcaoAtual, frameIdle);

            //anima os NPCs da tela junto com o jogador
            for (ImageView npc : npcsRenderizados) {
                String caminhoBase = (String) npc.getProperties().get("caminhoBase");
                if (caminhoBase != null) {
                    String novoCaminho = caminhoBase + frameIdle + ".png";
                    atualizarImagemCamadaNPC(npc, novoCaminho);
                }
            }
        }));
        animacaoIdle.setCycleCount(Timeline.INDEFINITE);
        animacaoIdle.play();
    }

    private void atualizarImagemCamadaNPC(ImageView npc, String caminhoRecurso) {
        try {
            if (!cacheImagens.containsKey(caminhoRecurso)) {
                cacheImagens.put(caminhoRecurso, new Image(getClass().getResourceAsStream(caminhoRecurso)));
            }
            npc.setImage(cacheImagens.get(caminhoRecurso));
        }
        catch (Exception ignored) {}
    }

    public void pausarAnimacao() {
        if (animacaoIdle != null) animacaoIdle.pause();
    }

    public void retomarAnimacao() {
        if (animacaoIdle != null) animacaoIdle.play();
    }

    public void direcaoSprite(double mouseX, double mouseY, StackPane containerJogador) {
        double jogadorCentroX = containerJogador.getLayoutX() + (containerJogador.getWidth() / 2);
        double jogadorCentroY = containerJogador.getLayoutY() + (containerJogador.getHeight() / 2);

        double dx = mouseX - jogadorCentroX;
        double dy = mouseY - jogadorCentroY;

        String novaDirecao;
        if (Math.abs(dx) > Math.abs(dy)) {
            novaDirecao = (dx > 0) ? "direita" : "esquerda";
        }
        else {
            novaDirecao = (dy > 0) ? "frente" : "costas";
        }
        if (!novaDirecao.equals(this.direcaoAtual)) {
            this.direcaoAtual = novaDirecao;
            atualizarSprites("idle", this.direcaoAtual, this.frameIdle);
        }
    }

    public void atualizarSprites(String acao, String direcaoAtual, int frameIdle) {
        String frame = direcaoAtual + frameIdle;

        //atualiza o corpo base
        String caminhoBase = "/resources/skins/jogador/" + acao + "/" + frame + ".png";
        atualizarImagemCamada("base", caminhoBase);

        //atualiza cada acessório que o jogador está vestindo
        if (this.roupasAtuais != null) {
            for (String acessorio : this.roupasAtuais) {
                //corpo
                if (acessorio.equals("padrão")) continue;

                //o nome do item é identico ao nome da pasta
                String caminhoAcessorio = "/resources/skins/jogador/" + acessorio + "/" + acao + "/" + frame + ".png";

                atualizarImagemCamada(acessorio, caminhoAcessorio);
            }
        }
    }

    //le a imagem do cache ao invés do disco
    private void atualizarImagemCamada(String nomeCamada, String caminhoRecurso) {
        try {
            //se a imagem aidna nao ta na memória, pega do disco
            if (!cacheImagens.containsKey(caminhoRecurso)) {
                Image novaImagem = new Image(getClass().getResourceAsStream(caminhoRecurso));
                cacheImagens.put(caminhoRecurso, novaImagem);
            }

            //pega a imagem direto da memória ram
            Image imagemEmCache = cacheImagens.get(caminhoRecurso);
            camadasVisuais.get(nomeCamada).setImage(imagemEmCache);

        }
        catch (Exception e) {
            //ignora
        }
    }

    public void renderizarNPCs(Pane paneMundo, List<LayoutNPCs.DadosNPC> npcs, java.util.function.Consumer<String> aoClicarNPC) {
        //limpa a sala anterior
        for (ImageView npcImg : npcsRenderizados) {
            paneMundo.getChildren().remove(npcImg);
        }
        npcsRenderizados.clear();

        for (LayoutNPCs.DadosNPC npc : npcs) {
            ImageView imgNPC = new ImageView();
            imgNPC.setFitWidth(npc.tamanho);
            imgNPC.setFitHeight(npc.tamanho);
            imgNPC.setPreserveRatio(true);
            imgNPC.setLayoutX(npc.x);
            imgNPC.setLayoutY(npc.y);

            //tira o "0.png" para ver a base e fazer a animação
            String caminhoBase = npc.caminhoSprite.replace("0.png", "");
            imgNPC.getProperties().put("caminhoBase", caminhoBase);

            atualizarImagemCamadaNPC(imgNPC, npc.caminhoSprite);

            //faz o npc agir como um botão
            imgNPC.setOnMouseClicked(e -> aoClicarNPC.accept(npc.nomeNPC));
            imgNPC.setCursor(javafx.scene.Cursor.HAND);

            npcsRenderizados.add(imgNPC);
            paneMundo.getChildren().add(imgNPC);
        }
    }
    public void setAcessoriosEquipados(List<String> acessorios) {
        this.roupasAtuais = acessorios;

        //limpa as camadas que foram desequipadas
        for (String nomeCamada : camadasVisuais.keySet()) {
            if (!nomeCamada.equals("base") && !roupasAtuais.contains(nomeCamada)) {
                ImageView layer = camadasVisuais.get(nomeCamada);
                if (layer != null) layer.setImage(null);
            }
        }
    }

    public void redimensionarJogador(double novoTamanho) {
        for (ImageView imgLayer : camadasVisuais.values()) {
            imgLayer.setFitWidth(novoTamanho);
            imgLayer.setFitHeight(novoTamanho);
        }
    }
}
