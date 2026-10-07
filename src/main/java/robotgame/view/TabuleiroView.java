package robotgame.view;

import robotgame.controller.JogoController;
import robotgame.model.Bomba;
import robotgame.model.Obstaculo;
import robotgame.model.Robo;
import robotgame.model.Rocha;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import java.util.List;
import java.util.Map;
import org.apache.batik.transcoder.TranscoderException;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;

public class TabuleiroView {
    private static final double LARGURA_MAXIMA_TABULEIRO = 520;
    private static final double ALTURA_MAXIMA_TABULEIRO = 400;
    private final BorderPane root = new BorderPane();
    private final GridPane tabuleiro = new GridPane();
    private final GridPane areaJogo = new GridPane();
    private final Label posicaoLabel = new Label();
    private final Label turnoLabel = new Label();
    private final Label mensagemLabel = new Label();
    private final VBox historicoLista = new VBox(2);
    private final Label contadoresLabel = new Label();
    private BorderPane painelHistorico;
    private final PauseTransition temporizadorMensagem = new PauseTransition(Duration.seconds(2));
    private HBox controles;
    private Button encerrarSimulacao;
    private final ScrollPane historicoScroll = new ScrollPane();
    private final Map<String, Image> imagensRobos = new HashMap<>();
    private int movimentosValidos = 0;
    private int movimentosInvalidos = 0;
    private int jogadasRegistradas = 0;

    public TabuleiroView(JogoController controller) {
        temporizadorMensagem.setOnFinished(event -> mensagemLabel.setText(""));
        montarInterface(controller);
    }

    private void montarInterface(JogoController controller) {
        Label titulo = new Label("Jogo dos Robôs");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        tabuleiro.setAlignment(Pos.CENTER);
        tabuleiro.setHgap(2);
        tabuleiro.setVgap(2);

        Button up = new Button("↑ Cima");
        Button down = new Button("↓ Baixo");
        Button left = new Button("← Esquerda");
        Button right = new Button("→ Direita");
        String botaoPadrao = "-fx-background-color: #f1f5f9; -fx-text-fill: #0f172a; -fx-font-weight: bold; -fx-padding: 8 14 8 14; -fx-background-radius: 12; -fx-border-color: #cbd5e1; -fx-border-radius: 12; -fx-cursor: hand;";
        up.setStyle(botaoPadrao);
        down.setStyle(botaoPadrao);
        left.setStyle(botaoPadrao);
        right.setStyle(botaoPadrao);

        up.setOnAction(event -> controller.mover("up"));
        down.setOnAction(event -> controller.mover("down"));
        left.setOnAction(event -> controller.mover("left"));
        right.setOnAction(event -> controller.mover("right"));

        controles = new HBox(8, left, up, down, right);
        controles.setAlignment(Pos.CENTER);
        desabilitarControles(controles, false);

        encerrarSimulacao = new Button("Parar simulação");
        encerrarSimulacao.setStyle(
                "-fx-background-color: #ffffff; -fx-text-fill: #334155; -fx-font-weight: bold; -fx-padding: 8 14 8 14; -fx-background-radius: 12; -fx-border-color: #cbd5e1; -fx-border-radius: 12; -fx-cursor: hand;");
        encerrarSimulacao.setVisible(false);
        encerrarSimulacao.setManaged(false);

        posicaoLabel.setStyle("-fx-font-size: 16px;");
        turnoLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        mensagemLabel.setStyle("-fx-font-size: 14px;");
        historicoLista.setPadding(new Insets(8));
        historicoLista.setStyle("-fx-background-color: #ffffff;");
        Label historicoVazio = new Label("Nenhuma jogada registrada");
        historicoVazio.setStyle("-fx-text-fill: #64748b; -fx-padding: 8px 4px;");
        historicoLista.getChildren().add(historicoVazio);

        historicoScroll.setContent(historicoLista);
        historicoScroll.setFitToWidth(true);
        historicoScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        historicoScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        historicoScroll.setPrefViewportHeight(0);
        historicoScroll.setMinViewportHeight(0);
        historicoScroll.setMinHeight(0);
        historicoScroll.setMaxHeight(Double.MAX_VALUE);
        historicoScroll.setStyle(
                "-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");

        contadoresLabel.setStyle(
                "-fx-font-size: 12px; -fx-padding: 8px; -fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 10px;");
        contadoresLabel.setMaxWidth(Double.MAX_VALUE);
        contadoresLabel.setMinWidth(0);
        contadoresLabel.setWrapText(true);
        contadoresLabel.setText("Posição inicial: (0, 0)\nMovimentos válidos: 0\nMovimentos inválidos: 0");

        turnoLabel.setText("Vez do robô: " + controller.getNomeRoboAtual());

        VBox topo = new VBox(8, titulo, turnoLabel, posicaoLabel);
        topo.setAlignment(Pos.CENTER);
        topo.setStyle("-fx-padding: 15px;");

        Label tituloHistorico = new Label("Histórico de movimentos");
        tituloHistorico.setMaxWidth(Double.MAX_VALUE);
        tituloHistorico.setAlignment(Pos.CENTER);
        painelHistorico = new BorderPane();
        painelHistorico.setPadding(new Insets(12));
        painelHistorico.setTop(tituloHistorico);
        painelHistorico.setCenter(historicoScroll);
        painelHistorico.setBottom(contadoresLabel);
        BorderPane.setMargin(tituloHistorico, new Insets(0, 0, 8, 0));
        BorderPane.setMargin(contadoresLabel, new Insets(8, 0, 0, 0));
        painelHistorico.setStyle(
                "-fx-pref-width: 290px; -fx-min-width: 290px; -fx-max-width: 290px; -fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 12px;");

        areaJogo.setAlignment(Pos.CENTER);
        areaJogo.setHgap(24);
        areaJogo.add(tabuleiro, 0, 0);
        areaJogo.add(painelHistorico, 1, 0);

        VBox baixo = new VBox(10, controles, encerrarSimulacao, mensagemLabel);
        baixo.setAlignment(Pos.CENTER);
        baixo.setStyle("-fx-padding: 15px;");

        root.setTop(topo);
        root.setCenter(areaJogo);
        root.setBottom(baixo);
        root.setStyle("-fx-background-color: #f8fafc;");
    }

