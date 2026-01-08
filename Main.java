// Minimalist 2D "Car Dodger" in a single JavaFX class
// Specs:
// - Window: 600x800
// - Player: Stylized Civic EJ3 sprite at bottom, moves left/right via arrow keys
// - Enemies: Red rectangles spawn at top and fall down
// - Game loop: AnimationTimer for smooth updates
// - Collision: If player intersects an enemy -> stop and display "Game Over"
// - Simple, commented, and ready to run

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Text;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Main extends Application {
    // Window size
    private static final int WIDTH = 600;
    private static final int HEIGHT = 800;

    // Player properties
    private static final double PLAYER_WIDTH = 50;
    private static final double PLAYER_HEIGHT = 90;
    private static final double PLAYER_SPEED = 320; // pixels per second

    // Enemy properties
    private static final double ENEMY_MIN_WIDTH = 40;
    private static final double ENEMY_MAX_WIDTH = 100;
    private static final double ENEMY_HEIGHT = 60;
    private static final double ENEMY_SPEED_BASE = 180; // pixels per second
    private static final double ENEMY_SPEED_PER_POINT = 6; // speed gain per score point
    private static final double SPAWN_INTERVAL = 0.9; // seconds between spawns

    private Pane root;                  // Root container
    private Group player;               // Player car sprite
    private final List<Rectangle> enemies = new ArrayList<>();
    private final Random rng = new Random();

    // UI
    private Text scoreText;
    private Text speedText;
    private Text overText;
    private Text promptText;
    private int score = 0;

    // Input state
    private boolean leftPressed = false;
    private boolean rightPressed = false;

    // Game state
    private boolean gameOver = false;
    private AnimationTimer timer;
    private long lastTimeNs = 0L;       // For delta time computation
    private double timeSinceSpawn = 0.0;
    private double playerX;
    private double playerY;
    private double enemySpeed;

    @Override
    public void start(Stage stage) {
        // Root pane (simple, fast for manual layout)
        root = new Pane();
        root.setPrefSize(WIDTH, HEIGHT);

        // Optional background color for contrast
        root.setStyle("-fx-background-color: #20252b;");

        // Create player centered at bottom
        player = createPlayerCar();
        playerX = (WIDTH - PLAYER_WIDTH) / 2.0;
        playerY = HEIGHT - PLAYER_HEIGHT - 20; // 20px bottom padding
        player.setLayoutX(playerX);
        player.setLayoutY(playerY);
        root.getChildren().add(player);

        // Score display
        scoreText = new Text("Score: 0");
        scoreText.setFill(Color.WHITE);
        scoreText.setFont(Font.font("Arial", 24));
        scoreText.setX(16);
        scoreText.setY(32);
        root.getChildren().add(scoreText);

        // Enemy speed display
        speedText = new Text();
        speedText.setFill(Color.LIGHTGRAY);
        speedText.setFont(Font.font("Arial", 18));
        speedText.setX(16);
        speedText.setY(56);
        root.getChildren().add(speedText);

        enemySpeed = ENEMY_SPEED_BASE;
        updateSpeedText();

        // Scene & stage setup
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        stage.setTitle("Car Dodger");
        stage.setScene(scene);
        stage.show();

        // Keyboard input handlers: update boolean state
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.LEFT) leftPressed = true;
            if (e.getCode() == KeyCode.RIGHT) rightPressed = true;
            if (gameOver && e.getCode() == KeyCode.ENTER) resetGame();
        });
        scene.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.LEFT) leftPressed = false;
            if (e.getCode() == KeyCode.RIGHT) rightPressed = false;
        });

        // Main game loop using AnimationTimer
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTimeNs == 0L) { // First frame: initialize time base
                    lastTimeNs = now;
                    return;
                }
                double dt = (now - lastTimeNs) / 1_000_000_000.0; // seconds
                lastTimeNs = now;

                if (!gameOver) {
                    update(dt);
                }
            }
        };
        timer.start();
    }

    // Per-frame update: move player, spawn & move enemies, collision check
    private void update(double dt) {
        // Player horizontal movement (only left/right)
        double vx = 0.0;
        if (leftPressed && !rightPressed) vx = -PLAYER_SPEED;
        else if (rightPressed && !leftPressed) vx = PLAYER_SPEED;

        playerX = clamp(playerX + vx * dt, 0, WIDTH - PLAYER_WIDTH);
        player.setLayoutX(playerX);

        // Enemy spawning
        timeSinceSpawn += dt;
        if (timeSinceSpawn >= SPAWN_INTERVAL) {
            spawnEnemy();
            timeSinceSpawn = 0.0;
        }

        // Move enemies and check collisions
        Iterator<Rectangle> it = enemies.iterator();
        while (it.hasNext()) {
            Rectangle enemy = it.next();
            enemy.setY(enemy.getY() + enemySpeed * dt);

            // Collision: simple bounding-box intersection
            if (player.getBoundsInParent().intersects(enemy.getBoundsInParent())) {
                endGame();
                return; // Stop further updates this frame
            }

            // Remove enemies that left the screen
            if (enemy.getY() > HEIGHT) {
                root.getChildren().remove(enemy);
                it.remove();
                score += 1;
                scoreText.setText("Score: " + score);
                enemySpeed = ENEMY_SPEED_BASE + score * ENEMY_SPEED_PER_POINT;
                updateSpeedText();
            }
        }
    }

    // Spawn a single red enemy at a random X at the top
    private void spawnEnemy() {
        double w = ENEMY_MIN_WIDTH + rng.nextDouble() * (ENEMY_MAX_WIDTH - ENEMY_MIN_WIDTH);
        double x = rng.nextDouble() * (WIDTH - w);
        Rectangle enemy = new Rectangle(w, ENEMY_HEIGHT);
        enemy.setFill(Color.CRIMSON);
        enemy.setArcWidth(8);
        enemy.setArcHeight(8);
        enemy.setX(x);
        enemy.setY(-ENEMY_HEIGHT); // start just above the visible area
        enemies.add(enemy);
        root.getChildren().add(enemy);
    }

    // Handle end of game: stop timer and show "Game Over"
    private void endGame() {
        gameOver = true;
        timer.stop();

        overText = new Text("Game Over");
        overText.setFill(Color.WHITE);
        overText.setFont(Font.font("Arial", 48));
        root.getChildren().add(overText);
        overText.setX((WIDTH - overText.getLayoutBounds().getWidth()) / 2.0);
        overText.setY(HEIGHT / 2.0 - 20);

        promptText = new Text("Press ENTER to play again");
        promptText.setFill(Color.LIGHTGRAY);
        promptText.setFont(Font.font("Arial", 24));
        root.getChildren().add(promptText);
        promptText.setX((WIDTH - promptText.getLayoutBounds().getWidth()) / 2.0);
        promptText.setY(HEIGHT / 2.0 + 24);
    }

    // Reset all state for a new round
    private void resetGame() {
        // Remove enemies and overlays
        for (Rectangle enemy : enemies) {
            root.getChildren().remove(enemy);
        }
        enemies.clear();
        if (overText != null) root.getChildren().remove(overText);
        if (promptText != null) root.getChildren().remove(promptText);

        // Reset player position and state
        playerX = (WIDTH - PLAYER_WIDTH) / 2.0;
        playerY = HEIGHT - PLAYER_HEIGHT - 20;
        player.setLayoutX(playerX);
        player.setLayoutY(playerY);
        leftPressed = false;
        rightPressed = false;

        // Reset timing and score
        lastTimeNs = 0L;
        timeSinceSpawn = 0.0;
        score = 0;
        scoreText.setText("Score: 0");
        enemySpeed = ENEMY_SPEED_BASE;
        updateSpeedText();

        gameOver = false;
        timer.start();
    }

    // Utility: clamp value to [min, max]
    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private void updateSpeedText() {
        speedText.setText(String.format("Vitesse ennemis: %.0f px/s", enemySpeed));
    }

    // Build a stylized Honda Civic EJ3-like top-down sprite using simple vector shapes.
    private Group createPlayerCar() {
        Group car = new Group();

        // Palette for quick tweaks
        Color paint = Color.web("#1d3f8f");      // body
        Color paintHighlight = Color.web("#2f63d1");
        Color glass = Color.web("#9fc5ff");      // windows
        Color trim = Color.web("#1a1b21");       // bumpers/side skirts
        Color lightFront = Color.web("#ffd16a");
        Color lightRear = Color.web("#ff6a6a");
        Color wheel = Color.web("#0d0d10");
        Color rim = Color.web("#cfd3db");

        double w = PLAYER_WIDTH;
        double h = PLAYER_HEIGHT;

        // Main body shell
        Rectangle body = new Rectangle(w, h * 0.62);
        body.setFill(paint);
        body.setArcWidth(14);
        body.setArcHeight(14);
        body.setY(h * 0.34);

        // Hood & trunk panels
        Rectangle hood = new Rectangle(w * 0.9, h * 0.18);
        hood.setFill(paintHighlight);
        hood.setArcWidth(10);
        hood.setArcHeight(10);
        hood.setX(w * 0.05);
        hood.setY(h * 0.16);

        Rectangle trunk = new Rectangle(w * 0.9, h * 0.15);
        trunk.setFill(paintHighlight);
        trunk.setArcWidth(8);
        trunk.setArcHeight(8);
        trunk.setX(w * 0.05);
        trunk.setY(h * 0.72);

        // Roof line
        Polygon roof = new Polygon(
            w * 0.2, h * 0.38,
            w * 0.35, h * 0.18,
            w * 0.65, h * 0.18,
            w * 0.8, h * 0.38
        );
        roof.setFill(paintHighlight);

        // Windshield + windows block
        Polygon glassBlock = new Polygon(
            w * 0.24, h * 0.40,
            w * 0.36, h * 0.24,
            w * 0.64, h * 0.24,
            w * 0.76, h * 0.40,
            w * 0.76, h * 0.60,
            w * 0.24, h * 0.60
        );
        glassBlock.setFill(glass);

        // Side skirt / bumpers strip
        Rectangle skirt = new Rectangle(w, h * 0.1);
        skirt.setFill(trim);
        skirt.setY(h * 0.76);

        // Lights
        Rectangle frontLightL = new Rectangle(w * 0.18, h * 0.06);
        frontLightL.setFill(lightFront);
        frontLightL.setArcWidth(4);
        frontLightL.setArcHeight(4);
        frontLightL.setX(w * 0.12);
        frontLightL.setY(h * 0.12);

        Rectangle frontLightR = new Rectangle(w * 0.18, h * 0.06);
        frontLightR.setFill(lightFront);
        frontLightR.setArcWidth(4);
        frontLightR.setArcHeight(4);
        frontLightR.setX(w * 0.70);
        frontLightR.setY(h * 0.12);

        Rectangle rearLightL = new Rectangle(w * 0.18, h * 0.05);
        rearLightL.setFill(lightRear);
        rearLightL.setArcWidth(3);
        rearLightL.setArcHeight(3);
        rearLightL.setX(w * 0.12);
        rearLightL.setY(h * 0.85);

        Rectangle rearLightR = new Rectangle(w * 0.18, h * 0.05);
        rearLightR.setFill(lightRear);
        rearLightR.setArcWidth(3);
        rearLightR.setArcHeight(3);
        rearLightR.setX(w * 0.70);
        rearLightR.setY(h * 0.85);

        // Wheels with simple rim
        double wheelRadius = h * 0.11;
        Circle frontWheel = new Circle(w * 0.22, h * 0.90, wheelRadius, wheel);
        Circle frontRim = new Circle(w * 0.22, h * 0.90, wheelRadius * 0.55, rim);
        Circle rearWheel = new Circle(w * 0.78, h * 0.90, wheelRadius, wheel);
        Circle rearRim = new Circle(w * 0.78, h * 0.90, wheelRadius * 0.55, rim);

        // Simple shadow to anchor the car visually
        Circle shadow = new Circle(w * 0.5, h * 0.90, w * 0.28, Color.rgb(0, 0, 0, 0.12));

        car.getChildren().addAll(
            shadow,
            body,
            hood,
            trunk,
            roof,
            glassBlock,
            skirt,
            frontLightL, frontLightR,
            rearLightL, rearLightR,
            frontWheel, frontRim,
            rearWheel, rearRim
        );
        return car;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
