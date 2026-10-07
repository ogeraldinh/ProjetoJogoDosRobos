package robotgame;

import robotgame.controller.JogoController;
import robotgame.controller.SimulacaoAutomatica;
import robotgame.controller.SimulacaoController;
import robotgame.model.Bomba;
import robotgame.model.Obstaculo;
import robotgame.model.Robo;
import robotgame.model.RoboInteligente;
import robotgame.model.Rocha;
import robotgame.view.TabuleiroView;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Control;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RoboApplication extends Application {
    private static final String[] CORES = { "Azul", "Vermelho", "Verde", "Amarelo", "Roxo", "Laranja", "Preto" };
    private static final double LARGURA_MENU = 640;
    private static final double MARGEM_HORIZONTAL_MENU = 36;
    private static final double LARGURA_CONTEUDO_MENU = LARGURA_MENU - 2 * MARGEM_HORIZONTAL_MENU;
    private static final double ESPACO_ENTRE_ROBOS = 12;
    private static final double LARGURA_BLOCO_ROBO = (LARGURA_CONTEUDO_MENU - ESPACO_ENTRE_ROBOS) / 2;

    @Override
    public void start(Stage stage) {
        VBox menu = criarMenu(stage);
        Scene menuScene = new Scene(menu, 640, 580);

        stage.setTitle("Menu - Jogo dos Robôs");
        stage.setScene(menuScene);
        stage.setResizable(false);
        stage.show();
    }

    private VBox criarMenu(Stage stage) {
        Label titulo = new Label("Jogo dos Robôs");
        titulo.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label subtitulo = new Label("Escolha como jogar");
        subtitulo.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

        ToggleGroup grupoModo = new ToggleGroup();
        ToggleButton modoInterativo = criarCartaoModo("Interativo", "Você controla os movimentos");
        ToggleButton modoSimulacao = criarCartaoModo("Simulação automática", "Os robôs jogam sozinhos");
        for (ToggleButton modo : List.of(modoInterativo, modoSimulacao)) {
            modo.setMinWidth(LARGURA_BLOCO_ROBO);
            modo.setPrefWidth(LARGURA_BLOCO_ROBO);
            modo.setMaxWidth(LARGURA_BLOCO_ROBO);
        }
        modoInterativo.setToggleGroup(grupoModo);
        modoSimulacao.setToggleGroup(grupoModo);
        grupoModo.selectToggle(modoInterativo);
        HBox seletorModo = new HBox(ESPACO_ENTRE_ROBOS, modoInterativo, modoSimulacao);
        seletorModo.setMinWidth(LARGURA_CONTEUDO_MENU);
        seletorModo.setPrefWidth(LARGURA_CONTEUDO_MENU);
        seletorModo.setMaxWidth(LARGURA_CONTEUDO_MENU);
        seletorModo.setAlignment(Pos.CENTER);

        Label labelFormato = new Label("Formato:");
        ChoiceBox<String> formatoInterativo = new ChoiceBox<>(
                FXCollections.observableArrayList("1 robô", "2 robôs"));
        formatoInterativo.setValue("1 robô");
        ChoiceBox<String> formatoSimulacao = new ChoiceBox<>(FXCollections.observableArrayList(
                "Disputa pela comida", "Ambos buscam o alimento", "Com obstáculos"));
        formatoSimulacao.setValue("Ambos buscam o alimento");

        Label tituloRobo1 = new Label("ROBÔ 1");
        tituloRobo1.setStyle("-fx-text-fill: #2563eb; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label tituloRobo2 = new Label("ROBÔ 2");
        tituloRobo2.setStyle("-fx-text-fill: #2563eb; -fx-font-size: 12px; -fx-font-weight: bold;");
        Circle amostraCor1 = new Circle(6, Color.DODGERBLUE);
        Circle amostraCor2 = new Circle(6, Color.CRIMSON);
        HBox cabecalhoRobo1 = new HBox(8, amostraCor1, tituloRobo1);
        HBox cabecalhoRobo2 = new HBox(8, amostraCor2, tituloRobo2);
        cabecalhoRobo1.setAlignment(Pos.CENTER_LEFT);
        cabecalhoRobo2.setAlignment(Pos.CENTER_LEFT);

        Label labelCor1 = new Label("Cor");
        ChoiceBox<String> corRobo1 = new ChoiceBox<>(FXCollections.observableArrayList(CORES));
        corRobo1.setValue("Azul");

        Label labelCor2 = new Label("Cor");
        ChoiceBox<String> corRobo2 = new ChoiceBox<>(FXCollections.observableArrayList(CORES));
        corRobo2.setValue("Vermelho");

        Label labelInteligencia1 = new Label("Inteligência");
        ChoiceBox<String> inteligenciaRobo1 = new ChoiceBox<>(
                FXCollections.observableArrayList("Normal", "Inteligente"));
        inteligenciaRobo1.setValue("Normal");

        Label labelInteligencia2 = new Label("Inteligência");
        ChoiceBox<String> inteligenciaRobo2 = new ChoiceBox<>(
                FXCollections.observableArrayList("Normal", "Inteligente"));
        inteligenciaRobo2.setValue("Inteligente");

        Label labelAlimentoX = new Label("Posição X do alimento:");
        labelAlimentoX.setWrapText(true);
        int[] posicaoPadraoX = { calcularPosicaoPadraoX(6) };
        int[] posicaoPadraoY = { calcularPosicaoPadraoY(6) };
        boolean[] posicaoXPersonalizada = { false };
        boolean[] posicaoYPersonalizada = { false };
        boolean[] atualizandoPosicaoPadrao = { false };
        TextField alimentoX = new TextField(String.valueOf(posicaoPadraoX[0]));

        Label labelAlimentoY = new Label("Posição Y do alimento:");
        labelAlimentoY.setWrapText(true);
        TextField alimentoY = new TextField(String.valueOf(posicaoPadraoY[0]));

        Label labelTamanho = new Label("Tamanho do tabuleiro:");
        labelTamanho.setWrapText(true);
        TextField tamanhoTabuleiro = new TextField("6");
        tamanhoTabuleiro.setPromptText("4 a 10");

        Label labelObstaculos = new Label("Quantidade de obstáculos:");
        labelObstaculos.setWrapText(true);
        labelObstaculos.setMaxWidth(160);
        int[] padraoObstaculos = { calcularQuantidadePadraoObstaculos(6) };
        boolean[] quantidadePersonalizada = { false };
        boolean[] atualizandoQuantidadePadrao = { false };
        TextField quantidadeObstaculos = new TextField(String.valueOf(padraoObstaculos[0]));
        quantidadeObstaculos.textProperty().addListener((obs, anterior, atual) -> {
            if (!atualizandoQuantidadePadrao[0]) {
                try {
                    quantidadePersonalizada[0] = Integer.parseInt(atual.trim()) != padraoObstaculos[0];
                } catch (NumberFormatException exception) {
                    quantidadePersonalizada[0] = true;
                }
            }
        });
        tamanhoTabuleiro.textProperty().addListener((obs, anterior, atual) -> {
            try {
                int tamanho = Integer.parseInt(atual.trim());
                if (tamanho < Robo.TAMANHO_MINIMO_TABULEIRO || tamanho > Robo.TAMANHO_MAXIMO_TABULEIRO) {
                    return;
                }

                int novoX = calcularPosicaoPadraoX(tamanho);
                int novoY = calcularPosicaoPadraoY(tamanho);
                if (!posicaoXPersonalizada[0]
                        || alimentoX.getText().equals(String.valueOf(posicaoPadraoX[0]))) {
                    atualizandoPosicaoPadrao[0] = true;
                    alimentoX.setText(String.valueOf(novoX));
                    atualizandoPosicaoPadrao[0] = false;
                    posicaoXPersonalizada[0] = false;
                }
                if (!posicaoYPersonalizada[0]
                        || alimentoY.getText().equals(String.valueOf(posicaoPadraoY[0]))) {
                    atualizandoPosicaoPadrao[0] = true;
                    alimentoY.setText(String.valueOf(novoY));
                    atualizandoPosicaoPadrao[0] = false;
                    posicaoYPersonalizada[0] = false;
                }
                posicaoPadraoX[0] = novoX;
                posicaoPadraoY[0] = novoY;

                int novoPadrao = calcularQuantidadePadraoObstaculos(tamanho);
                if (!quantidadePersonalizada[0]
                        || quantidadeObstaculos.getText().equals(String.valueOf(padraoObstaculos[0]))) {
                    atualizandoQuantidadePadrao[0] = true;
                    quantidadeObstaculos.setText(String.valueOf(novoPadrao));
                    atualizandoQuantidadePadrao[0] = false;
                    quantidadePersonalizada[0] = false;
                }
                padraoObstaculos[0] = novoPadrao;
            } catch (NumberFormatException exception) {
            }
        });
        alimentoX.textProperty().addListener((obs, anterior, atual) -> {
            if (!atualizandoPosicaoPadrao[0]) {
                posicaoXPersonalizada[0] = !atual.equals(String.valueOf(posicaoPadraoX[0]));
            }
        });
        alimentoY.textProperty().addListener((obs, anterior, atual) -> {
            if (!atualizandoPosicaoPadrao[0]) {
                posicaoYPersonalizada[0] = !atual.equals(String.valueOf(posicaoPadraoY[0]));
            }
        });
        Label labelVelocidade = new Label("Velocidade da simulação:");
        labelVelocidade.setWrapText(true);
        labelVelocidade.setPrefWidth(140);
        labelVelocidade.setMaxWidth(140);
        ChoiceBox<String> velocidadeSimulacao = new ChoiceBox<>(FXCollections.observableArrayList("1x", "2x"));
        velocidadeSimulacao.setValue("1x");
        for (Control controle : List.of(formatoInterativo, formatoSimulacao, corRobo1, corRobo2, alimentoX,
                inteligenciaRobo1, inteligenciaRobo2, alimentoY, tamanhoTabuleiro, quantidadeObstaculos,
                velocidadeSimulacao)) {
            controle.setPrefWidth(250);
            aplicarEstiloCampo(controle);
        }
        formatoInterativo.setPrefWidth(230);
        formatoSimulacao.setPrefWidth(250);
        corRobo1.setPrefWidth(155);
        corRobo2.setPrefWidth(155);
        inteligenciaRobo1.setPrefWidth(155);
        inteligenciaRobo2.setPrefWidth(155);
        alimentoX.setPrefWidth(72);
        alimentoY.setPrefWidth(72);
        tamanhoTabuleiro.setPrefWidth(72);
        quantidadeObstaculos.setPrefWidth(72);
        velocidadeSimulacao.setPrefWidth(90);

        HBox linhaCorRobo1 = new HBox(8, labelCor1, corRobo1);
        HBox linhaInteligenciaRobo1 = new HBox(8, labelInteligencia1, inteligenciaRobo1);
        HBox linhaCorRobo2 = new HBox(8, labelCor2, corRobo2);
        HBox linhaInteligenciaRobo2 = new HBox(8, labelInteligencia2, inteligenciaRobo2);
        for (HBox linha : List.of(linhaCorRobo1, linhaInteligenciaRobo1, linhaCorRobo2,
                linhaInteligenciaRobo2)) {
            linha.setAlignment(Pos.CENTER_LEFT);
        }
        for (Label label : List.of(labelCor1, labelCor2, labelInteligencia1, labelInteligencia2)) {
            label.setPrefWidth(80);
            label.setMinWidth(80);
        }

        VBox blocoRobo1 = new VBox(9, cabecalhoRobo1, linhaCorRobo1, linhaInteligenciaRobo1);
        VBox blocoRobo2 = new VBox(9, cabecalhoRobo2, linhaCorRobo2, linhaInteligenciaRobo2);
        for (VBox bloco : List.of(blocoRobo1, blocoRobo2)) {
            bloco.setPadding(new Insets(12));
            bloco.setPrefWidth(LARGURA_BLOCO_ROBO);
            bloco.setMinWidth(0);
            bloco.setMaxWidth(Double.MAX_VALUE);
            bloco.setStyle(
                    "-fx-background-color: #ffffff; -fx-border-color: #dbeafe; -fx-border-radius: 10; -fx-background-radius: 10;");
        }
        HBox linhaFormato = new HBox(12, labelFormato, formatoInterativo, formatoSimulacao);
        linhaFormato.setMinWidth(LARGURA_CONTEUDO_MENU);
        linhaFormato.setPrefWidth(LARGURA_CONTEUDO_MENU);
        linhaFormato.setMaxWidth(LARGURA_CONTEUDO_MENU);
        linhaFormato.setAlignment(Pos.CENTER_LEFT);
        linhaFormato.setPadding(new Insets(10, 12, 10, 12));
        linhaFormato.setStyle(
                "-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 10; -fx-background-radius: 10;");

        HBox linhaVelocidade = new HBox(8, labelVelocidade, velocidadeSimulacao);
        linhaVelocidade.setAlignment(Pos.CENTER_LEFT);
        HBox linhaObstaculos = new HBox(8, labelObstaculos, quantidadeObstaculos);
        linhaObstaculos.setAlignment(Pos.CENTER_LEFT);

        GridPane parametros = new GridPane();
        parametros.setHgap(10);
        parametros.setVgap(8);
        parametros.setMinWidth(LARGURA_CONTEUDO_MENU - 24);
        parametros.setPrefWidth(LARGURA_CONTEUDO_MENU - 24);
        parametros.setMaxWidth(Double.MAX_VALUE);
        HBox linhaAlimentoX = new HBox(6, labelAlimentoX, alimentoX);
        HBox linhaAlimentoY = new HBox(6, labelAlimentoY, alimentoY);
        HBox linhaTamanho = new HBox(6, labelTamanho, tamanhoTabuleiro);
        for (HBox linha : List.of(linhaAlimentoX, linhaAlimentoY, linhaTamanho)) {
            linha.setAlignment(Pos.CENTER_LEFT);
        }

        Label tituloParametros = new Label("TABULEIRO E SIMULAÇÃO");
        tituloParametros.setStyle("-fx-text-fill: #2563eb; -fx-font-size: 11px; -fx-font-weight: bold;");
        VBox blocoParametros = new VBox(8, tituloParametros, parametros);
        blocoParametros.setMinWidth(LARGURA_CONTEUDO_MENU);
        blocoParametros.setPrefWidth(LARGURA_CONTEUDO_MENU);
        blocoParametros.setMaxWidth(LARGURA_CONTEUDO_MENU);
        blocoParametros.setPadding(new Insets(12));
        blocoParametros.setStyle(
                "-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 10; -fx-background-radius: 10;");

        GridPane configuracoes = new GridPane();
        configuracoes.setHgap(ESPACO_ENTRE_ROBOS);
        configuracoes.setVgap(10);
        configuracoes.setMinWidth(LARGURA_CONTEUDO_MENU);
        configuracoes.setPrefWidth(LARGURA_CONTEUDO_MENU);
        configuracoes.setMaxWidth(LARGURA_CONTEUDO_MENU);
        configuracoes.add(linhaFormato, 0, 0, 2, 1);
        configuracoes.add(blocoRobo1, 0, 1);
        configuracoes.add(blocoRobo2, 1, 1);
        configuracoes.add(blocoParametros, 0, 2, 2, 1);

        Runnable atualizarFormulario = () -> {
            boolean automatico = modoSimulacao.isSelected();
            formatoInterativo.setVisible(!automatico);
            formatoInterativo.setManaged(!automatico);
            formatoSimulacao.setVisible(automatico);
            formatoSimulacao.setManaged(automatico);
            boolean mostrarRobo2 = automatico || "2 robôs".equals(formatoInterativo.getValue());
            blocoRobo2.setVisible(mostrarRobo2);
            blocoRobo2.setManaged(mostrarRobo2);
            boolean modoIndividual = !mostrarRobo2;
            double larguraParametros = modoIndividual ? LARGURA_BLOCO_ROBO : LARGURA_CONTEUDO_MENU;
            GridPane.setConstraints(blocoParametros, modoIndividual ? 1 : 0, modoIndividual ? 1 : 2,
                    modoIndividual ? 1 : 2, 1);
            blocoParametros.setMinWidth(larguraParametros);
            blocoParametros.setPrefWidth(larguraParametros);
            blocoParametros.setMaxWidth(larguraParametros);
            ajustarParametros(parametros, modoIndividual, labelAlimentoX, alimentoX, labelAlimentoY, alimentoY,
                    labelTamanho, tamanhoTabuleiro, linhaAlimentoX, linhaAlimentoY, linhaTamanho, linhaVelocidade,
                    linhaObstaculos);
            linhaInteligenciaRobo1.setVisible(automatico);
            linhaInteligenciaRobo1.setManaged(automatico);
            linhaInteligenciaRobo2.setVisible(automatico);
            linhaInteligenciaRobo2.setManaged(automatico);
            linhaVelocidade.setVisible(automatico);
            linhaVelocidade.setManaged(automatico);
            boolean doisRobos = automatico || "2 robôs".equals(formatoInterativo.getValue());
            corRobo1.setDisable(false);
            corRobo2.setDisable(!doisRobos);
            boolean comObstaculos = automatico && "Com obstáculos".equals(formatoSimulacao.getValue());
            linhaObstaculos.setVisible(comObstaculos);
            linhaObstaculos.setManaged(comObstaculos);
            atualizarEstiloModo(modoInterativo);
            atualizarEstiloModo(modoSimulacao);
        };
        grupoModo.selectedToggleProperty().addListener((obs, oldValue, newValue) -> atualizarFormulario.run());
        formatoInterativo.valueProperty().addListener((obs, oldValue, newValue) -> atualizarFormulario.run());
        formatoSimulacao.valueProperty().addListener((obs, oldValue, newValue) -> atualizarFormulario.run());
        corRobo1.valueProperty().addListener((obs, oldValue, newValue) -> amostraCor1.setFill(corParaVisual(newValue)));
        corRobo2.valueProperty().addListener((obs, oldValue, newValue) -> amostraCor2.setFill(corParaVisual(newValue)));
        modoInterativo.focusedProperty().addListener((obs, oldValue, newValue) -> atualizarFormulario.run());
        modoSimulacao.focusedProperty().addListener((obs, oldValue, newValue) -> atualizarFormulario.run());
        atualizarFormulario.run();

        Button iniciar = new Button("Iniciar jogo");
        iniciar.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 11 24 11 24; -fx-cursor: hand;");
        iniciar.focusedProperty().addListener((obs, antigo, focado) -> iniciar.setStyle(focado
                ? "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 11 24 11 24; -fx-border-color: #93c5fd; -fx-border-radius: 12; -fx-cursor: hand;"
                : "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 11 24 11 24; -fx-cursor: hand;"));
        iniciar.setOnAction(event -> {
            String cor1 = corRobo1.getValue();
            String cor2 = corRobo2.getValue();

            int x;
            int y;
            int tamanho;
            int qtdObs = 0;

            try {
                x = lerInteiro(alimentoX, "Posição X do alimento");
                y = lerInteiro(alimentoY, "Posição Y do alimento");
                tamanho = lerInteiro(tamanhoTabuleiro, "Tamanho do tabuleiro");

                boolean comObstaculos = modoSimulacao.isSelected()
                        && "Com obstáculos".equals(formatoSimulacao.getValue());
                if (comObstaculos) {
                    qtdObs = lerInteiro(quantidadeObstaculos, "Quantidade de obstáculos");
                }
            } catch (NumberFormatException e) {
                mostrarErro("Valor inválido", e.getMessage());
                return;
            }
            if (tamanho < Robo.TAMANHO_MINIMO_TABULEIRO || tamanho > Robo.TAMANHO_MAXIMO_TABULEIRO) {
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("Tamanho inválido");
                alerta.setHeaderText("Tamanho do tabuleiro fora do limite");
                alerta.setContentText("Informe um tamanho entre 4 e 10.");
                alerta.showAndWait();
                return;
            }

            if (x < 0 || y < 0 || x >= tamanho || y >= tamanho) {
                mostrarErro("Posição do alimento inválida", "O alimento precisa estar dentro do tabuleiro.");
                return;
            }
            if (x == 0 && y == 0) {
                mostrarErro("Posição do alimento inválida",
                        "O alimento não pode ficar na posição inicial dos robôs (0, 0).");
                return;
            }

            boolean doisRobos = modoSimulacao.isSelected() || "2 robôs".equals(formatoInterativo.getValue());
            if (doisRobos && cor1.equalsIgnoreCase(cor2)) {
                mostrarErro("Cores iguais", "Escolha uma cor diferente para cada robô.");
                return;
            }

            if (modoInterativo.isSelected()) {
                if ("2 robôs".equals(formatoInterativo.getValue())) {
                    abrirJogoDoisRobos(stage, cor1, cor2, x, y, tamanho);
                } else {
                    abrirJogo(stage, cor1, x, y, tamanho, "Interativo");
                }
                return;
            }

            if ("Com obstáculos".equals(formatoSimulacao.getValue())) {
                int quantidadeMaxima = tamanho * tamanho - x - y - 1;
                if (qtdObs < 0 || qtdObs > quantidadeMaxima) {
                    mostrarErro("Quantidade inválida",
                            "Escolha entre 0 e " + quantidadeMaxima
                                    + " obstáculos para manter uma rota até o alimento.");
                    return;
                }
                abrirSimulacao(stage, cor1, cor2, inteligenciaRobo1.getValue(), inteligenciaRobo2.getValue(),
                        velocidadeSimulacao.getValue(), x, y, tamanho, SimulacaoAutomatica.Tipo.OBSTACULOS, qtdObs);
                return;
            }

            SimulacaoAutomatica.Tipo tipo = "Disputa pela comida".equals(formatoSimulacao.getValue())
                    ? SimulacaoAutomatica.Tipo.DISPUTA
                    : SimulacaoAutomatica.Tipo.COMPARACAO;
            abrirSimulacao(stage, cor1, cor2, inteligenciaRobo1.getValue(), inteligenciaRobo2.getValue(),
                    velocidadeSimulacao.getValue(), x, y, tamanho, tipo, 0);
        });

        VBox menu = new VBox(14, titulo, subtitulo, seletorModo, configuracoes, iniciar);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(18, 36, 18, 36));
        menu.setStyle("-fx-background-color: #f8fafc;");
        return menu;
    }

    private void ajustarParametros(GridPane parametros, boolean compacto, Label labelAlimentoX, TextField alimentoX,
            Label labelAlimentoY, TextField alimentoY, Label labelTamanho, TextField tamanhoTabuleiro,
            HBox linhaAlimentoX, HBox linhaAlimentoY, HBox linhaTamanho, HBox linhaVelocidade,
            HBox linhaObstaculos) {
        parametros.getChildren().clear();
        linhaAlimentoX.getChildren().clear();
        linhaAlimentoY.getChildren().clear();
        linhaTamanho.getChildren().clear();

        if (compacto) {
            double largura = LARGURA_BLOCO_ROBO - 24;
            parametros.setHgap(0);
            parametros.setVgap(6);
            parametros.setMinWidth(largura);
            parametros.setPrefWidth(largura);
            parametros.setMaxWidth(largura);

            linhaAlimentoX.getChildren().setAll(labelAlimentoX, alimentoX);
            linhaAlimentoY.getChildren().setAll(labelAlimentoY, alimentoY);
            linhaTamanho.getChildren().setAll(labelTamanho, tamanhoTabuleiro);
            parametros.add(linhaAlimentoX, 0, 0);
            parametros.add(linhaAlimentoY, 0, 1);
            parametros.add(linhaTamanho, 0, 2);
            parametros.add(linhaVelocidade, 0, 3);
            parametros.add(linhaObstaculos, 0, 4);
            return;
        }

        parametros.setHgap(10);
        parametros.setVgap(8);
        parametros.setMinWidth(LARGURA_CONTEUDO_MENU - 24);
        parametros.setPrefWidth(LARGURA_CONTEUDO_MENU - 24);
        parametros.setMaxWidth(Double.MAX_VALUE);
        parametros.add(labelAlimentoX, 0, 0);
        parametros.add(alimentoX, 1, 0);
        parametros.add(labelAlimentoY, 2, 0);
        parametros.add(alimentoY, 3, 0);
        parametros.add(labelTamanho, 0, 1);
        parametros.add(tamanhoTabuleiro, 1, 1);
        parametros.add(linhaVelocidade, 2, 1, 2, 1);
        parametros.add(linhaObstaculos, 0, 2, 4, 1);
    }

    private String estiloModo(boolean selecionado, boolean focado) {
        String borda = focado ? "#2563eb" : selecionado ? "#60a5fa" : "#cbd5e1";
        String fundo = selecionado ? "#dbeafe" : "#ffffff";
        String texto = selecionado ? "#1d4ed8" : "#475569";
        return "-fx-background-color: " + fundo + "; -fx-text-fill: " + texto
                + "; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-color: " + borda
                + "; -fx-border-radius: 10; -fx-padding: 10 18 10 18;";
    }

    private ToggleButton criarCartaoModo(String titulo, String descricao) {
        Label tituloCartao = new Label(titulo);
        tituloCartao.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Label descricaoCartao = new Label(descricao);
        descricaoCartao.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        VBox conteudo = new VBox(4, tituloCartao, descricaoCartao);
        conteudo.setAlignment(Pos.CENTER_LEFT);

        ToggleButton cartao = new ToggleButton();
        cartao.setGraphic(conteudo);
        cartao.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        cartao.setAlignment(Pos.CENTER_LEFT);
        cartao.setPrefSize(250, 64);
        cartao.setMinSize(250, 64);
        cartao.setMaxSize(250, 64);
        return cartao;
    }

    private void atualizarEstiloModo(ToggleButton modo) {
        modo.setStyle(estiloModo(modo.isSelected(), modo.isFocused()));
    }

    private void aplicarEstiloCampo(Control controle) {
        controle.setStyle(estiloCampo(false));
        controle.focusedProperty().addListener((obs, antigo, focado) -> controle.setStyle(estiloCampo(focado)));
    }

    private String estiloCampo(boolean focado) {
        String borda = focado ? "#2563eb" : "#cbd5e1";
        String fundo = focado ? "#eff6ff" : "#ffffff";
        return "-fx-background-color: " + fundo + "; -fx-border-color: " + borda
                + "; -fx-border-radius: 8; -fx-background-radius: 8;";
    }

    private Color corParaVisual(String nome) {
        return switch (nome == null ? "" : nome.toLowerCase()) {
            case "vermelho" -> Color.CRIMSON;
            case "verde" -> Color.FORESTGREEN;
            case "amarelo" -> Color.GOLD;
            case "roxo" -> Color.PURPLE;
            case "laranja" -> Color.ORANGE;
            case "preto" -> Color.BLACK;
            default -> Color.DODGERBLUE;
        };
    }

    private void mostrarErro(String titulo, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private void abrirSimulacao(Stage stage, String cor1, String cor2, String inteligencia1, String inteligencia2,
            String velocidade, int alimentoX, int alimentoY, int tamanhoTabuleiro, SimulacaoAutomatica.Tipo tipo,
            int quantidadeObstaculos) {
        Robo robo1 = criarRobo(cor1, inteligencia1, tamanhoTabuleiro);
        Robo robo2 = criarRobo(cor2, inteligencia2, tamanhoTabuleiro);
        List<Obstaculo> obstaculos = tipo == SimulacaoAutomatica.Tipo.OBSTACULOS
                ? criarObstaculos(quantidadeObstaculos, tamanhoTabuleiro, alimentoX, alimentoY)
                : List.of();

        JogoController controllerDeTela = new JogoController(robo1, robo2, alimentoX, alimentoY);
        TabuleiroView view = new TabuleiroView(controllerDeTela);
        controllerDeTela.setView(view);
        controllerDeTela.atualizarTela();

        SimulacaoAutomatica simulacao = new SimulacaoAutomatica(tipo, robo1, robo2, alimentoX, alimentoY,
                obstaculos);
        SimulacaoController controladorSimulacao = new SimulacaoController(simulacao, view,
                resumo -> mostrarResultadoSimulacao(stage, resumo), "2x".equals(velocidade) ? 2.0 : 1.0);
        view.configurarModoSimulacao(() -> {
            controladorSimulacao.parar();
            start(stage);
        });

        String nomeModo = switch (tipo) {
            case DISPUTA -> "Disputa pela comida";
            case COMPARACAO -> "Ambos buscam o alimento";
            case OBSTACULOS -> "Simulação com obstáculos";
        };
        stage.setTitle("Jogo dos Robôs - " + nomeModo);
        stage.setScene(new Scene(view.getRoot(), 900, 680));
        stage.setResizable(false);
        stage.show();
        controladorSimulacao.iniciar();
    }

    private Robo criarRobo(String cor, String inteligencia, int tamanhoTabuleiro) {
        return "Inteligente".equals(inteligencia)
                ? new RoboInteligente(cor, tamanhoTabuleiro)
                : new Robo(cor, tamanhoTabuleiro);
    }

    private List<Obstaculo> criarObstaculos(int quantidade, int tamanho, int alimentoX, int alimentoY) {
        List<int[]> posicoesDisponiveis = new ArrayList<>();
        boolean[][] rotaLivre = new boolean[tamanho][tamanho];
        for (int x = 0; x <= alimentoX; x++) {
            rotaLivre[x][0] = true;
        }
        for (int y = 0; y <= alimentoY; y++) {
            rotaLivre[alimentoX][y] = true;
        }

        for (int y = 0; y < tamanho; y++) {
            for (int x = 0; x < tamanho; x++) {
                if (!rotaLivre[x][y]) {
                    posicoesDisponiveis.add(new int[] { x, y });
                }
            }
        }
        Collections.shuffle(posicoesDisponiveis, new Random());

        List<Obstaculo> obstaculos = new ArrayList<>();
        for (int indice = 0; indice < quantidade; indice++) {
            int[] posicao = posicoesDisponiveis.get(indice);
            Obstaculo obstaculo = indice % 2 == 0
                    ? new Bomba(indice + 1, posicao[0], posicao[1])
                    : new Rocha(indice + 1, posicao[0], posicao[1]);
            obstaculos.add(obstaculo);
        }
        return obstaculos;
    }

    private void mostrarResultadoSimulacao(Stage stage, String resumo) {
        Stage popup = new Stage();

        popup.initOwner(stage);
        popup.setTitle("Simulação concluída");

        Label titulo = new Label("Resultado da simulação");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label resultado = new Label(resumo);
        resultado.setWrapText(true);
        resultado.setStyle("-fx-font-size: 14px;");

        Button voltarMenu = new Button("Voltar ao menu");
        voltarMenu.setOnAction(event -> {
            popup.close();
            start(stage);
        });

        Button encerrar = new Button("Encerrar");
        encerrar.setOnAction(event -> {
            popup.close();
            stage.close();
        });

        HBox botoes = new HBox(12, voltarMenu, encerrar);
        botoes.setAlignment(Pos.CENTER);

        VBox conteudo = new VBox(18, titulo, resultado, botoes);
        conteudo.setAlignment(Pos.CENTER);
        conteudo.setPadding(new Insets(24));
        conteudo.setPrefWidth(500);
        conteudo.setPrefHeight(280);

        popup.setScene(new Scene(conteudo, 500, 280));
        popup.setResizable(false);
        popup.showAndWait();
    }

    private void abrirJogo(Stage stage, String cor, int alimentoX, int alimentoY, int tamanhoTabuleiro, String modo) {
        Robo robo = "Robô inteligente".equals(modo) ? new RoboInteligente(cor, tamanhoTabuleiro)
                : new Robo(cor, tamanhoTabuleiro);
        JogoController controller = new JogoController(robo, alimentoX, alimentoY);
        TabuleiroView view = new TabuleiroView(controller);

        controller.setView(view);
        controller.setOnVitoria(() -> mostrarJanelaVitoria(stage, cor));
        controller.atualizarTela();

        Scene scene = new Scene(view.getRoot(), 900, 680);
        stage.setTitle("Jogo dos Robôs - " + modo + " - " + cor);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private void mostrarJanelaVitoria(Stage stage, String cor) {
        Stage popup = new Stage();
        popup.initOwner(stage);
        popup.setTitle("Alimento encontrado");

        Label mensagem = new Label("O robô " + cor + " encontrou o alimento!");
        mensagem.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button voltarMenu = new Button("Voltar ao menu");
        voltarMenu.setOnAction(event -> {
            popup.close();
            start(stage);
        });

        Button encerrar = new Button("Encerrar");
        encerrar.setOnAction(event -> {
            popup.close();
            stage.close();
        });

        VBox conteudo = new VBox(20, mensagem, voltarMenu, encerrar);
        conteudo.setAlignment(Pos.CENTER);
        conteudo.setPadding(new Insets(24));
        conteudo.setPrefWidth(420);
        conteudo.setPrefHeight(220);

        popup.setScene(new Scene(conteudo, 420, 220));
        popup.setResizable(true);
        popup.setMinWidth(420);
        popup.setMinHeight(220);
        popup.showAndWait();
    }

    private void abrirJogoDoisRobos(Stage stage, String cor1, String cor2, int alimentoX, int alimentoY,
            int tamanhoTabuleiro) {
        Robo robo1 = new Robo(cor1, tamanhoTabuleiro);
        Robo robo2 = new Robo(cor2, tamanhoTabuleiro);
        JogoController controller = new JogoController(robo1, robo2, alimentoX, alimentoY);
        TabuleiroView view = new TabuleiroView(controller);

        controller.setView(view);
        controller.setOnVitoria(() -> mostrarJanelaVitoria(stage, controller.getNomeRoboAtual()));
        controller.atualizarTela();

        Scene scene = new Scene(view.getRoot(), 900, 680);
        stage.setTitle("Jogo dos Robôs - 2 robôs - " + cor1 + " x " + cor2);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private int lerInteiro(TextField campo, String nomeCampo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException ex) {
            throw new NumberFormatException(
                    "O campo \"" + nomeCampo + "\" aceita apenas números inteiros.");
        }
    }

    static int calcularQuantidadePadraoObstaculos(int tamanhoTabuleiro) {
        return (int) Math.round(tamanhoTabuleiro * tamanhoTabuleiro * 0.25);
    }

    static int calcularPosicaoPadraoX(int tamanhoTabuleiro) {
        return tamanhoTabuleiro / 2;
    }

    static int calcularPosicaoPadraoY(int tamanhoTabuleiro) {
        return tamanhoTabuleiro / 2;
    }

}
