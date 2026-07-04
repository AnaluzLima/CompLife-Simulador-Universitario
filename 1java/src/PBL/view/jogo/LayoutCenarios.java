package PBL.view.jogo;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**Classe de configuração que mapeia os cenários do jogo, definindo posições de spawn, dimensões de sprites e caminhos de imagens.*/

public class LayoutCenarios {
    //dados de fundo e posição do jogador
    public static class DadosCenario {
        public final String caminhoImagem;
        public final double spawnX;
        public final double spawnY;
        public final double tamanhoJogador;

        public DadosCenario(String img, double x, double y, double tamanho) {
            this.caminhoImagem = img;
            this.spawnX = x;
            this.spawnY = y;
            this.tamanhoJogador = tamanho;
        }
    }

    private static final Map<String, DadosCenario> cenariosVisuais = new HashMap<>();

    static {
        //coloca as imagens do locais e define a posição/tamanho do jogador nesse cenário especifico
        cenariosVisuais.put("Ponto de Ônibus", new DadosCenario("/resources/Locais/PontoOnibusLocal.png", 350.0, 420.0, 200.0));
        cenariosVisuais.put("Portão Lateral", new DadosCenario("/resources/Locais/PortaoLateralLocal.png", 530.0, 500.0, 220.0));
        cenariosVisuais.put("Entrada da Biblioteca", new DadosCenario("/resources/Locais/EntradaBibliotecaLocal.png", 670.0, 500.0, 150.0));
        cenariosVisuais.put("Biblioteca", new DadosCenario("/resources/Locais/BibliotecaLocal.png", 570.0, 580.0, 150.0));
        cenariosVisuais.put("Bandejão", new DadosCenario("/resources/Locais/Bandejao.png", 541.0, 477.0, 210.0));
        cenariosVisuais.put("Entrada do Bandejão", new DadosCenario("/resources/Locais/EntradaBandejao.png", 173.0, 407.0, 330.0));
        cenariosVisuais.put("Feirinha", new DadosCenario("/resources/Locais/Feirinha.png", 510.0, 400.0, 280.0));
        cenariosVisuais.put("Praça do Borogodó", new DadosCenario("/resources/Locais/PracaBorogodo.png",  786.0, 445.0, 270.0));
        cenariosVisuais.put("Praça do Pôr do Sol", new DadosCenario("/resources/Locais/PracaSol.png",  131.0, 372.0, 245.0));
        cenariosVisuais.put("Quadra", new DadosCenario("/resources/Locais/Quadra.png", 67.0, 389.0, 150.0));
        cenariosVisuais.put("Colegiado", new DadosCenario("/resources/Locais/Colegiado.png", 545.0, 450.0, 200.0));

        cenariosVisuais.put("Cantina do M3", new DadosCenario("/resources/Locais/M3.png", 293.0, 300.0, 160.0));
        cenariosVisuais.put("Cantina do M1", new DadosCenario("/resources/Locais/M1.png", 293.0, 300.0, 160.0));
        cenariosVisuais.put("Cantina do M5", new DadosCenario("/resources/Locais/M5.png", 293.0, 300.0, 160.0));
        cenariosVisuais.put("Cantina do M7", new DadosCenario("/resources/Locais/M7.png", 293.0, 300.0, 160.0));

        cenariosVisuais.put("Módulo 1", new DadosCenario("/resources/Locais/CorredorModulos.png", 541, 400.0, 200.0));
        cenariosVisuais.put("Módulo 2", new DadosCenario("/resources/Locais/CorredorModulos.png", 541, 400.0, 200.0));
        cenariosVisuais.put("Módulo 3", new DadosCenario("/resources/Locais/CorredorModulos.png", 541, 415.0, 200.0));
        cenariosVisuais.put("Módulo 4", new DadosCenario("/resources/Locais/CorredorModulos.png", 541, 400.0, 200.0));
        cenariosVisuais.put("Módulo 5", new DadosCenario("/resources/Locais/CorredorModulos.png", 541, 400.0, 200.0));
        cenariosVisuais.put("Módulo 6", new DadosCenario("/resources/Locais/CorredorModulos.png", 541, 400.0, 200.0));
        cenariosVisuais.put("Módulo 7", new DadosCenario("/resources/Locais/CorredorModulos.png", 541, 400.0, 200.0));

        cenariosVisuais.put("PAT 1", new DadosCenario("/resources/Locais/CorredorAulas.png", 377.0, 390.0, 263.0));
        cenariosVisuais.put("PAT 2", new DadosCenario("/resources/Locais/CorredorAulas.png", 377.0, 390.0, 263.0));
        cenariosVisuais.put("PAT 3", new DadosCenario("/resources/Locais/CorredorAulas.png", 377.0, 390.0, 263.0));
        cenariosVisuais.put("PAT 4", new DadosCenario("/resources/Locais/CorredorAulas.png", 377.0, 390.0, 263.0));
        cenariosVisuais.put("PAT 5", new DadosCenario("/resources/Locais/CorredorAulas.png", 377.0, 390.0, 263.0));
        cenariosVisuais.put("PAT 7", new DadosCenario("/resources/Locais/CorredorAulas.png", 377.0, 390.0, 263.0));
        cenariosVisuais.put("LEDS", new DadosCenario("/resources/Locais/LEDS.png", 513.0, 435.0, 253.0));

    }

