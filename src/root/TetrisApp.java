package root;


import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.List;

public class TetrisApp extends Application {
    private static final int WIDTH = 10;
    private static final int HEIGHT = 20;
    private static final int TILE_SIZE = 30;

    private Stage primaryStage;

    private Scene gameScene;
    private Label scoreLabel;
    private AnimationTimer timer;
    private Tetris game;
    private Canvas canvas;
    private GraphicsContext gc;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setOnCloseRequest(e -> {
            if (game != null) {
                SaveManager.saveGame(game);
            }
        });
        showMainMenu();
    }

    private void startGame(SaveData data) {
        game = new Tetris(WIDTH, HEIGHT);

        if (data == null)
            game.init();
        else
            game.loadFromSave(data);

        canvas = new Canvas(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
        gc = canvas.getGraphicsContext2D();

        scoreLabel = new Label("Score: 0");
        scoreLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: white;");
        HBox topBar = new HBox(scoreLabel);
        topBar.setStyle("-fx-background-color: #333333; -fx-padding: 10;");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button restartButton = new Button("Restart");
        Button menuButton = new Button("Back to Menu");

        restartButton.setFocusTraversable(false);
        menuButton.setFocusTraversable(false);

        restartButton.setOnAction(e -> restartGame());
        menuButton.setOnAction(e -> {
            if (!game.isGameOver())
                SaveManager.saveGame(game);
            timer.stop();
            showMainMenu();
            game.setScore(0);
        });

        HBox bottomBar = new HBox(20, restartButton, menuButton);
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setStyle("-fx-padding: 10; -fx-background-color: #222222;");

        BorderPane gameLayout = new BorderPane();
        gameLayout.setTop(topBar);
        gameLayout.setCenter(canvas);
        gameLayout.setBottom(bottomBar);

        gameScene = new Scene(gameLayout);
        primaryStage.setScene(gameScene);
        primaryStage.setTitle("Tetris");

        setupInput();

        timer = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (now - lastUpdate >= game.getDelay() * 1_000_000) {
                    if (!game.isGameOver()) {
                        game.step();
                        draw();
                        scoreLabel.setText("Score: " + game.getScore());
                    } else {
                        stop();
                        HighScoreManager.saveScore(game.getScore());
                        showGameOverScreen();
                        game.setScore(0);
                        SaveManager.deleteSave();
                    }
                    lastUpdate = now;
                }
            }
        };
        timer.start();
    }

    private void setupInput() {
        gameScene.setOnKeyPressed(event -> {
            if (game.isGameOver()) return;

            if (event.getCode() == KeyCode.LEFT) game.processInput("LEFT");
            else if (event.getCode() == KeyCode.RIGHT) game.processInput("RIGHT");
            else if (event.getCode() == KeyCode.DOWN) game.processInput("DOWN");
            else if (event.getCode() == KeyCode.UP || event.getCode() == KeyCode.SPACE) game.processInput("ROTATE");

            draw();
        });
    }

    private void draw() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        Field field = game.getField();
        Figure figure = game.getFigure();
        int[][] matrix = new int[HEIGHT][WIDTH];

        for (int i = 0; i < HEIGHT; i++) {
            System.arraycopy(field.getMatrix()[i], 0, matrix[i], 0, WIDTH);
        }

        int fx = figure.getX();
        int fy = figure.getY();
        int[][] fig = figure.getMatrix();
        for (int i = 0; i < fig.length; i++) {
            for (int j = 0; j < fig[i].length; j++) {
                if (fig[i][j] == 1) {
                    int x = fx + j;
                    int y = fy + i;
                    if (x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT) {
                        matrix[y][x] = 2;
                    }
                }
            }
        }

        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                switch (matrix[i][j]) {
                    case 0 -> gc.setFill(Color.LIGHTGRAY);
                    case 1 -> gc.setFill(Color.BLUE);
                    case 2 -> gc.setFill(Color.RED);
                }
                gc.fillRect(j * TILE_SIZE, i * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                gc.setStroke(Color.BLACK);
                gc.strokeRect(j * TILE_SIZE, i * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    private void showMainMenu() {
        VBox menuLayout = new VBox(20);
        menuLayout.setStyle("-fx-background-color: black; -fx-alignment: center;");
        menuLayout.setPrefSize(400, 600);

        Button startButton = new Button("Start Game");
        Button highScoresButton = new Button("High Scores");
        Button exitButton = new Button("Exit");

        startButton.setOnAction(e -> {
            if (SaveManager.hasSave()) {
                SaveData data = SaveManager.loadGame();
                if (data != null)
                    startGame(data);
            }
            else
                startGame(null);
        });
        highScoresButton.setOnAction(e -> showHighScores());
        exitButton.setOnAction(e -> primaryStage.close());

        menuLayout.getChildren().addAll(startButton, highScoresButton, exitButton);

        primaryStage.setScene(new Scene(menuLayout));
        primaryStage.setTitle("Tetris - Menu");
        primaryStage.show();
    }

    private void showGameOverScreen() {
        VBox layout = new VBox(20);
        layout.setStyle("-fx-background-color: darkred; -fx-alignment: center;");
        layout.setPrefSize(400, 600);

        Button backToMenuButton = new Button("Back to Menu");
        backToMenuButton.setOnAction(e -> showMainMenu());

        layout.getChildren().addAll(
                new javafx.scene.control.Label("Game Over! Score: " + game.getScore()),
                backToMenuButton
        );

        primaryStage.setScene(new Scene(layout));
        primaryStage.setTitle("Game Over");
    }

    private void restartGame() {
        game.setScore(0);
        timer.stop();
        startGame(null);
    }

    private void showHighScores() {
        List<Integer> scores = HighScoreManager.loadScores();

        VBox layout = new VBox(10);
        layout.setStyle("-fx-background-color: black; -fx-alignment: center;");
        layout.setPrefSize(400, 600);

        Label title = new Label("High Scores");
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-font-size: 20px;");

        VBox scoreList = new VBox(5);
        for (int i = 0; i < scores.size(); i++) {
            Label scoreLabel = new Label((i + 1) + ". " + scores.get(i));
            scoreLabel.setTextFill(Color.WHITE);
            scoreList.getChildren().add(scoreLabel);
        }

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> showMainMenu());

        layout.getChildren().addAll(title, scoreList, backButton);

        Scene scene = new Scene(layout);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
