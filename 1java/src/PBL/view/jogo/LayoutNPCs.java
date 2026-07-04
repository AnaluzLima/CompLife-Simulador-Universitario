package PBL.view.jogo;

import java.util.*;

/**Responsável pelo mapeamento e posicionamento dos NPCs e Pets no cenário.*/

public class LayoutNPCs {
    public static class DadosNPC {
        public final String nomeNPC;
        public final double x;
        public final double y;
        public final double tamanho;
        public final String caminhoSprite;

        public DadosNPC(String nome, double x, double y, double tamanho, String img) {
            this.nomeNPC = nome;
            this.x = x;
            this.y = y;
            this.tamanho = tamanho;
            this.caminhoSprite = img;
        }
    }

    private static final Map<String, List<LayoutNPCs.DadosNPC>> npcsNoCenario = new HashMap<>();

    static {
        npcsNoCenario.put("Entrada do Bandejão", Arrays.asList(
                new LayoutNPCs.DadosNPC("Nícolas Ca.", 567.0, 400.0, 269.0, "/resources/skins/Colegas/nicolasca0.png"),
                new LayoutNPCs.DadosNPC("Nícolas Ce.", 706.0, 393.0, 269.0, "/resources/skins/Colegas/nicolasce0.png"),
                new LayoutNPCs.DadosNPC("Vivian", 432.0, 413.0, 269.0, "/resources/skins/Colegas/vivian0.png"),
                new LayoutNPCs.DadosNPC("Walef", 832.0, 419.0, 269.0, "/resources/skins/Colegas/walef0.png")
        ));
        npcsNoCenario.put("Praça do Borogodó", Arrays.asList(
                new LayoutNPCs.DadosNPC("Ana Julia", 640.0, 395.0, 185.0, "/resources/skins/Colegas/anajulia0.png"),
                new LayoutNPCs.DadosNPC("Julia", 547.0, 387.0, 175.0, "/resources/skins/Colegas/julia0.png"),
                new LayoutNPCs.DadosNPC("Bruna", 455.0, 407.0, 193.0, "/resources/skins/Colegas/bruna0.png")
        ));
        npcsNoCenario.put("Portão Lateral", Arrays.asList(
                new LayoutNPCs.DadosNPC("Hellen", 830.0, 417.0, 175.0, "/resources/skins/Colegas/hellen0.png"),
                new LayoutNPCs.DadosNPC("Yarlley", 190.0, 421.0, 210.0, "/resources/skins/Colegas/yarlley0.png")
        ));
        npcsNoCenario.put("Quadra", Arrays.asList(
                new LayoutNPCs.DadosNPC("Daniel", 928.0, 372.0, 117.0, "/resources/skins/Colegas/daniel0.png"),
                new LayoutNPCs.DadosNPC("Gabriel", 996.0, 389.0, 127.0, "/resources/skins/Colegas/gabriel0.png")
        ));
        npcsNoCenario.put("Ponto de Ônibus", Arrays.asList(
                new LayoutNPCs.DadosNPC("Larissa", 524.0, 369.0, 166.0, "/resources/skins/Colegas/larissa0.png")
        ));
        npcsNoCenario.put("PAT 5", Arrays.asList(
                new LayoutNPCs.DadosNPC("Mazé", 675.0, 345.0, 138.0, "/resources/skins/Colegas/maze0.png"),
                new LayoutNPCs.DadosNPC("Golias", 95.0, 492.0, 280.0, "/resources/skins/Pets/golias0.png")
        ));
        npcsNoCenario.put("LEDS", Arrays.asList(
                new LayoutNPCs.DadosNPC("Maike", 742.0, 273.0, 235.0, "/resources/skins/Colegas/maike0.png"),
                new LayoutNPCs.DadosNPC("Wild", 909.0, 273.0, 235.0, "/resources/skins/Professores/wild0.png")
        ));
        npcsNoCenario.put("Módulo 3", Arrays.asList(
                new LayoutNPCs.DadosNPC("Rajadinho", 537.0, 323.0, 103.0, "/resources/skins/Pets/rajadinho0.png")
        ));
        npcsNoCenario.put("Cantina do M3", Arrays.asList(
                new LayoutNPCs.DadosNPC("Scooby", 14.0, 459.0, 202.0, "/resources/skins/Pets/scooby0.png")
        ));
        npcsNoCenario.put("Cantina do M7", Arrays.asList(
                new LayoutNPCs.DadosNPC("Naamã", 590.0, 444.0, 277.0, "/resources/skins/Colegas/naama0.png"),
                new LayoutNPCs.DadosNPC("Fábio Junior", 323.0, 350.0, 175.0, "/resources/skins/Pets/fabiojunio0.png")
        ));
        npcsNoCenario.put("Colegiado", Arrays.asList(
                new LayoutNPCs.DadosNPC("Mãeli", 989.0, 211.0, 199.0, "/resources/skins/Professores/maeli0.png"),
                new LayoutNPCs.DadosNPC("Ana Lúcia", 767.0, 114.0, 199.0, "/resources/skins/Professores/analucia0.png")
        ));
        npcsNoCenario.put("Módulo 5", Arrays.asList(
                new LayoutNPCs.DadosNPC("Bianca", 740, 355.0, 195.0, "/resources/skins/Professores/bianca0.png"),
                new LayoutNPCs.DadosNPC("João", 690, 570, 250.0, "/resources/skins/Professores/joao0.png")
        ));
    }

    public static List<LayoutNPCs.DadosNPC> getNPCsDoLocal(String nomeLocal) {
        return npcsNoCenario.getOrDefault(nomeLocal, new ArrayList<>());
    }

    //módulo de GPS para o Celular
    public static String getLocalizacaoNPC(String nomeNPC) {
        for (Map.Entry<String, List<LayoutNPCs.DadosNPC>> entry : npcsNoCenario.entrySet()) {
            for (LayoutNPCs.DadosNPC npc : entry.getValue()) {
                if (npc.nomeNPC.equals(nomeNPC)) {
                    return entry.getKey(); //retorna o nome da sala
                }
            }
        }
        return "Desconhecido";
    }
}
