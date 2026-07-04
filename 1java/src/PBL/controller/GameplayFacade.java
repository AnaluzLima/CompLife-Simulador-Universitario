package PBL.controller;

import PBL.exception.JogoException;
import PBL.model.model.Disciplina;
import PBL.model.model.Jogo;
import PBL.model.service.*;

import java.util.*;

/** FACADE E SINGLETON
 * Uma das unicas classes do controller que se comunica diretamente com o model.
 * Responsavel por puxar ou passar as regras de negocio*/

public class GameplayFacade {
    private static GameplayFacade instance;

    private Jogo jogoAtual;
    private JogadorService jogadorService;
    private AtividadeService atividadeService;
    private InteracaoService interacaoService;
    private HistoricoService historicoService;

    private GameplayFacade() {
        this.jogoAtual = SaveFacade.getInstance().getJogoAtivo();
        this.jogadorService = new JogadorService(this.jogoAtual);
        this.atividadeService = new AtividadeService(this.jogoAtual);
        this.interacaoService = new InteracaoService(this.jogoAtual);
        this.historicoService = new HistoricoService(this.jogoAtual);
    }

    public static GameplayFacade getInstance() {
        if (instance == null) {
            instance = new GameplayFacade();
        }
        return instance;
    }

    public Jogo getJogoAtual() {
        return this.jogoAtual;
    }

    public static void limparSessao() {
        if (instance != null) {
            instance.jogoAtual = null;
            instance.jogadorService = null;
            instance.atividadeService = null;
            instance.interacaoService = null;
            instance.historicoService = null;
        }
        instance = null; //destrói a instância antiga para forçar o recalculo no próximo getInstance()
    }

    //JOGADOR: status, atributos e localização
    public boolean isJogadorSpawnF6() {
        return this.jogoAtual.getJogador().isSpawnF6();
    }
    public String getNomeLocalAtual() {
        return this.jogoAtual.getJogador().getLocalizacao().getNome();
    }
    public int getDinheiroAtual() {
        return this.jogoAtual.getJogador().getDinheiro();
    }
    public int getTempoAtual() {
        return this.jogoAtual.getJogador().getTempo();
    }

    public Map<String, Integer> getAtributosJogador() {
        return jogadorService.getAtributosJogador();
    }

    public int getSemestreAtualJogador() {
        return this.jogoAtual.getJogador().getSemestre();
    }

    //MAPA

    public List<String> getNomesConexoesLocalAtual() {
        return jogadorService.getNomesConexoesLocalAtual();
    }
    public void viajarPara(String nomeDestino) {
        jogadorService.viajarPara(nomeDestino);
    }
    public void forcarTeleporte(String nomeDestino) {
        jogadorService.forcarTeleporte(nomeDestino);
    }

    //SKIN

    public List<String> getAcessoriosDesbloqueados() {
        return this.jogoAtual.getJogador().getSkin().getAcessoriosDesbloqueados();
    }
    public List<String> getAcessoriosEquipados() {
        return this.jogoAtual.getJogador().getSkin().getAcessoriosEquipados();
    }
    public void alternarAcessorio(String acessorio) throws JogoException {
        this.jogoAtual.getJogador().getSkin().toggleAcessorio(acessorio);
    }

    //ATIVIDADES

    public List<String> getNomesAtividadesLocalAtual() {
        return atividadeService.getNomesAtividadesLocalAtual();
    }
    public String[] getDetalhesAtividade(String nomeAtividade, String nomeMateria) {
        return atividadeService.getDetalhesAtividade(nomeAtividade, nomeMateria);
    }
    public String[] getDetalhesAtividade(String nomeAtividade, String nomeMateria, String nomeAcompanhante) {
        return atividadeService.getDetalhesAtividade(nomeAtividade, nomeMateria, nomeAcompanhante);
    }
    public List<String[]> executarAtividadeFormatada(String nomeAtividade, String nomeMateria, String nomeAcompanhante) throws JogoException {
        return atividadeService.executarAtividadeFormatada(nomeAtividade, nomeMateria, nomeAcompanhante);
    }

    //HISTÓRICO

    public List<String> getNomesMateriasCursando() {
        return historicoService.getNomesMateriasCursando();
    }
    public List<String> getNomesAulasNesteLocal() {
        return historicoService.getNomesAulasNesteLocal();
    }
    public List<String[]> getDadosPortalDisciplinas() {
        return historicoService.getDadosDisciplinas();
    }
    public double getScoreGeralPortal() {
        return historicoService.getScoreGeralPortal();
    }
    public List<String> obterTodasDisciplinasGrade() {
        return historicoService.obterTodasDisciplinasGrade();
    }
    public boolean jogadorJaAprovouMateria(String nomeMateria) {
        return this.jogoAtual.getJogador().getHistorico().getAprovadas().stream()
                .anyMatch(d -> d.getNome().equalsIgnoreCase(nomeMateria));
    }
    public double andamentoCurso(){
        return historicoService.andamentoCurso();
    }

    //NCPs

    public int getNivelAmizadeNPC(String nomeNPC) {
        return interacaoService.getNivelAmizadeNPC(nomeNPC);
    }
    public List<String> getNomesContatos() {
        return interacaoService.getNomesContatosCelular();
    }