    public void atualizarTabuleiro(Robo robo, int alimentoX, int alimentoY, boolean alimentoDisponivel) {
        tabuleiro.getChildren().clear();
        int tamanhoTabuleiro = robo.getTamanhoTabuleiro();
        double larguraCelula = Math.min(90, LARGURA_MAXIMA_TABULEIRO / tamanhoTabuleiro);
        double alturaCelula = Math.min(70, ALTURA_MAXIMA_TABULEIRO / tamanhoTabuleiro);
        definirDimensoesTabuleiro(tamanhoTabuleiro, larguraCelula, alturaCelula);

        for (int y = tamanhoTabuleiro - 1; y >= 0; y--) {
            for (int x = 0; x < tamanhoTabuleiro; x++) {
                StackPane celula = criarCelula(larguraCelula, alturaCelula);
                double dimensaoReferencia = Math.min(larguraCelula, alturaCelula);

                if (alimentoDisponivel && x == alimentoX && y == alimentoY) {
                    adicionarAlimento(celula, dimensaoReferencia);
                }

                if (x == robo.getX() && y == robo.getY()) {
                    celula.getChildren().add(criarVisualRobo(robo, dimensaoReferencia, 0.60));
                }

                tabuleiro.add(celula, x, tamanhoTabuleiro - 1 - y);
            }
        }
    }

    private Color obterCorPorNome(String nome) {
        String cor = nome == null ? "" : nome.trim().toLowerCase();
        return switch (cor) {
            case "vermelho" -> Color.CRIMSON;
            case "verde" -> Color.FORESTGREEN;
            case "amarelo" -> Color.GOLD;
            case "roxo" -> Color.PURPLE;
            case "laranja" -> Color.ORANGE;
            case "preto" -> Color.BLACK;
            default -> Color.DODGERBLUE;
        };
    }

    private StackPane criarCelula(double largura, double altura) {
        StackPane celula = new StackPane();
        celula.setMinSize(largura, altura);
        celula.setPrefSize(largura, altura);
        celula.setMaxSize(largura, altura);
        celula.setAlignment(Pos.CENTER);
        celula.setStyle(
                "-fx-border-color: #dbe3ee; -fx-border-width: 1px; -fx-background-color: #ffffff; -fx-border-radius: 8px;");
        return celula;
    }

