package PBL.model.service;

import PBL.exception.JogoException;
import PBL.model.model.*;
import PBL.model.model.evento.Greve;
import PBL.model.model.minigames.*;

import java.util.*;

public class HistoricoService {
    private Jogo jogo;
    private MinigameService minigameService;
    private Queue<Disciplina> filaProvasInterna;

    public HistoricoService(Jogo jogo){
        this.jogo = jogo;
        this.minigameService = new MinigameService();
        this.filaProvasInterna = new LinkedList<>();
    }

    public List<Disciplina> prepararSemanaDeProvas(Jogador jogador) throws JogoException {
        List<Disciplina> provasDaSemana = new ArrayList<>();

        //verifica se o aluno tem matérias matriculadas
        if (jogador.getHistorico().getCursando().isEmpty()) {
            throw new JogoException("Você não está matriculado em nenhuma disciplina.");
        }

        jogador.setFazendoProva(true); //trava o personagem

        //olha as matérias que o jogador está cursando
        for (Disciplina materia : jogador.getHistorico().getCursando()) {
            if (!materia.isProvaFeita()) {
                prepararMinigameUnico(materia);
                provasDaSemana.add(materia);
            }
        }
        jogador.setFazendoProva(true);
        return provasDaSemana;
    }

    public void prepararFilaDeProvasInterna() throws JogoException {
        this.filaProvasInterna.clear();
        prepararSemanaDeProvas(this.jogo.getJogador());

        for (Disciplina d : this.jogo.getJogador().getHistorico().getCursando()) {
            if (!d.isProvaFeita()) {
                this.filaProvasInterna.add(d);
            }
        }
    }

    public void avaliarProvaHardwareAtual(String origem, String destino) {
        Disciplina d = this.filaProvasInterna.poll();
        if (d == null || !(d.getMinigame() instanceof MinigameHardware)) return;

        MinigameHardware hw = (MinigameHardware) d.getMinigame();
        hw.avaliarConexao(origem, destino, 0.0);

        int nota = hw.getPontuacao();
        d.registrarNota(nota);
    }

    public void avaliarProvaTextoAtual(String textoDigitado) {
        Disciplina d = this.filaProvasInterna.poll();
        if (d == null || !(d.getMinigame() instanceof MinigameTexto)) return;

        MinigameTexto txtGame = (MinigameTexto) d.getMinigame();
        txtGame.avaliarDigitacao(textoDigitado);

        int nota = txtGame.getPontuacao();
        d.registrarNota(nota);
    }

    public void avaliarProvaMatematicaAtual(String respostaDigitada, double segundosGastos) {
        Disciplina d = this.filaProvasInterna.poll();
        if (d == null || !(d.getMinigame() instanceof MinigameMatematica)) return;

        MinigameMatematica matGame = (MinigameMatematica) d.getMinigame();

        //repassa a resposta e os segundos gastos para o modelo
        matGame.avaliarResposta(respostaDigitada, segundosGastos);

        int nota = matGame.getPontuacao();
        d.registrarNota(nota);
    }

    public void avaliarProvaSoftwareAtual(int indiceSelecionado, double segundosGastos) {
        Disciplina d = this.filaProvasInterna.poll();
        if (d == null || !(d.getMinigame() instanceof MinigameSoftware)) return;

        MinigameSoftware softGame = (MinigameSoftware) d.getMinigame();

        //repassa o índice e os segundos gastos para o modelo
        softGame.avaliarResposta(indiceSelecionado, segundosGastos);

        int nota = softGame.getPontuacao();
        d.registrarNota(nota);
    }



    private void prepararMinigameUnico(Disciplina materia) {
        Minigame minigame = materia.getMinigame();
        int desempenho = materia.getDesempenho();

        if (minigame instanceof MinigameTexto) minigameService.prepararMinigameTexto((MinigameTexto) minigame, desempenho);
        else if (minigame instanceof MinigameMatematica) minigameService.prepararMinigameMatematica((MinigameMatematica) minigame, desempenho);
        else if (minigame instanceof MinigameSoftware) minigameService.prepararMinigameSoftware((MinigameSoftware) minigame, desempenho);
        else if (minigame instanceof MinigameHardware) minigameService.prepararMinigameHardware((MinigameHardware) minigame, desempenho);
    }