    public static DadosCenario getVisualCenario(String nomeLocal){
        return cenariosVisuais.getOrDefault(nomeLocal,
                new DadosCenario("/resources/Locais/LugarDefault.png", 640.0, 360.0, 150.0));
    }

    //direções e zonas

    public static class DirecaoCenario {
        public final double x;
        public final double y;
        public final List<String> itensNestaDirecao;

        public DirecaoCenario(double x, double y, java.util.List<String> itens) {
            this.x = x;
            this.y = y;
            this.itensNestaDirecao = itens;
        }
    }

    //mapeia o nome do local -> nome da direção -> dados da direção
    private static final Map<String, Map<String, DirecaoCenario>> direcoes = new HashMap<>();

    static {
        //PONTO DE ÔNIBUS
        Map<String, DirecaoCenario> pontoOnibus = new HashMap<>();
        pontoOnibus.put("Esquerda", new DirecaoCenario(780.0, 460.0,
                Arrays.asList("Descansar em casa", "Estudar em Casa", "Ir ao Médico", "Sair para se divertir")));

        pontoOnibus.put("Rua", new DirecaoCenario(500.0, 653.0,
                Arrays.asList("Módulo 7", "Módulo 6", "Módulo 5", "Entrada da Biblioteca",
                        "Módulo 4", "Cantina do M3", "Módulo 2", "Módulo 1", "Feirinha")));
        direcoes.put("Ponto de Ônibus", pontoOnibus);

        //PORTÃO LATERAL
        Map<String, DirecaoCenario> portao = new HashMap<>();
        portao.put("Saída", new DirecaoCenario(630.0, 450.0,
                Arrays.asList("Descansar em casa", "Estudar em Casa", "Sair para se divertir", "Assistir Aula")));

        portao.put("Baixo", new DirecaoCenario(770.0, 680.0,
                Arrays.asList("Entrada do Bandejão", "Entrada da Biblioteca", "Cantina do M3")));
        direcoes.put("Portão Lateral", portao);

        //ENTRADA DA BIBLIOTECA
        Map<String, DirecaoCenario> entradaBiblioteca = new HashMap<>();
        entradaBiblioteca.put("Porta", new DirecaoCenario(628.0, 530.0,
                Arrays.asList("Biblioteca")));

        entradaBiblioteca.put("Baixo", new DirecaoCenario(800.0, 680.0,
                Arrays.asList("Módulo 5", "Módulo 4", "Ponto de Ônibus")));

        entradaBiblioteca.put("Esquerda", new DirecaoCenario(520.0, 680.0,
                Arrays.asList("Portão Lateral")));

        direcoes.put("Entrada da Biblioteca", entradaBiblioteca);

        //BIBLIOTECA
        Map<String, DirecaoCenario> biblioteca = new HashMap<>();
        biblioteca.put("Escada", new DirecaoCenario(140.0, 370.0,
                Arrays.asList("Estudar")));

        biblioteca.put("Sair", new DirecaoCenario(770.0, 680.0,
                Arrays.asList("Entrada da Biblioteca")));

        direcoes.put("Biblioteca", biblioteca);

        //CANTINA DO 1
        Map<String, DirecaoCenario> cantina1 = new HashMap<>();
        cantina1.put("Cantinar", new DirecaoCenario(700.0, 300.0,
                Arrays.asList("Comprar Comida")));
        cantina1.put("cima", new DirecaoCenario(400.0, 290.0,
                Arrays.asList("Ponto de Ônibus")));
        cantina1.put("baixo", new DirecaoCenario(171.0, 527.0,
                Arrays.asList("Módulo 1")));
        cantina1.put("direita", new DirecaoCenario(1200.0, 449.0,
                Arrays.asList("Módulo 2")));

        direcoes.put("Cantina do M1", cantina1);

        //CANTINA DO 3
        Map<String, DirecaoCenario> cantina3 = new HashMap<>();
        cantina3.put("Cantinar", new DirecaoCenario(700.0, 300.0,
                Arrays.asList("Comprar Comida")));
        cantina3.put("cima", new DirecaoCenario(400.0, 290.0,
                Arrays.asList("Ponto de Ônibus", "Portão Lateral")));
        cantina3.put("baixo", new DirecaoCenario(171.0, 527.0,
                Arrays.asList("Módulo 3")));
        cantina3.put("esquerda", new DirecaoCenario(41.0, 358.0,
                Arrays.asList("Módulo 2")));
        cantina3.put("direita", new DirecaoCenario(1200.0, 449.0,
                Arrays.asList("Módulo 4")));

        direcoes.put("Cantina do M3", cantina3);

        //CANTINA DO 5
        Map<String, DirecaoCenario> cantina5 = new HashMap<>();
        cantina5.put("Cantinar", new DirecaoCenario(700.0, 300.0,
                Arrays.asList("Comprar Comida")));
        cantina5.put("cima", new DirecaoCenario(400.0, 290.0,
                Arrays.asList("Ponto de Ônibus", "Biblioteca")));
        cantina5.put("baixo", new DirecaoCenario(171.0, 527.0,
                Arrays.asList("Módulo 5")));
        cantina5.put("esquerda", new DirecaoCenario(41.0, 358.0,
                Arrays.asList("Módulo 4")));
        cantina5.put("direita", new DirecaoCenario(1200.0, 449.0,
                Arrays.asList("Módulo 6")));

        direcoes.put("Cantina do M5", cantina5);

        //CANTINA DO 7
        Map<String, DirecaoCenario> cantina7 = new HashMap<>();
        cantina7.put("Cantinar", new DirecaoCenario(700.0, 300.0,
                Arrays.asList("Comprar Comida")));
        cantina7.put("baixo", new DirecaoCenario(171.0, 527.0,
                Arrays.asList("Módulo 7")));
        cantina7.put("esquerda", new DirecaoCenario(41.0, 358.0,
                Arrays.asList("Módulo 6")));
        cantina7.put("direita", new DirecaoCenario(1200.0, 449.0,
                Arrays.asList("Praça do Pôr do Sol")));

        direcoes.put("Cantina do M7", cantina7);

        //CORREDOR DO 1
        Map<String, DirecaoCenario> modulo1 = new HashMap<>();
        modulo1.put("cima", new DirecaoCenario(626.0, 324.0,
                Arrays.asList("Cantina do M1")));

        modulo1.put("baixo", new DirecaoCenario(626.0, 673.0,
                Arrays.asList("PAT 1")));

        modulo1.put("direita", new DirecaoCenario(987.0, 420.0,
                Arrays.asList("Módulo 2")));

        direcoes.put("Módulo 1", modulo1);

        //CORREDOR DO 2
        Map<String, DirecaoCenario> modulo2 = new HashMap<>();
        modulo2.put("cima", new DirecaoCenario(626.0, 324.0,
                Arrays.asList("Feirinha")));

        modulo2.put("baixo", new DirecaoCenario(626.0, 673.0,
                Arrays.asList("PAT 2")));

        modulo2.put("esquerda", new DirecaoCenario(291.0, 509.0,
                Arrays.asList("Módulo 1")));

        modulo2.put("direita", new DirecaoCenario(987.0, 420.0,
                Arrays.asList("Praça do Borogodó")));

        direcoes.put("Módulo 2", modulo2);

        //CORREDOR DO 3
        Map<String, DirecaoCenario> modulo3 = new HashMap<>();
        modulo3.put("cima", new DirecaoCenario(626.0, 324.0,
                Arrays.asList("Cantina do M3")));

        modulo3.put("baixo", new DirecaoCenario(626.0, 673.0,
                Arrays.asList("PAT 3")));

        modulo3.put("esquerda", new DirecaoCenario(291.0, 509.0,
                Arrays.asList("Praça do Borogodó")));

        modulo3.put("direita", new DirecaoCenario(987.0, 420.0,
                Arrays.asList("LEDS", "Módulo 4", "Assistir Aula")));

        direcoes.put("Módulo 3", modulo3);

        //CORREDOR DO 4
        Map<String, DirecaoCenario> modulo4 = new HashMap<>();
        modulo4.put("cima", new DirecaoCenario(626.0, 324.0,
                Arrays.asList("Entrada da Biblioteca")));

        modulo4.put("baixo", new DirecaoCenario(626.0, 673.0,
                Arrays.asList("PAT 4")));

        modulo4.put("esquerda", new DirecaoCenario(291.0, 509.0,
                Arrays.asList("Módulo 3")));

        modulo4.put("direita", new DirecaoCenario(987.0, 420.0,
                Arrays.asList("Módulo 5")));

        direcoes.put("Módulo 4", modulo4);

        //CORREDOR DO 5
        Map<String, DirecaoCenario> modulo5 = new HashMap<>();
        modulo5.put("cima", new DirecaoCenario(626.0, 324.0,
                Arrays.asList("Cantina do M5")));

        modulo5.put("baixo", new DirecaoCenario(626.0, 673.0,
                Arrays.asList("PAT 5")));

        modulo5.put("esquerda", new DirecaoCenario(291.0, 509.0,
                Arrays.asList("Módulo 4")));

        modulo5.put("direita", new DirecaoCenario(987.0, 420.0,
                Arrays.asList("Módulo 6")));

        direcoes.put("Módulo 5", modulo5);

        //CORREDOR DO 6
        Map<String, DirecaoCenario> modulo6 = new HashMap<>();
        modulo6.put("cima", new DirecaoCenario(626.0, 324.0,
                Arrays.asList("Ponto de Ônibus")));


        modulo6.put("esquerda", new DirecaoCenario(291.0, 509.0,
                Arrays.asList("Módulo 5")));

        modulo6.put("direita", new DirecaoCenario(987.0, 420.0,
                Arrays.asList("Módulo 7")));

        direcoes.put("Módulo 6", modulo6);

        //CORREDOR DO 7
        Map<String, DirecaoCenario> modulo7 = new HashMap<>();
        modulo7.put("cima", new DirecaoCenario(626.0, 324.0,
                Arrays.asList("Cantina do M7")));

        modulo7.put("baixo", new DirecaoCenario(626.0, 673.0,
                Arrays.asList("PAT 7")));

        modulo7.put("esquerda", new DirecaoCenario(291.0, 509.0,
                Arrays.asList("Módulo 6")));

        direcoes.put("Módulo 7", modulo7);

        //LEDS
        Map<String, DirecaoCenario> leds = new HashMap<>();
        leds.put("Computador", new DirecaoCenario(325.0, 239.0,
                Arrays.asList("Estudar", "Assistir Aula")));

        leds.put("sair", new DirecaoCenario(625.0, 667.0,
                Arrays.asList("Módulo 3")));

        direcoes.put("LEDS", leds);

        //FEIRINHA
        Map<String, DirecaoCenario> feirinha = new HashMap<>();
        feirinha.put("Comprar", new DirecaoCenario(1012.0, 305.0,
                Arrays.asList("blushed", "flor", "folhas", "luva", "oculos", "camisaEcomp")));

        feirinha.put("sair", new DirecaoCenario(625.0, 667.0,
                Arrays.asList("Módulo 2", "Entrada do Bandejão", "Ponto de Ônibus")));

        direcoes.put("Feirinha", feirinha);

        //ENTRADA DO BANDEJAO
        Map<String, DirecaoCenario> entradaBandejao = new HashMap<>();
        entradaBandejao.put("entrar", new DirecaoCenario(1196.0, 556.0,
                Arrays.asList("Bandejão")));

        entradaBandejao.put("sair", new DirecaoCenario(36.0, 440.0,
                Arrays.asList("Feirinha", "Portão Lateral")));

        direcoes.put("Entrada do Bandejão", entradaBandejao);

        //BANDEJAO
        Map<String, DirecaoCenario> bandejao = new HashMap<>();
        bandejao.put("comer", new DirecaoCenario(1008.0, 441.0,
                Arrays.asList("Comer")));

        bandejao.put("sair", new DirecaoCenario(631.0, 673.0,
                Arrays.asList("Entrada do Bandejão")));

        direcoes.put("Bandejão", bandejao);

        //BOROGODÓ
        Map<String, DirecaoCenario> borogodo = new HashMap<>();
        borogodo.put("descansar", new DirecaoCenario(393.0, 504.0,
                Arrays.asList("Relaxar na Praça")));

        borogodo.put("sair", new DirecaoCenario(630.0, 671.0,
                Arrays.asList("Módulo 3", "Módulo 2")));

        direcoes.put("Praça do Borogodó", borogodo);

        //PÔR DO SOL
        Map<String, DirecaoCenario> pordosol = new HashMap<>();
        pordosol.put("descansar", new DirecaoCenario(558.0, 448.0,
                Arrays.asList("Relaxar na Praça")));

        pordosol.put("sair", new DirecaoCenario(452.0, 659.0,
                Arrays.asList("Cantina do M7")));

        direcoes.put("Praça do Pôr do Sol", pordosol);

        //QUADRA
        Map<String, DirecaoCenario> quadra = new HashMap<>();
        quadra.put("jogar", new DirecaoCenario(626.0, 417.0,
                Arrays.asList("Jogar")));

        quadra.put("sair", new DirecaoCenario(18.0, 449.0,
                Arrays.asList("PAT 2")));

        direcoes.put("Quadra", quadra);

        //COLEGIADO
        Map<String, DirecaoCenario> colegiado = new HashMap<>();
        colegiado.put("sair", new DirecaoCenario(627.0, 673.0,
                Arrays.asList("PAT 3")));

        direcoes.put("Colegiado", colegiado);

        //PAT 1
        Map<String, DirecaoCenario> pat1 = new HashMap<>();
        pat1.put("aulas", new DirecaoCenario(831.0, 399.0,
                Arrays.asList("Assistir Aula")));

        pat1.put("sair", new DirecaoCenario(673.0, 652.0,
                Arrays.asList("Módulo 1")));

        direcoes.put("PAT 1", pat1);

        //PAT 2
        Map<String, DirecaoCenario> pat2 = new HashMap<>();
        pat2.put("aulas", new DirecaoCenario(831.0, 399.0,
                Arrays.asList("Assistir Aula")));

        pat2.put("sair", new DirecaoCenario(673.0, 652.0,
                Arrays.asList("Módulo 2", "Quadra")));

        direcoes.put("PAT 2", pat2);

        //PAT 3
        Map<String, DirecaoCenario> pat3 = new HashMap<>();
        pat3.put("aulas", new DirecaoCenario(831.0, 399.0,
                Arrays.asList("Assistir Aula")));

        pat3.put("sair", new DirecaoCenario(673.0, 652.0,
                Arrays.asList("Módulo 3", "Colegiado")));

        direcoes.put("PAT 3", pat3);

        //PAT 4
        Map<String, DirecaoCenario> pat4 = new HashMap<>();
        pat4.put("aulas", new DirecaoCenario(831.0, 399.0,
                Arrays.asList("Assistir Aula")));

        pat4.put("sair", new DirecaoCenario(673.0, 652.0,
                Arrays.asList("Módulo 4")));

        direcoes.put("PAT 4", pat4);

        //PAT 5
        Map<String, DirecaoCenario> pat5 = new HashMap<>();
        pat5.put("aulas", new DirecaoCenario(831.0, 399.0,
                Arrays.asList("Assistir Aula")));

        pat5.put("sair", new DirecaoCenario(673.0, 652.0,
                Arrays.asList("Módulo 5")));

        direcoes.put("PAT 5", pat5);

        //PAT 7
        Map<String, DirecaoCenario> pat7 = new HashMap<>();
        pat7.put("aulas", new DirecaoCenario(831.0, 399.0,
                Arrays.asList("Assistir Aula")));

        pat7.put("sair", new DirecaoCenario(673.0, 652.0,
                Arrays.asList("Módulo 1")));

        direcoes.put("PAT 7", pat7);
    }

    public static Map<String, DirecaoCenario> getDirecoesLocal(String nomeLocal) {
        return direcoes.getOrDefault(nomeLocal, new HashMap<>());
    }
}