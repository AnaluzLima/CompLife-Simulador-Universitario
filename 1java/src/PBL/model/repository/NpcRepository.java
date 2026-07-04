package PBL.model.repository;

import PBL.model.model.personagens.Animal;
import PBL.model.model.personagens.Colega;
import PBL.model.model.personagens.Funcionario;
import PBL.model.model.personagens.Professor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NpcRepository {
    private List<Animal> animais;
    private List<Professor> professores;
    private List<Colega> colegas;
    private List<Funcionario> funcionarios;

    public NpcRepository(){
        this.animais = new ArrayList<>();
        this.professores = new ArrayList<>();
        this.colegas = new ArrayList<>();
        this.funcionarios = new ArrayList<>();
    }


    public void carregarNPCs(){
        carregarAnimais();
        carregarProfessores();
        carregarColegas();
        carregarFuncionarios();
    }

    public List<Animal> carregarAnimais() {
        this.animais.add(new Animal("Scooby", 0.05));
        this.animais.add(new Animal("Golias", 0.80));
        this.animais.add(new Animal("Fábio Junior", 0.60));
        this.animais.add(new Animal("Rajadinho", 0.50));

        return this.animais;
    }
    public List<Professor> carregarProfessores() {
        this.professores.clear(); // Limpa para garantir que não duplique

        Professor gab = new Professor("Gab", 2);
        gab.addMateria("Tópicos de Formação Humanística");
        gab.addMateria("Ética em Computação");
        gab.addMateria("Análise e Projeto de Algoritmos");
        this.professores.add(gab);

        Professor michele = new Professor("Michele", 8);
        michele.addMateria("MI Algoritmos");
        michele.addMateria("Introdução à Engenharia de Computação");
        michele.addMateria("Algoritmos e Programação I");
        michele.addMateria("Banco de Dados");
        michele.addMateria("Estágio");
        this.professores.add(michele);

        Professor vector = new Professor("Vector", 2);
        vector.addMateria("Introdução ao Cálculo");
        vector.addMateria("Álgebra Vetorial e Geometria Analítica");
        vector.addMateria("Equações Diferenciais I E");
        vector.addMateria("Álgebra Linear I E");
        this.professores.add(vector);

        Professor delrio = new Professor("Delrio", 8);
        delrio.addMateria("Introdução à Eletrônica");
        delrio.addMateria("Circuitos Elétricos");
        delrio.addMateria("MI Projetos de Circuitos Eletrônicos");
        delrio.addMateria("Eletrônica Geral");
        delrio.addMateria("Eletrônica para Processamento Digital de Sinais");
        this.professores.add(delrio);

        Professor girassolaria = new Professor("Girassolaria", 10);
        girassolaria.addMateria("Produção de Textos Técnicos e Acadêmicos");
        girassolaria.addMateria("Tópicos de Formação Complementar");
        girassolaria.addMateria("Empreendedorismo I");
        girassolaria.addMateria("Metodologia da Pesquisa e Desenvolvimento em Engenharia de Computação");
        this.professores.add(girassolaria);

        Professor cristian = new Professor("Cristian", 7);
        cristian.addMateria("Cálculo Diferencial e Integral I E");
        cristian.addMateria("Cálculo Diferencial e Integral II E");
        cristian.addMateria("Física I");
        cristian.addMateria("Física III");
        this.professores.add(cristian);

        Professor anaLucia = new Professor("Ana Lúcia", 3);
        anaLucia.addMateria("Estrutura de Dados");
        anaLucia.addMateria("Métodos Computacionais");
        anaLucia.addMateria("Trabalho de Conclusão de Curso II");
        this.professores.add(anaLucia);

        Professor ainstein = new Professor("Ainstein", 10);
        ainstein.addMateria("Circuitos Digitais");
        ainstein.addMateria("Sistemas Operacionais");
        ainstein.addMateria("Processamento Digital de Sinais");
        ainstein.addMateria("Extensão em Computação II");
        this.professores.add(ainstein);

        Professor wild = new Professor("Wild", 6);
        wild.addMateria("MI Projeto de Circuitos Digitais");
        wild.addMateria("Arquitetura de Computadores");
        wild.addMateria("MI Sistemas Digitais");
        wild.addMateria("Sinais e Sistemas");
        wild.addMateria("MI Processamento Digital de Sinais");
        wild.addMateria("Trabalho de Conclusão de Curso I");
        this.professores.add(wild);

        Professor alberto = new Professor("Alberto", 3);
        alberto.addMateria("Química Geral e de Materiais");
        alberto.addMateria("Estruturas Discretas");
        alberto.addMateria("Probabilidade e Estatística I-E");
        this.professores.add(alberto);

        Professor bianca = new Professor("Bianca", 5);
        bianca.addMateria("MI Programação");
        bianca.addMateria("MI Engenharia de Software");
        bianca.addMateria("Engenharia de Software");
        this.professores.add(bianca);

        Professor joao = new Professor("João", 4);
        joao.addMateria("Algoritmos e Programação II");
        joao.addMateria("Redes de Computadores");
        joao.addMateria("MI Concorrência e Conectividade");
        joao.addMateria("Linguagens Formais e Compiladores");
        joao.addMateria("Extensão em Computação I");
        this.professores.add(joao);

        return this.professores;
    }

    public List<Funcionario> carregarFuncionarios(){
        this.funcionarios.add(new Funcionario("Mãeli"));

        return this.funcionarios;
    }

    public List<Colega> carregarColegas() {
        this.colegas.add(new Colega("Naamã"));

        this.colegas.add(new Colega("Daniel"));
        this.colegas.add(new Colega("Julia"));
        this.colegas.add(new Colega("Ana Julia"));
        this.colegas.add(new Colega("Bruna"));
        this.colegas.add(new Colega("Hellen"));
        this.colegas.add(new Colega("Mazé"));
        this.colegas.add(new Colega("Gabriel"));
        this.colegas.add(new Colega("Larissa"));
        this.colegas.add(new Colega("Yarlley"));

        this.colegas.add(new Colega("Vivian"));
        this.colegas.add(new Colega("Nícolas Ca."));
        this.colegas.add(new Colega("Nícolas Ce."));
        this.colegas.add(new Colega("Walef"));

        this.colegas.add(new Colega("Maike"));


        return this.colegas;
    }

    public List<String> carregarFalasColegas() { //lista de falas aleatórias dos colegas
        return Arrays.asList(
                "Você viu a fila do Bandejão hoje? Tava enorme",
                "Tô vivendo à base de café esses dias...",
                "Greve? Alguém falou em greve?",
                "Vou dormir na biblioteca hoje, certeza.",
                "É... tem que ver com os cara.",
                "Vamos no Módulo 8 hoje?",
                "O Sagres caiu... de novo.",
                "Se a gente sair agora, ainda da tempo de pega o ônibus...",
                "Será que dá tempo de mudar de curso ainda?",
                "Tô considerando seriamente abrir um quiosque na praia.",
                "A gente fazendo engenharia só para virar Uber no final... pelo menos o diploma vai ficar bonito na parede.",
                "Alguém tem o link do Drive com as provas dos semestres passados?",
                "Tô com três trabalhos atrasados e um sonho.",
                "Você sabe onde fica o colegiado? Vou lá trancar o curso.",
                "Se eu dormir 4 horas hoje, já é lucro.",
                "Acho que vou virar artista de rua, tá mais fácil que Cálculo 2.",
                "O ar-condicionado do LEDS tá no modo congelar.",
                "O Wi-Fi da faculdade é movido a manivela, não é possível.",
                "O café do Módulo 5 hoje tá parecendo chá de tão fraco...",
                "Alguém tem o PDF do Guidorizzi pra me passar?",
                "A fila do RU tá dando a volta já, desisto.",
                "O semestre mal começou e eu já tô pedindo férias.",
                "A aula de hoje é teórica ou a gente vai pro laboratório?",
                "A gente finge que entende a aula e o professor finge que explica...",
                "Vou ter que varar a noite pra terminar esse relatório.",
                "Se eu formar em 7 anos, ainda assim é milagre.",
                "Se meu código não rodar agora, eu vou pro bar.",
                "Vou trancar o curso, não tem jeito",
                "Tchê tchê",
                "Alguém tem um cabo HDMI ou adaptador pra emprestar?",
                "Sou trouxa por estar fazendo o trabalho em grupo sozinho de novo?",
                "Se eu tirar 5 nessa prova, eu saio daqui comemorando.",
                "Tô quase trancando pra não perder o réu primário.",
                "Cê viu Scooby?",
                "O edital da monitoria saiu.",
                "A aula de hoje é do 'aqui é tchai aqui ó tomi'.",
                "E ele ainda teve a audâcia de dizer que se ele consegue em uma semana, nós conseguimos em um mês... O CARA TEM DOUTORADO!",
                "Vou ter que pedir revisão de prova, esse 1,9 foi maldade pura.",
                "Será que tem sala vazia?",
                "Da tempo de cochilar antes da aula hein.",
                "Preciso de uma tomada.",
                "COMO ASSIM EU NÃO VOU ENTENDER? SE O CARA ESCREVEU VELHO, EU SÓ VOU ENTENDER O QUE ELE ESCREVEU, IMAGINA QUE ELE TEVE QUE TIRAR DO ZERO AQUILO TUDO, EU SÓ TENHO QUE APLICAAAAAR",
                "O cara me dá 10 listas de 50 exercícios e diz: 'É pra fixar o conteúdo'. Fixar o que? Minha depressão?",
                "Não, porque o não eu já tenho, eu tô aqui buscando é a humilhação!",
                "Eu sou o mestre do 'vai dar tudo certo' enquanto tudo ao meu redor tá pegando fogo.",
                "O professor: 'A prova tá fácil'. A prova: Calcule a massa do sol usando uma régua e um clipe de papel.",
                "Tô aqui só pelo diploma, porque a sanidade mental eu deixei na matrícula.",
                "Eu não estudo mais, eu só abro o livro e fico esperando o conhecimento entrar por osmose.",
                "Se Deus quiser... porque Ele sabe o que eu tô passando nessa faculdade!",
                "Olha pra minha cara, você acha que eu dormi? Eu não durmo desde o primeiro semestre!",
                "É sobre isso e tá tudo mal, mas a gente continua porque o café ainda tá fazendo efeito.",
                "Eu só queria um 5, senhor, um 5 e eu nunca mais reclamo de nada nessa vida!",
                "A minha vida acadêmica se resume a: 'Entendi, mas não compreendi'.",
                "Eu só queria que o Wi-Fi da faculdade fosse tão rápido quanto a minha vontade de ir embora.",
                "A regra é clara: se o professor não chegar em 15 minutos, a gente tá legalmente liberado.",
                "Minha vida se resume a: olhar pro quadro, olhar pro caderno e aceitar que eu não sei o que tá acontecendo.",
                "Gente, eu não sou estudante, eu sou um sobrevivente do sistema educacional brasileiro!!!!",
                "É sobre isso e não ta nada bem."
        );
    }

    public List<String> carregarFalasProfessores() { //lista de falas aleatórias dos professores
        return Arrays.asList(
                "Aqui como eu to ó... de braços atados",
                "Você tem alguma dúvida?",
                "Rapaz, a esse ponto eu estou trabalhando de graça já",
                "Não entendeu? HAHAHAHAHAHA",
                "Tirou um 7? Você é medíocre. Não deveria se contentar com a média.",
                "Você leu o material?",
                "Como posso te ajudar?",
                "Isso é trivial. A demonstração fica como exercício para casa.",
                "Vocês já deveriam ter visto isso em Cálculo 1.",
                "Na minha época a gente não tinha ChatGPT, a gente lia a documentação inteira.",
                "Não existe pergunta boba, bobo é não perguntar e zerar a prova.",
                "Eu não dou nota, vocês que conquistam.",
                "Se o código não compilar, eu nem olho o resto da prova.",
                "O slide é só um resumo. A matéria de verdade tá no livro.",
                "O prazo no sistema encerra às 23:59. Em ponto. Não aceito por e-mail.",
                "Gente, a aula ainda não acabou, não comecem a guardar o material.",
                "Isso aqui vai cair na prova, anotem.",
                "A chamada é no final da aula. Quem responder e sair leva falta.",
                "A prova vai ser exatamente no mesmo nível da lista de exercícios.",
                "Não arredondo nota. 6,9 não é 7,0.",
                "Vocês estão no ensino superior agora, não no ensino médio.",
                "Dúvidas? Nenhuma? Então posso cobrar o projeto amanhã, né?",
                "O compilador não tem culpa se a sua lógica está errada.",
                "Se vocês não sabem fazer um divisor de frequência, como vão passar na disciplina?",
                "Não deixem o relatório para a última hora.",
                "Pessoal do fundão, tão conseguindo enxergar a letra no quadro?",
                "O semestre é curto e a ementa é grande, vamos acelerar.",
                "Quem faltou na aula passada perdeu a base de tudo isso aqui.",
                "Usem a monitoria, o monitor tá lá sendo pago para ajudar vocês.",
                "Como eu expliquei no início da aula...",
                "Não existe 'meio certo'. Ou o sistema funciona, ou ele não funciona.",
                "Quem não entregou o primeiro trabalho já pode ir pensando em trancar a matéria.",
                "Bom dia, pessoal. Vamos começar?",
                "Se eu pedir isso na prova, metade da sala vai errar.",
                "Vocês têm que aprender a debugar antes de vir me pedir ajuda.",
                "Não fiquem desesperados, é só o primeiro trabalho do semestre."
        );
    }
}
