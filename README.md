# Projeto Jogo dos Robôs

Aplicação JavaFX para movimentar robôs em um tabuleiro, disputar o alimento e executar simulações com diferentes níveis de inteligência e obstáculos.

## Autores

- **Geraldo Duarte de Medeiros Neto** ([ogeraldinh](https://github.com/ogeraldinh))
- **João Batista Alves de Sousa Júnior** ([JB-2612](https://github.com/JB-2612))

## Tecnologias utilizadas

- Java 21
- JavaFX 21
- Maven
- Maven Wrapper
- JUnit 5
- Apache Batik
- SVG
## Funcionalidades

- modo interativo para um ou dois robôs;
- simulações automáticas de disputa, comparação de inteligência e obstáculos;
- tabuleiro configurável de 4 a 10 casas por lado;
- histórico de movimentos, contadores e tratamento de movimentos inválidos;
- robô inteligente capaz de reagir a movimentos inválidos;
- obstáculos do tipo bomba e rocha;
- interface gráfica desenvolvida com JavaFX;
- representação dos robôs utilizando imagens SVG;
- testes automatizados com JUnit.

## Pré-requisitos

- JDK 21 ou superior. O projeto gera código compatível com Java 21.
- Maven 3.9+.
- Acesso à internet na primeira compilação para baixar JavaFX e as dependências do projeto.

O projeto possui Maven Wrapper, portanto também é possível executar os comandos utilizando `./mvnw` no Linux/macOS ou `mvnw.cmd` no Windows, sem depender de uma instalação global do Maven.

## Maven

### Compilar e empacotar

```bash
./mvnw clean package
```

Também é possível utilizar o Maven instalado no sistema:

```bash
mvn clean package
```

### Executar os testes

```bash
./mvnw test
```

Ou:

```bash
mvn test
```

### Iniciar a aplicação JavaFX

```bash
./mvnw javafx:run
```

Ou:

```bash
mvn javafx:run
```

## Maven Wrapper

O projeto inclui o Maven Wrapper para facilitar a execução em diferentes computadores.

No Linux/macOS:

```bash
./mvnw javafx:run
```

No Windows:

```cmd
mvnw.cmd javafx:run
```

## Estrutura do projeto

```text
ProjetoJogoDosRobos/
├── .mvn/
│   └── wrapper/
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── robotgame/
    │   │       ├── Main.java
    │   │       ├── RoboApplication.java
    │   │       ├── controller/
    │   │       │   ├── JogoController.java
    │   │       │   ├── SimulacaoController.java
    │   │       │   └── SimulacaoAutomatica.java
    │   │       ├── model/
    │   │       │   ├── Robo.java
    │   │       │   ├── RoboInteligente.java
    │   │       │   ├── MovimentoInvalidoException.java
    │   │       │   ├── Obstaculo.java
    │   │       │   ├── Bomba.java
    │   │       │   └── Rocha.java
    │   │       └── view/
    │   │           └── TabuleiroView.java
    │   │
    │   └── resources/
    │       └── robot-assets/
    │
    └── test/
        └── java/
            └── robotgame/
```

`Main` inicia a aplicação JavaFX. As regras e entidades do jogo ficam em `model`, o fluxo do jogo e das simulações fica em `controller`, enquanto os componentes visuais ficam em `view`.

## Tratamento de exceções

O tratamento de exceções é uma das partes principais do projeto.

Foi criada a exceção personalizada:

```java
MovimentoInvalidoException
```

Ela é utilizada quando um movimento não pode ser realizado, como quando o robô tenta ultrapassar os limites do tabuleiro.

Exemplo:

```java
try {
    robo.mover("left");
} catch (MovimentoInvalidoException e) {
    System.out.println(e.getMessage());
}
```

A utilização de uma exceção específica permite representar de forma clara os erros relacionados às regras de movimentação do jogo.

## Sobrecarga do método `mover`

A classe `Robo` possui duas versões do método `mover`:

```java
public void mover(String movimento)
```

e:

```java
public void mover(int movimento)
```

A versão que recebe um inteiro utiliza o seguinte mapeamento:

| Número | Movimento |
|---:|---|
| `1` | `up` |
| `2` | `down` |
| `3` | `right` |
| `4` | `left` |

Dessa forma:

```java
robo.mover(1);
```

corresponde a:

```java
robo.mover("up");
```

A versão numérica apenas converte o movimento para o comando correspondente e utiliza a versão que recebe `String`, mantendo a lógica principal de movimentação em um único método.

## Robô inteligente

`RoboInteligente` é uma especialização da classe `Robo`.

Quando recebe um movimento inválido, ele procura outra direção válida para continuar a movimentação, evitando repetir imediatamente o movimento que causou o erro.

A estrutura utiliza herança:

```text
Robo
└── RoboInteligente
```

## Obstáculos

Os obstáculos são representados pela classe abstrata `Obstaculo`.

Existem dois tipos de obstáculos:

```text
Obstaculo
├── Bomba
└── Rocha
```

- `Bomba`: faz com que o robô fique inativo.
- `Rocha`: faz com que o robô retorne à sua posição anterior.

Essa estrutura utiliza herança e polimorfismo.

## Simulações automáticas

O projeto possui três tipos de simulação:

- **Disputa:** dois robôs competem para encontrar o alimento;
- **Comparação:** permite comparar o comportamento de robôs com diferentes níveis de inteligência;
- **Obstáculos:** adiciona obstáculos ao percurso dos robôs.

Durante as simulações são contabilizados os movimentos válidos e inválidos de cada robô.

Ao final da simulação, é apresentado um resumo contendo o resultado e os dados dos robôs.

## Tabuleiro

O tamanho do tabuleiro pode ser configurado entre `4 × 4` e `10 × 10`.

## Interface gráfica

A aplicação possui uma interface gráfica desenvolvida com JavaFX.

Entre os elementos disponíveis estão:

- tabuleiro visual;
- representação dos robôs;
- alimento;
- obstáculos;
- histórico de movimentos;
- contadores de movimentos válidos e inválidos;
- controle da velocidade das simulações;
- telas de resultado.

Os robôs são representados utilizando imagens em formato SVG.

## Testes

O projeto utiliza JUnit 5 para os testes automatizados.

Para executar os testes:

```bash
./mvnw test
```

Os testes verificam comportamentos relacionados às principais regras do sistema, incluindo:

- posição inicial dos robôs;
- movimentações válidas;
- movimentos inválidos;
- limites do tabuleiro;
- comportamento do robô inteligente;
- verificação do alimento;
- comportamento dos obstáculos.