    private ImageView criarVisualRobo(Robo robo, double dimensaoReferencia, double proporcao) {
        double tamanho = dimensaoReferencia * proporcao;
        ImageView visual = new ImageView(obterImagemRobo(robo.getCor()));
        visual.setFitWidth(tamanho);
        visual.setFitHeight(tamanho);
        visual.setPreserveRatio(true);
        visual.setSmooth(true);
        return visual;
    }

    private Image obterImagemRobo(String nomeCor) {
        String cor = nomeCor == null ? "" : nomeCor.trim().toLowerCase();
        return imagensRobos.computeIfAbsent(cor, this::carregarImagemRobo);
    }

    private Image carregarImagemRobo(String cor) {
        String arquivo = switch (cor) {
            case "vermelho" -> "/robotgame-assets/robot-red.svg";
            case "verde" -> "/robotgame-assets/robot-green.svg";
            case "amarelo" -> "/robotgame-assets/robot-yellow.svg";
            case "roxo" -> "/robotgame-assets/robot-purple.svg";
            case "laranja" -> "/robotgame-assets/robot-orange.svg";
            case "preto" -> "/robotgame-assets/robot-black.svg";
            default -> "/robotgame-assets/blue-robot.svg";
        };

        try (InputStream svg = getClass().getResourceAsStream(arquivo);
                ByteArrayOutputStream png = new ByteArrayOutputStream()) {
            if (svg == null) {
                throw new IllegalStateException("Asset de robô não encontrado: " + arquivo);
            }

            PNGTranscoder transcoder = new PNGTranscoder();
            transcoder.addTranscodingHint(PNGTranscoder.KEY_WIDTH, 256f);
            transcoder.addTranscodingHint(PNGTranscoder.KEY_HEIGHT, 256f);
            transcoder.transcode(new TranscoderInput(svg), new TranscoderOutput(png));
            return new Image(new ByteArrayInputStream(png.toByteArray()));
        } catch (IOException | TranscoderException exception) {
            throw new IllegalStateException("Não foi possível carregar o asset do robô: " + arquivo, exception);
        }
    }

    private void adicionarAlimento(StackPane celula, double dimensaoReferencia) {
        StackPane alimento = criarAlimento(dimensaoReferencia);
        StackPane.setAlignment(alimento, Pos.CENTER);
        celula.getChildren().add(alimento);
    }

    private void definirDimensoesTabuleiro(int tamanho, double larguraCelula, double alturaCelula) {
        double largura = tamanho * larguraCelula + (tamanho - 1) * tabuleiro.getHgap();
        double altura = tamanho * alturaCelula + (tamanho - 1) * tabuleiro.getVgap();
        tabuleiro.setMinSize(largura, altura);
        tabuleiro.setPrefSize(largura, altura);
        tabuleiro.setMaxSize(largura, altura);
        painelHistorico.setMinHeight(altura);
        painelHistorico.setPrefHeight(altura);
        painelHistorico.setMaxHeight(altura);
    }

    private StackPane criarAlimento(double dimensaoReferencia) {
        Circle corpo = new Circle(dimensaoReferencia * 0.16, Color.CRIMSON);
        Rectangle cabinho = new Rectangle(dimensaoReferencia * 0.035, dimensaoReferencia * 0.12,
                Color.SADDLEBROWN);
        cabinho.setTranslateY(-dimensaoReferencia * 0.23);
        Ellipse folha = new Ellipse(dimensaoReferencia * 0.08, dimensaoReferencia * 0.04);
        folha.setFill(Color.FORESTGREEN);
        folha.setTranslateX(dimensaoReferencia * 0.13);
        folha.setTranslateY(-dimensaoReferencia * 0.18);

        return new StackPane(corpo, cabinho, folha);
    }

    public void atualizarPosicao(int x, int y) {
        posicaoLabel.setText("Posição: (" + x + ", " + y + ")");
        contadoresLabel.setText("Posição inicial: (0, 0)\nMovimentos válidos: " + movimentosValidos
                + "\nMovimentos inválidos: " + movimentosInvalidos);
    }

