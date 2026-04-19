package org.example;

import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

public class FileUploadController {

    private final Stage stage;
    private final Label statusLabel = new Label("Файл не выбран");
    private final TextArea contentArea = new TextArea();

    private static final String UPLOAD_DIR = "storage/uploads";

    public FileUploadController(Stage stage) {
        this.stage = stage;
        contentArea.setEditable(false);
        contentArea.setPromptText("Содержимое файла появится здесь...");
    }

    public void handleFileOpen() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выбрать файл для загрузки");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt", "*.csv", "*.json", "*.xml"),
                new FileChooser.ExtensionFilter("Все файлы", "*.*")
        );

        File selectedFile = fileChooser.showOpenDialog(stage);
        if (selectedFile == null) return;

        statusLabel.setText("Копирование: " + selectedFile.getName() + "...");
        contentArea.clear();

        Task<UploadResult> task = new Task<>() {
            @Override
            protected UploadResult call() throws Exception {
                return copyFileToUploadDir(selectedFile);
            }
        };

        task.setOnSucceeded(e -> {
            UploadResult result = task.getValue();
            contentArea.setText("""
                            Файл успешно загружен!
                            
                            Оригинальное имя : %s
                            Новое имя        : %s
                            Относительный путь: %s
                            """.formatted(
                            result.originalName(),
                            result.hashedName(),
                            result.relativePath()
                    )
            );
            statusLabel.setText("Загружен: " + result.hashedName());
        });

        task.setOnFailed(e -> {
            statusLabel.setText("Ошибка: " + task.getException().getMessage());
            contentArea.setText("Не удалось скопировать файл:\n" + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private UploadResult copyFileToUploadDir(File sourceFile) throws IOException, NoSuchAlgorithmException {
        Path projectRoot = Path.of(System.getProperty("user.dir"));
        Path uploadDir = projectRoot.resolve(UPLOAD_DIR);
        Files.createDirectories(uploadDir);

        String hashedName = generateHashedName(sourceFile.getName());
        Path destination = uploadDir.resolve(hashedName);
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

        String relativePath = projectRoot.relativize(destination).toString();
        return new UploadResult(sourceFile.getName(), hashedName, relativePath);
    }

    private String generateHashedName(String originalName) throws NoSuchAlgorithmException {
        // Берём расширение оригинального файла
        int dotIndex = originalName.lastIndexOf('.');
        String extension = dotIndex != -1 ? originalName.substring(dotIndex) : "";
        String nameWithoutExt = dotIndex != -1 ? originalName.substring(0, dotIndex) : originalName;

        // Входные данные для хэша: таймстамп + оригинальное имя
        long timestamp = Instant.now().toEpochMilli();
        String input = timestamp + "_" + nameWithoutExt;

        // SHA-256, берём первые 12 символов
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(input.getBytes());

        StringBuilder hex = new StringBuilder();
        for (byte b : hashBytes) {
            hex.append("%02x".formatted(b));
        }

        return hex.substring(0, 12) + extension;
    }

    public void handleClear() {
        contentArea.clear();
        statusLabel.setText("Файл не выбран");
    }

    public Label getStatusLabel() {
        return statusLabel;
    }

    public TextArea getContentArea() {
        return contentArea;
    }

    // Record для возврата результата
    record UploadResult(String originalName, String hashedName, String relativePath) {
    }

}