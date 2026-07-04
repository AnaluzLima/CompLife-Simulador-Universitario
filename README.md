# CompLife - Simulador Universitário

Este é um projeto acadêmico de simulação desenvolvido como produto final da disciplina **EXA863 - MI - Programação** na Universidade Estadual de Feira de Santana (UEFS).

O objetivo do jogo é simular a jornada de um estudante de Engenharia de Computação, gerenciando recursos vitais, interações sociais e o progresso acadêmico desde a matrícula inicial até a formatura.

---

## 📋 Requisitos

O escopo do projeto foi modelado sob os princípios da Programação Orientada a Objetos (POO), sem a utilização de engines de jogos, contemplando os seguintes pontos sintetizados:

* **Gerenciamento de Partidas:** Suporte a múltiplos slots de salvamento simultâneos e independentes via persistência de dados.
* **Mecânica de Turnos:** Ações estruturadas e executadas através do avanço de sub-turnos (semanas ou semestres).
* **Atributos do Jogador:** Controle de indicadores de Energia, Conhecimento, Motivação, Saúde, Dinheiro e Desempenho Acadêmico.
* **Ações e Exploração:** Cursar disciplinas, explorar o campus, comprar lanches, pegar ônibus, pedir ajuda no colegiado e interagir com animais.
* **Eventos Dinâmicos:** Sorteio de eventos aleatórios (greves, filas gigantes, milagres acadêmicos) e processamento de eventos obrigatórios (semana de provas e formatura).
* **Provas:** Avaliações práticas de hardware e Software.

---

## 🏗️ Padrões de Projeto

Para garantir o desacoplamento de código exigido pela arquitetura **MVC (Model-View-Controller)** e a estabilidade do motor do jogo, foram aplicados os seguintes padrões:

1.  **Model-View-Controller (MVC)**
2.  **Singleton**
3.  **Facade**
4.  **Strategy**

---

## 🛠️ Ferramentas Utilizadas

* **IDE:** IntelliJ IDEA
* **Interface Gráfica (UI):** OpenJFX (JavaFX) & Scene Builder
* **Persistência de Dados:** Biblioteca Gson
* **Arte e Design:** Piskel e Canva

---

## 🚀 Como Clonar e Executar o Jogo

### Pré-requisitos
* **Java Development Kit (JDK) na versão 21** (`javac 21.0.11`).
* Bibliotecas externas **JavaFX SDK** e **Gson** baixadas em sua máquina local.

### Clonando o Repositório
Abra o seu terminal e execute os comandos abaixo:
```
git clone [https://github.com/AnaluzLima/CompLife-Simulador-Universitario.git](https://github.com/AnaluzLima/CompLife-Simulador-Universitario.git)
cd CompLife-Simulador-Universitario
```

### Configurando as Dependências no IntelliJ IDEA

1. Abra o projeto no IntelliJ IDEA.
2. Vá no menu superior e acesse `File` -> `Project Structure` -> `Libraries`.
3. Clique no botão de adição `+`, selecione o arquivo `.jar` da biblioteca Gson e a pasta lib do seu SDK do JavaFX para adicioná-los como dependências do projeto.


### Configurando os Argumentos da VM (VM Options)
Como o projeto utiliza o JavaFX de forma modular e independente de ferramentas de automação externas, pode ser necessárop passar os parâmetros de inicialização de módulos diretamente para a Máquina Virtual Java:

1. No menu superior do IntelliJ, clique em `Run` -> `Edit Configurations`
2. Selecione a configuração da classe `Main` do projeto.
3. Clique na opção `Modify options` (localizada no canto direito da janela) e selecione a opção `Add VM Options`.
4. No novo campo de texto que aparecer, cole exatamente a seguinte linha de comando (certifique-se de substituir o trecho indicado pelo endereço real e absoluto da pasta lib do JavaFX no seu computador):
```
--module-path "COLE_AQUI_O_ENDERECO_ABSOLUTO_DA_PASTA_LIB_DO_JAVAFX" --add-modules javafx.controls,javafx.fxml,javafx.media --add-opens javafx.base/com.sun.javafx=ALL-UNNAMED
```
5. Clique em `Apply` e depois em `OK`.

Agora, basta executar o projeto!