    public List<String> getHistoricoTarefasCelular() {
        return interacaoService.getHistoricoTarefasCelular();
    }
    public String getProfessorDaMateria(String nomeMateria) {
        return interacaoService.getProfessorDaMateria(nomeMateria);
    }
    public boolean isNPCAnimal(String nomeNPC) {
        return interacaoService.isNPCAnimal(nomeNPC);
    }
    public boolean isNPCProfessor(String nomeNPC) {
        return interacaoService.isNPCProfessor(nomeNPC);
    }
    public boolean isNPCFuncionario(String nomeNPC) {
        return interacaoService.isNPCFuncionario(nomeNPC);
    }

    public String conversarComNPC(String nomeNPC) throws JogoException {
        return interacaoService.conversarComNPCString(nomeNPC);
    }
    public String pedirContatoNPC(String nomeNPC) throws JogoException {
        return interacaoService.pedirContatoNPCString(nomeNPC);
    }
    public List<String> getNomesColegasNosContatos(){
        return interacaoService.getNomesColegasNosContatos();
    }
    public boolean interagirComPet(String nomeNPC)throws JogoException {
        return interacaoService.interagirComPet(nomeNPC);
    }

    //PROVAS

    public void prepararFilaDeProvas() throws JogoException {
        historicoService.prepararFilaDeProvasInterna();
    }
    public boolean temProvaPendente() {
        return historicoService.temProvaPendente();
    }
    public String[] obterDadosProvaAtual() {
        return historicoService.obterDadosProvaAtual();
    }

    public void avaliarProvaHardwareAtual(String origem, String destino) {
        historicoService.avaliarProvaHardwareAtual(origem, destino);
    }
    public void avaliarProvaTextoAtual(String textoDigitado) {
        historicoService.avaliarProvaTextoAtual(textoDigitado);
    }
    public void avaliarProvaMatematicaAtual(String respostaDigitada, double segundosGastos) {
        historicoService.avaliarProvaMatematicaAtual(respostaDigitada, segundosGastos);
    }
    public void avaliarProvaSoftwareAtual(int indiceSelecionado, double segundosGastos) {
        historicoService.avaliarProvaSoftwareAtual(indiceSelecionado, segundosGastos);
    }
    public void pularProvaNaoImplementada() {
        historicoService.pularProvaNaoImplementada();
    }

    public void prepararProvaSurpresa(String nomeMateria) {
        this.historicoService.prepararProvaSurpresa(nomeMateria);
    }

    public boolean isProvaConcluida(String nomeMateria) {
        return historicoService.isProvaConcluida(nomeMateria);
    }

    //FIM DE SEMETRE

    public List<String[]> boletim() {
        return this.historicoService.boletim(); // Ajuste o nome conforme chamar no service
    }

    public void encerrarSemestreLetivo() throws JogoException {
        // Remove o acoplamento de instanciar o HistoricoService fora da Fachada
        this.historicoService.encerrarSemestre(this.jogoAtual);
    }

    //MATRÍCULA

    public boolean jogadorPodeCursarMateria(String nomeMateria) {
        return this.jogoAtual.getJogador().getHistorico().getPendentes().stream()
                .filter(d -> d.getNome().equals(nomeMateria))
                .findFirst()
                .map(d -> this.jogoAtual.getJogador().getHistorico().podeCursar(d))
                .orElse(false);
    }

    public int obterCargaHorariaMateria(String nomeMateria) {
        if (nomeMateria == null) return 0;

        String nomeAlvo = nomeMateria.trim();

        Optional<Disciplina> encontrada = this.jogoAtual.getJogador().getHistorico().getPendentes().stream()
                .filter(d -> d.getNome().equalsIgnoreCase(nomeAlvo))
                .findFirst();

        if (encontrada.isEmpty()) {
            encontrada = this.jogoAtual.getJogador().getHistorico().getAprovadas().stream()
                    .filter(d -> d.getNome().equalsIgnoreCase(nomeAlvo))
                    .findFirst();
        }

        if (encontrada.isEmpty()) {
            encontrada = this.jogoAtual.getJogador().getHistorico().getCursando().stream()
                    .filter(d -> d.getNome().equalsIgnoreCase(nomeAlvo))
                    .findFirst();
        }
        return encontrada.map(Disciplina::getCargaHoraria)
                .orElseGet(() -> historicoService.obterCargaHorariaMateria(nomeAlvo));
    }

    public void efetivarMatriculaPorNomes(List<String> nomesSelecionados) throws PBL.exception.MatriculaException {
        List<Disciplina> listaReal = new ArrayList<>();
        for (String nome : nomesSelecionados) {
            this.jogoAtual.getJogador().getHistorico().getPendentes().stream()
                    .filter(d -> d.getNome().equalsIgnoreCase(nome))
                    .findFirst()
                    .ifPresent(listaReal::add);
        }
        this.jogoAtual.getJogador().getHistorico().matricular(listaReal);
    }

    //EVENTOS

    public boolean testarSurgimentoDeGreve() {
        return this.historicoService.testarSurgimentoDeGreve();
    }
    public boolean isUniversidadeEmGreve() {
        return this.historicoService.isUniversidadeEmGreve();
    }
}