package org.example.breakreminder;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class HelloApplication extends Application {

    private static final int REMINDER_INTERVAL_SECONDS = 30 * 60;

    private TrayIcon trayIcon;
    private int secondsRemaining;
    private Timeline countdownTimeline;
    private Label countdownLabel;
    private Stage countdownStage;

    @Override
    public void start(Stage stage) {
        Platform.setImplicitExit(false);
        setupSystemTray();
        showCountdownWindow();
        startCountdown();
    }

    private void setupSystemTray() {
        if (!SystemTray.isSupported()) {
            return;
        }

        SystemTray tray = SystemTray.getSystemTray();
        Image icon = Toolkit.getDefaultToolkit().createImage(
                getClass().getResource("/org/example/breakreminder/icon.png"));

        PopupMenu popup = new PopupMenu();

        MenuItem showItem = new MenuItem("Show Reminder Now");
        showItem.addActionListener(e -> Platform.runLater(this::showReminderPopup));

        MenuItem toggleItem = new MenuItem("Show/Hide Timer");
        toggleItem.addActionListener(e -> Platform.runLater(this::toggleCountdownWindow));

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> exitApplication());

        popup.add(showItem);
        popup.add(toggleItem);
        popup.addSeparator();
        popup.add(exitItem);

        trayIcon = new TrayIcon(icon, "Break Reminder", popup);
        trayIcon.setImageAutoSize(true);
        trayIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Platform.runLater(() -> toggleCountdownWindow());
                }
            }
        });

        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
            System.err.println("Could not add tray icon: " + e.getMessage());
        }
    }

    private void showCountdownWindow() {
        countdownStage = new Stage();
        countdownStage.initStyle(StageStyle.UTILITY);
        countdownStage.setTitle("Break Reminder");
        countdownStage.setAlwaysOnTop(true);

        Label titleLabel = new Label("Next break in:");
        titleLabel.setFont(Font.font("System", 12));

        countdownLabel = new Label(formatTime(REMINDER_INTERVAL_SECONDS));
        countdownLabel.setFont(Font.font("Consolas", 32));

        VBox layout = new VBox(5, titleLabel, countdownLabel);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(10));
        layout.setStyle("-fx-background-color: #2b2b2b;");
        titleLabel.setStyle("-fx-text-fill: #aaaaaa;");
        countdownLabel.setStyle("-fx-text-fill: #4CAF50;");

        Scene scene = new Scene(layout, 180, 80);
        countdownStage.setScene(scene);
        countdownStage.setResizable(false);

        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        countdownStage.setX(screenBounds.getMaxX() - 200);
        countdownStage.setY(screenBounds.getMaxY() - 120);

        countdownStage.show();
    }

    private void toggleCountdownWindow() {
        if (countdownStage.isShowing()) {
            countdownStage.hide();
        } else {
            countdownStage.show();
        }
    }

    private void startCountdown() {
        secondsRemaining = REMINDER_INTERVAL_SECONDS;

        countdownTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsRemaining--;
            countdownLabel.setText(formatTime(secondsRemaining));

            if (secondsRemaining <= 0) {
                showReminderPopup();
                secondsRemaining = REMINDER_INTERVAL_SECONDS;
            }
        }));
        countdownTimeline.setCycleCount(Animation.INDEFINITE);
        countdownTimeline.play();
    }

    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void showReminderPopup() {
        Stage popup = new Stage();
        popup.initStyle(StageStyle.UTILITY);
        popup.setTitle("Break Reminder");
        popup.setAlwaysOnTop(true);

        Label titleLabel = new Label("\u23F0 Time for a Break!");
        titleLabel.setFont(Font.font("System", 24));

        Label messageLabel = new Label(
                "You've been working for 30 minutes.\n" +
                "Stand up, stretch, and rest your eyes.");
        messageLabel.setFont(Font.font("System", 14));
        messageLabel.setWrapText(true);

        Button dismissButton = new Button("Got it, thanks!");
        dismissButton.setOnAction(e -> popup.close());
        dismissButton.setStyle("-fx-font-size: 14px; -fx-padding: 8 20 8 20;");

        VBox layout = new VBox(20, titleLabel, messageLabel, dismissButton);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));

        Scene scene = new Scene(layout, 400, 250);
        popup.setScene(scene);
        popup.show();

        if (trayIcon != null) {
            trayIcon.displayMessage("Break Reminder",
                    "Time to take a break from the screen!",
                    TrayIcon.MessageType.INFO);
        }
    }

    private void exitApplication() {
        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }
        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
        }
        Platform.exit();
        System.exit(0);
    }

    @Override
    public void stop() {
        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }
    }
}