    public void encerrarSemestre(Jogo jogo) throws JogoException {
        Jogador jogador = jogo.getJogador();

        //processa as aprovações/reprovações e limpa a grade atual
        jogador.getHistorico().fimSemestre();
        jogador.setSemestre(jogador.getSemestre() + 1);

        jogador.setTempo(150);
        jogador.modificarDinheiro(50);
        jogador.getEnergia().setValor(100);
        jogador.getMotivacao().modificar(60);
        jogador.getSaude().setValor(100);
        jogador.setCansado(false);

        //se o aluno não tiver mais matérias pendentes, zerou o jogo
        if (jogador.getHistorico().isFormado()) {
            jogo.setFinalizado(true);
        }
    }

    public List<Disciplina> getAulasNesteLocal() {
        List<Disciplina> aulas = new ArrayList<>();
        Local localAtual = this.jogo.getJogador().getLocalizacao();
        for (Disciplina d : jogo.getJogador().getHistorico().getCursando()) {
            if (d.getSala() != null && d.getSala().getNome().equals(localAtual.getNome())) {
                aulas.add(d);
            }
        }
        return aulas;
    }

    public List<String> getNomesMateriasCursando() {
        List<String> nomes = new ArrayList<>();
        for(Disciplina d : this.jogo.getJogador().getHistorico().getCursando()){
            nomes.add(d.getNome());
        }
        return nomes;
    }

    public List<String> getNomesAulasNesteLocal() {
        List<String> nomes = new ArrayList<>();
        Local localAtual = this.jogo.getJogador().getLocalizacao();
        for (Disciplina d : this.jogo.getJogador().getHistorico().getCursando()) {
            if (d.getSala() != null && d.getSala().getNome().equals(localAtual.getNome())) {
                nomes.add(d.getNome());
            }
        }
        return nomes;
    }

    public Disciplina buscarDisciplinaPorNome(String nomeMateria) {
        if (nomeMateria == null) return null;
        for (Disciplina d : this.jogo.getJogador().getHistorico().getCursando()) {
            if (d.getNome().equals(nomeMateria)) {
                return d;
            }
        }
        return null;
    }

    public List<String[]> getDadosDisciplinas() {
        List<String[]> dados = new ArrayList<>();
        Historico hist = this.jogo.getJogador().getHistorico();

        //coleta as materias que o aluno está cursando atualmente
        for (Disciplina d : hist.getCursando()) {
            dados.add(new String[]{d.getNome(), d.getSala() != null ? d.getSala().getNome() : "Não Definido",
                    String.format(Locale.US, "%.1f", d.getNota()), d.getDesempenho() + "%", "Cursando"
            });
        }

        //coleta as materias em que o aluno já foi aprovado
        for (Disciplina d : hist.getAprovadas()) {
            dados.add(new String[]{d.getNome(), "Concluído", String.format(Locale.US, "%.1f", d.getNota()),
                    d.getDesempenho() + "%", "Aprovada"
            });
        }
        return dados;
    }

    public boolean temProvaPendente() {
        return !this.filaProvasInterna.isEmpty();
    }

    public String[] obterDadosProvaAtual() {
        if (this.filaProvasInterna == null || this.filaProvasInterna.isEmpty()) {
            return new String[]{"", "", "", ""};
        }

        //olha a disciplina do topo da fila
        Disciplina d = this.filaProvasInterna.peek();
        String materia = d.getNome();

        //pega o Minigame associado à disciplina
        Minigame minigame = d.getMinigame();
        String area = minigame.getArea();

        //calcula a dificuldade usando o desempenho da disciplina
        int desempenho = d.getDesempenho();
        String dificuldade = minigame.calcularDificuldade(desempenho);

        String instrucao = "";

        //montagem das instruções/enunciados com base no repository
        if (minigame instanceof MinigameMatematica) {
            MinigameMatematica m = (MinigameMatematica) minigame;
            //o enunciado da matemática é a equação gerada no repository
            instrucao = m.getEquacaoAtual();

        }
        else if (minigame instanceof MinigameSoftware) {
            MinigameSoftware s = (MinigameSoftware) minigame;
            //empacota a pergunta e as alternativas
            StringBuilder sb = new StringBuilder(s.getPerguntaCodigo());
            for (String alt : s.getAlternativas()) {
                sb.append("|").append(alt);
            }
            instrucao = sb.toString();

        }
        else if (minigame instanceof MinigameTexto) {
            instrucao = ((MinigameTexto) minigame).getTextoAtual();

        }
        else if (minigame instanceof MinigameHardware) {
            instrucao = ((MinigameHardware) minigame).getInstrucao();
        }

        return new String[]{materia, area, dificuldade, instrucao};
    }

