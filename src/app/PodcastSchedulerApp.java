package app;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class PodcastSchedulerApp extends Application {
    private EpisodeRepository repository = new EpisodeRepository();
    private ObservableList<Episode> episodeList;
    private ListView<Episode> listView;

    @Override
    public void start(Stage primaryStage) {
        try {
            repository.loadFromFile();
            episodeList = FXCollections.observableArrayList(repository.getEpisodes());
            listView = new ListView<>(episodeList);
        } catch (EpisodePersistenceException e) {
            showAlert("Error", "Failed to load episodes: " + e.getMessage());
            episodeList = FXCollections.observableArrayList();
            listView = new ListView<>(episodeList);
        }

        // Controls
        TextField titleField = new TextField();
        titleField.setPromptText("Episode Title");

        TextField durationField = new TextField();
        durationField.setPromptText("Duration (minutes)");

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Regular", "Bonus");
        typeCombo.setValue("Regular");

        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());

        TextField timeField = new TextField();
        timeField.setPromptText("Time (HH:mm)");
        timeField.setText("10:00");

        Button createButton = new Button("Create & Schedule Episode");
        createButton.setOnAction(e -> createEpisode(titleField, durationField, typeCombo, datePicker, timeField));

        Button publishButton = new Button("Publish Selected Episode");
        publishButton.setOnAction(e -> publishSelectedEpisode());

        Button saveButton = new Button("Save Episodes");
        saveButton.setOnAction(e -> saveEpisodes());

        // Layout
        HBox inputBox = new HBox(10, new Label("Title:"), titleField, new Label("Duration:"), durationField,
                new Label("Type:"), typeCombo, new Label("Date:"), datePicker, new Label("Time:"), timeField);
        inputBox.setPadding(new Insets(10));

        HBox buttonBox = new HBox(10, createButton, publishButton, saveButton);
        buttonBox.setPadding(new Insets(10));

        VBox root = new VBox(10, inputBox, buttonBox, listView);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Podcast Episode Scheduler");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void createEpisode(TextField titleField, TextField durationField, ComboBox<String> typeCombo,
                               DatePicker datePicker, TextField timeField) {
        try {
            String title = titleField.getText().trim();
            if (title.isEmpty()) throw new IllegalArgumentException("Title cannot be empty");

            int duration = Integer.parseInt(durationField.getText().trim());
            if (duration <= 0) throw new IllegalArgumentException("Duration must be positive");

            String type = typeCombo.getValue();
            LocalDate date = datePicker.getValue();
            if (date == null) throw new IllegalArgumentException("Date must be selected");

            LocalTime time = LocalTime.parse(timeField.getText().trim());
            LocalDateTime dateTime = LocalDateTime.of(date, time);

            Episode episode = repository.createEpisode(type, title, duration);
            repository.scheduleEpisode(episode, dateTime);

            // Clear fields
            titleField.clear();
            durationField.clear();
            timeField.setText("10:00");

        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid duration: must be a number");
        } catch (DateTimeParseException e) {
            showAlert("Error", "Invalid time format: use HH:mm");
        } catch (ScheduleConflictException e) {
            showAlert("Error", e.getMessage());
        } catch (IllegalArgumentException e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void publishSelectedEpisode() {
        Episode selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an episode to publish");
            return;
        }
        selected.publish(LocalDateTime.now());
        listView.refresh();
    }

    private void saveEpisodes() {
        try {
            repository.saveToFile();
            showAlert("Success", "Episodes saved successfully");
        } catch (EpisodePersistenceException e) {
            showAlert("Error", "Failed to save episodes: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}