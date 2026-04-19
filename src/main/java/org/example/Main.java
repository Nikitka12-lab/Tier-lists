package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main extends Application {
    @Override
    public void start(Stage stage) {
        FileUploadController controller = new FileUploadController(stage);

        Button openBtn = new Button("Выбрать файл");
        openBtn.setOnAction(e -> controller.handleFileOpen());

        Button clearBtn = new Button("Очистить");
        clearBtn.setOnAction(e -> controller.handleClear());

        Label statusLabel = controller.getStatusLabel();
        TextArea contentArea = controller.getContentArea();

        HBox buttons = new HBox(8, openBtn, clearBtn);
        VBox root = new VBox(10, buttons, statusLabel, contentArea);
        root.setPadding(new Insets(16));
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        Scene scene = new Scene(root, 700, 500);
        stage.setScene(scene);
        stage.setTitle("Загрузка файла — JavaFX + JDK 25");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}