    public void prepararProvaSurpresa(String nomeMateria) {
        //localiza a disciplina correspondente nas matérias cursando do jogador
        Disciplina disciplinaAlvo = this.jogo.getJogador().getHistorico().getCursando()
                .stream()
                .filter(d -> d.getNome().equalsIgnoreCase(nomeMateria))
                .findFirst()
                .orElse(null);

        if (disciplinaAlvo == null || disciplinaAlvo.isProvaFeita()) return;

        //limpa a fila interna antiga e injeta apenas esta disciplina para o ciclo rodar
        this.filaProvasInterna.clear();

        //usa o MinigameService existente para sortear e preencher os dados do minigame
        MinigameService minigameService = new MinigameService();
        int desempenho = disciplinaAlvo.getDesempenho();

        //mapeia qual minigame inicializar com base no tipo da disciplina
        if (disciplinaAlvo.getMinigame() instanceof MinigameMatematica) {
            minigameService.prepararMinigameMatematica((MinigameMatematica) disciplinaAlvo.getMinigame(), desempenho);
        }
        else if (disciplinaAlvo.getMinigame() instanceof MinigameSoftware) {
            minigameService.prepararMinigameSoftware((MinigameSoftware) disciplinaAlvo.getMinigame(), desempenho);
        }
        else if (disciplinaAlvo.getMinigame() instanceof MinigameTexto) {
            minigameService.prepararMinigameTexto((MinigameTexto) disciplinaAlvo.getMinigame(), desempenho);
        }
        else if (disciplinaAlvo.getMinigame() instanceof MinigameHardware) {
            minigameService.prepararMinigameHardware((MinigameHardware) disciplinaAlvo.getMinigame(), desempenho);
        }

        //ativa o sinalizador e insere na fila de exames
        disciplinaAlvo.setProvaSurpresaAtiva(true);
        this.filaProvasInterna.add(disciplinaAlvo);
    }

    public void pularProvaNaoImplementada() {
        Disciplina d = this.filaProvasInterna.poll();
        if (d != null) {
            d.registrarNota(7.0);
        }
    }

    public double getScoreGeralPortal() {
        double score = this.jogo.getJogador().getHistorico().getScore();
        return Math.round(score * 10.0) / 10.0;
    }

    public List<Disciplina> getMaterias(){
        List<Disciplina> todas = new ArrayList<>(this.jogo.getJogador().getHistorico().getPendentes());
        todas.addAll(this.jogo.getJogador().getHistorico().getAprovadas());
        todas.addAll(this.jogo.getJogador().getHistorico().getCursando());
        return todas;
    }

    public List<String[]> boletim() {
        List<String[]> notasBoletim = new ArrayList<>();
        //varre as disciplinas cursadas no semestre atual para renderizar no papel
        for (PBL.model.model.Disciplina d : this.jogo.getJogador().getHistorico().getCursando()) {
            notasBoletim.add(new String[]{
                    d.getNome(),
                    String.format(java.util.Locale.US, "%.1f", d.getNota())
            });
        }
        return notasBoletim;
    }

    public boolean testarSurgimentoDeGreve() {
        Greve eventoGreve = new Greve();
        try {
            //tenta ativar
            return eventoGreve.tentarAtivar(this.jogo.getJogador());

        } catch (PBL.exception.JogoException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    public List<String> obterTodasDisciplinasGrade(){
        List<String> nomes = new ArrayList<>();
        for (Disciplina d : jogo.getJogador().getHistorico().getPendentes()){
            nomes.add(d.getNome());
        }
        for (Disciplina d : jogo.getJogador().getHistorico().getCursando()){
            nomes.add(d.getNome());
        }
        for (Disciplina d : jogo.getJogador().getHistorico().getAprovadas()){
            nomes.add(d.getNome());
        }
        return nomes;
    }

    public int obterCargaHorariaMateria(String nomeMateria) {
        return buscarDisciplinaPorNome(nomeMateria).getCargaHoraria();
    }
    public boolean isProvaConcluida (String nomeMateria){
        return buscarDisciplinaPorNome(nomeMateria).isProvaFeita();
    }

    public boolean isUniversidadeEmGreve() {
        return this.jogo.getJogador().getHistorico().isSemestreGreve();
    }

    public double andamentoCurso(){
        int cumprida = jogo.getJogador().getHistorico().getCargaHorariaTotal();
        int total = jogo.getJogador().getHistorico().getCargaHorariaFinal();

        double porcentagem = (cumprida * 100)/total;
        if(porcentagem > 100){
            porcentagem = 100;
        }
        return Math.round(porcentagem * 10.0) / 10.0;
    }
}
