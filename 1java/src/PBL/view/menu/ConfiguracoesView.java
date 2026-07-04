package PBL.view.menu;

import PBL.view.gerenciadores.GerenciadorDeAudio;
import PBL.view.gerenciadores.GerenciadorDeTelas;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Slider;

/**Gerencia a interface de ajustes do usuário, permitindo o controle de volume da musica e dos efeitos sonoros em tempo real.*/


public class ConfiguracoesView {

    @FXML private Slider sliderSom;
    @FXML private Slider sliderMusica;


    @FXML
    public void initialize() {

        Platform.runLater(() -> {
            GerenciadorDeAudio audio = GerenciadorDeAudio.getInstance();

            //inicializa com os dados atuais de áudio
            sliderSom.setValue(audio.getVolumeSfx());
            sliderMusica.setValue(audio.getVolumeMusica());

            //listeners gráaficos de movimentação dos Sliders
            sliderSom.valueProperty().addListener((obs, antigo, novo) -> {
                double vol = calcularVolumeValido(novo.doubleValue());
                audio.setVolumeSfx(vol);
            });

            sliderMusica.valueProperty().addListener((obs, antigo, novo) -> {
                double vol = calcularVolumeValido(novo.doubleValue());
                audio.setVolumeMusica(vol);
            });
        });
    }

    public double calcularVolumeValido(double volume) {
        if (volume < 0) return 0.0;
        if (volume > 1) return 1.0;
        return volume;
    }

    @FXML
    public void clicarFechar() {
        GerenciadorDeAudio.getInstance().tocarSfx(GerenciadorDeAudio.SFX_FECHAR);

        String telaParaVoltar = GerenciadorDeTelas.getInstance().getTelaAnterior();
        if (telaParaVoltar != null) {
            GerenciadorDeTelas.getInstance().trocarPara(telaParaVoltar);
        }
        else {
            GerenciadorDeTelas.getInstance().trocarPara(GerenciadorDeTelas.MENU);
        }
    }
}