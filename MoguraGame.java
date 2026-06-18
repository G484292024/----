/*
G484292024 鵜養まひる
1.モグラ叩きゲーム
2.モグラの画像が出てきたらそのボタンをタップ
3.GUI部品はButton、Label、GridPane、VBoxの4種類使用しています。
Buttonは合計10個で、内9個はモグラを叩くためのボタン、内1個はゲームの開始と再挑戦用のボタンとして使用しています。
Labelは3個使用していて、スコア、ハイスコア、残り時間の表示に用いています。
また、GridPaneを用いてモグラ用ボタンを3×3に配置して、VBoxを用いて画面全体を縦方向に整列させています。
4.画像はモグラの写真と穴の写真の二つを使用しました。
*/

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.geometry.*;
import javafx.animation.*;
import javafx.util.Duration;

import java.util.Random;


public class MoguraGame extends Application {

    Button[] buttons = new Button[9];
    Button startButton = new Button("START");

    Label scoreLabel = new Label("Score: 0");
    Label timeLabel  = new Label("Time: 30");
    Label highScoreLabel = new Label("High Score: 0");


    int score = 0;
    int timeLeft = 30;
    int highScore = 0;

    int currentIndex = -1;

    long moguraStartTime;

    Image moguraImage;
    Image holeImage;

    Random rand = new Random();

    Timeline moguraTimeline;
    Timeline timer;

    @Override
    public void start(Stage stage) {

        moguraImage = new Image(getClass().getResourceAsStream("./mogura.png"));
        holeImage   = new Image(getClass().getResourceAsStream("./istockphoto-1291235553-2048x2048.jpg"));

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);

        for (int i = 0; i < 9; i++) {
            Button btn = new Button();

            ImageView iv = new ImageView(holeImage);
            iv.setFitWidth(80);
            iv.setFitHeight(80);
            btn.setGraphic(iv);

            int index = i;

            btn.setOnAction(e -> {
                if (index == currentIndex) {
                    long clickTime = System.nanoTime();
                    double diffSec =
                        (clickTime - moguraStartTime) / 1000000000.0;

                    int add;
                    if (diffSec <= 1) add = 100;
                    else if (diffSec <= 2) add = 50;
                    else if (diffSec <= 3) add = 25;
                    else if (diffSec <= 4) add = 10;
                    else if (diffSec <= 5) add = 5;
                    else add = 1;

                    score += add;
                    scoreLabel.setText("Score: " + score);
                } else {
                    timeLeft -= 5;
                    if (timeLeft < 0) timeLeft = 0;
                    timeLabel.setText("Time: " + timeLeft);
                }
            });

            buttons[i] = btn;
            grid.add(btn, i % 3, i / 3);
        }

        startButton.setOnAction(e -> startGame());

        score = 0;
        scoreLabel.setText("Score: 0");

        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(highScoreLabel,scoreLabel, timeLabel, grid, startButton);

        Scene scene = new Scene(root, 400, 500);
        stage.setTitle("もぐら叩きゲーム");
        stage.setScene(scene);
        stage.show();
    }

    void startGame() {
        score = 0;
        timeLeft = 30;
        scoreLabel.setText("Score: 0");
        timeLabel.setText("Time: 30");

        startButton.setVisible(false);

        moguraTimeline = new Timeline(
            new KeyFrame(Duration.seconds(0.7), e -> showMogura())
        );
        moguraTimeline.setCycleCount(Timeline.INDEFINITE);
        moguraTimeline.play();

        timer = new Timeline(
            new KeyFrame(Duration.seconds(1), e -> {
                timeLeft--;
                timeLabel.setText("Time: " + timeLeft);

                if (timeLeft <= 0) {
                    endGame();
                }
            })
        );
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    void endGame() {
        moguraTimeline.stop();
        timer.stop();
        clearMogura();

        if (score > highScore) {
            highScore = score;
            highScoreLabel.setText("High Score: " + highScore);
        }

        timeLabel.setText("FINISH!!  Score: " + score);

        startButton.setText("もう一度");
        startButton.setVisible(true);
    }

    void showMogura() {
        clearMogura();

        currentIndex = rand.nextInt(9);

        moguraStartTime = System.nanoTime();

        ImageView iv = new ImageView(moguraImage);
        iv.setFitWidth(80);
        iv.setFitHeight(80);
        buttons[currentIndex].setGraphic(iv);
    }

    void clearMogura() {
        if (currentIndex != -1) {
            ImageView iv = new ImageView(holeImage);
            iv.setFitWidth(80);
            iv.setFitHeight(80);
            buttons[currentIndex].setGraphic(iv);
        }
        currentIndex = -1;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