    public void atualizarPosicao(int x1, int y1, int x2, int y2) {
        posicaoLabel.setText("Robô 1: (" + x1 + ", " + y1 + ")   |   Robô 2: (" + x2 + ", " + y2 + ")");
        contadoresLabel.setText("Posição inicial: (0, 0)\nMovimentos válidos: " + movimentosValidos
                + "\nMovimentos inválidos: " + movimentosInvalidos);
    }

    public void setTurnoAtual(String texto) {
        turnoLabel.setText(texto);
    }

    public void atualizarTabuleiro(Robo robo1, Robo robo2, int alimentoX, int alimentoY, boolean alimentoDisponivel,
            String turnoAtual) {
        atualizarTabuleiro(robo1, robo2, alimentoX, alimentoY, alimentoDisponivel, turnoAtual, List.of());
    }

    public void atualizarTabuleiro(Robo robo1, Robo robo2, int alimentoX, int alimentoY, boolean alimentoDisponivel,
            String turnoAtual, List<Obstaculo> obstaculos) {
        tabuleiro.getChildren().clear();
        int tamanhoTabuleiro = robo1.getTamanhoTabuleiro();
        double larguraCelula = Math.min(90, LARGURA_MAXIMA_TABULEIRO / tamanhoTabuleiro);
        double alturaCelula = Math.min(70, ALTURA_MAXIMA_TABULEIRO / tamanhoTabuleiro);
        definirDimensoesTabuleiro(tamanhoTabuleiro, larguraCelula, alturaCelula);

        for (int y = tamanhoTabuleiro - 1; y >= 0; y--) {
            for (int x = 0; x < tamanhoTabuleiro; x++) {
                StackPane celula = criarCelula(larguraCelula, alturaCelula);
                double dimensaoReferencia = Math.min(larguraCelula, alturaCelula);

                if (alimentoDisponivel && x == alimentoX && y == alimentoY) {
                    adicionarAlimento(celula, dimensaoReferencia);
                }

                for (Obstaculo obstaculo : obstaculos) {
                    if (obstaculo.isAtivo() && obstaculo.getX() == x && obstaculo.getY() == y) {
                        celula.getChildren().add(criarVisualObstaculo(obstaculo, dimensaoReferencia));
                    }
                }

                boolean robo1Aqui = x == robo1.getX() && y == robo1.getY();
                boolean robo2Aqui = robo2 != null && x == robo2.getX() && y == robo2.getY();
                robo1Aqui &= robo1.isAtivo();
                robo2Aqui &= robo2 != null && robo2.isAtivo();
                if (robo1Aqui && robo2Aqui) {
                    HBox robos = new HBox(dimensaoReferencia * 0.04,
                            criarVisualRobo(robo1, dimensaoReferencia, 0.40),
                            criarVisualRobo(robo2, dimensaoReferencia, 0.40));
                    robos.setAlignment(Pos.CENTER);
                    celula.getChildren().add(robos);
                } else if (robo1Aqui) {
                    celula.getChildren().add(criarVisualRobo(robo1, dimensaoReferencia, 0.60));
                } else if (robo2Aqui) {
                    celula.getChildren().add(criarVisualRobo(robo2, dimensaoReferencia, 0.60));
                }

                tabuleiro.add(celula, x, tamanhoTabuleiro - 1 - y);
            }
        }

        if (turnoAtual != null && !turnoAtual.isBlank()) {
            turnoLabel.setText(turnoAtual);
        }
    }

    private StackPane criarVisualObstaculo(Obstaculo obstaculo, double dimensaoReferencia) {
        if (obstaculo instanceof Bomba) {
            Circle corpo = new Circle(dimensaoReferencia * 0.2, Color.web("#334155"));
            Circle pavio = new Circle(dimensaoReferencia * 0.07, Color.CRIMSON);
            pavio.setTranslateY(-dimensaoReferencia * 0.16);
            return new StackPane(corpo, pavio);
        }

        if (obstaculo instanceof Rocha) {
            double escala = dimensaoReferencia * 0.22;
            Polygon rocha = new Polygon(0, -escala, escala, -escala * 0.35, escala * 0.8, escala,
                    -escala * 0.8, escala, -escala, -escala * 0.3);
            rocha.setFill(Color.web("#64748b"));
            return new StackPane(rocha);
        }

        return new StackPane();
    }

    private String traduzirMovimentoParaUsuario(String movimento) {
        if (movimento == null) {
            return "movimento";
        }

        return switch (movimento.trim().toLowerCase()) {
            case "up" -> "cima";
            case "down" -> "baixo";
            case "left" -> "esquerda";
            case "right" -> "direita";
            default -> movimento;
        };
    }

    public void registrarMovimento(String nomeRobo, String movimento, int x, int y) {
        String nomeMovimento = traduzirMovimentoParaUsuario(movimento);
        adicionarJogada(nomeRobo, nomeMovimento, x, y, false);
        movimentosValidos++;
        contadoresLabel.setText("Posição inicial: (0, 0)\nMovimentos válidos: " + movimentosValidos
                + "\nMovimentos inválidos: " + movimentosInvalidos);
    }

    public void registrarMovimentoInvalido(String nomeRobo, String movimento, int x, int y) {
        String nomeMovimento = traduzirMovimentoParaUsuario(movimento);
        adicionarJogada(nomeRobo, nomeMovimento, x, y, true);
        movimentosInvalidos++;
        contadoresLabel.setText("Posição inicial: (0, 0)\nMovimentos válidos: " + movimentosValidos
                + "\nMovimentos inválidos: " + movimentosInvalidos);
    }

    private void adicionarJogada(String nomeRobo, String movimento, int x, int y, boolean invalido) {
        if (jogadasRegistradas == 0) {
            historicoLista.getChildren().clear();
        }
        jogadasRegistradas++;

        Label numero = new Label(String.format("%02d", jogadasRegistradas));
        numero.setMinSize(28, 28);
        numero.setAlignment(Pos.CENTER);
        numero.setStyle(
                "-fx-background-color: #e2e8f0; -fx-background-radius: 14; -fx-text-fill: #334155; -fx-font-size: 11px; -fx-font-weight: bold;");

        String nomeExibido = nomeRobo == null || nomeRobo.isBlank() ? "Robô" : "Robô " + nomeRobo;
        Label nome = new Label(nomeExibido);
        nome.setWrapText(true);
        nome.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nome, Priority.ALWAYS);
        nome.setStyle("-fx-text-fill: #0f172a; -fx-font-size: 12px; -fx-font-weight: bold;");
        HBox identificacao = new HBox(6, new Circle(5, obterCorPorNome(nomeRobo)), nome);
        identificacao.setAlignment(Pos.CENTER_LEFT);

        Label detalhe = new Label(movimento + " · posição (" + x + ", " + y + ")"
                + (invalido ? " · inválido" : ""));
        detalhe.setWrapText(true);
        detalhe.setMinWidth(0);
        detalhe.setMaxWidth(Double.MAX_VALUE);
        detalhe.setStyle(invalido
                ? "-fx-text-fill: #b91c1c; -fx-font-size: 12px;"
                : "-fx-text-fill: #475569; -fx-font-size: 12px;");

        VBox descricao = new VBox(3, identificacao, detalhe);
        descricao.setMinWidth(0);
        descricao.setMaxWidth(Double.MAX_VALUE);
        HBox entrada = new HBox(8, numero, descricao);
        HBox.setHgrow(descricao, Priority.ALWAYS);
        entrada.setAlignment(Pos.TOP_LEFT);
        entrada.setMaxWidth(Double.MAX_VALUE);
        entrada.setStyle("-fx-padding: 8px 4px; -fx-border-color: transparent transparent #e2e8f0 transparent;");
        historicoLista.getChildren().add(entrada);
        historicoScroll.setVvalue(1.0);
    }

    public void mostrarMensagem(String mensagem) {
        mensagemLabel.setText(mensagem);
        temporizadorMensagem.playFromStart();
    }

    public void configurarModoSimulacao(Runnable aoEncerrar) {
        desabilitarControles(controles, true);
        encerrarSimulacao.setOnAction(event -> aoEncerrar.run());
        encerrarSimulacao.setManaged(true);
        encerrarSimulacao.setVisible(true);
    }

    public void atualizarContadoresSimulacao(String texto) {
        contadoresLabel.setText(texto);
    }

    public void bloquearControles() {
        if (controles != null) {
            desabilitarControles(controles, true);
        }
    }

    private void desabilitarControles(HBox grupo, boolean bloquear) {
        for (Node node : grupo.getChildren()) {
            node.setDisable(bloquear);
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}
