package ru.hazov.voronacropper;

import java.io.File;
import java.net.URL;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ru.hazov.voronacropper.components.CropFrame;
import ru.hazov.voronacropper.components.CropSettings;

public class HelloController implements Initializable {
    @FXML
    public StackPane stackPane;
    @FXML
    public CropFrame cropFrame;
    @FXML
    private Button selectFolderButton;
    @FXML
    private TextField widthInput;
    @FXML
    private TextField heightInput;
    @FXML
    private ImageView imageViewer;
    @FXML
    private VBox rootElem;

    private ImageCache imageCache;
    private ObservableList<String> markedPhotos = FXCollections.observableArrayList(); // Список отмеченных изображений
    private double frameWidth, frameHeight; // Размеры рамки кадрирования

    private ScheduledExecutorService executorService; // Сервис планирования заданий
    private Set<KeyCode> activeKeys = new HashSet<>(); // Набор активных клавиш

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        rootElem.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyboardEvents);
        rootElem.addEventFilter(KeyEvent.KEY_RELEASED, this::handleKeyboardEventsRelease);

        cropFrame.setImageView(imageViewer);
        cropFrame.setStackPane(stackPane);
        setupListeners();

        // Запускаем службу выполнения периодических задач
        executorService = Executors.newSingleThreadScheduledExecutor();
        scheduleMovements(); // Запланируем повторение движений
    }

    private void setupListeners() {
        widthInput.textProperty().addListener((observable, oldValue, newValue) -> updateFrameSize(new CropSettings()));
        heightInput.textProperty().addListener((observable, oldValue, newValue) -> updateFrameSize(new CropSettings()));
    }

    private void updateFrameSize(CropSettings cropSettings) {
        try {
            frameWidth = Double.parseDouble(widthInput.getText());
            frameHeight = Double.parseDouble(heightInput.getText());
            cropFrame.initFrame(cropSettings, frameWidth, frameHeight);
        } catch (NumberFormatException ignored) {}
    }

    @FXML
    private void selectFolder(ActionEvent event) {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Выберите папку с изображениями");
        File selectedDirectory = chooser.showDialog(selectFolderButton.getScene().getWindow());

        if (selectedDirectory != null && selectedDirectory.isDirectory()) {
            LoadImagesService service = new LoadImagesService(selectedDirectory);
            Task<List<Image>> task = service.createTask();

            // Индикатор прогресса
            ProgressIndicator progressIndicator = new ProgressIndicator();
            progressIndicator.setProgress(-1); // неопределённый прогресс

            // Окно с индикатором
            Stage loadingStage = new Stage();
            loadingStage.initModality(Modality.APPLICATION_MODAL);
            loadingStage.setResizable(false);
            loadingStage.setTitle("Загрузка...");
            loadingStage.setScene(new Scene(new Group(progressIndicator)));
            loadingStage.show();

            // Начинаем загрузку
            service.start();

            // Обновляем интерфейс после завершения загрузки
            service.setOnSucceeded(e -> {
                List<Image> loadedImages = service.getValue();
                imageCache = new ImageCache(loadedImages);
                if (imageCache.size() > 0) {
                    showFirstImage();
                }
                loadingStage.close(); // Закрываем окно прогрессии
            });
        }
    }

    // Показать первую картинку
    public void showFirstImage() {
        imageViewer.setImage(imageCache.getCurrentImage());
    }

    @FXML
    private void markCurrent(ActionEvent event) {
    }

    @FXML
    public void nextImage() {
        saveImage();
        Image nextImage = imageCache.getNextImage();
        imageViewer.setImage(nextImage);
        updateFrameSize(imageCache.savedSettings.get(nextImage));
    }

    @FXML
    public void previousImage() {
        saveImage();
        Image previousImage = imageCache.getPreviousImage();
        imageViewer.setImage(previousImage);
        updateFrameSize(imageCache.savedSettings.get(previousImage));
    }

    @FXML
    private void finishProcessing() {
    }

    private void saveImage(){
        CropSettings cropSettings = cropFrame.getCropSettings();
        imageCache.savedSettings.put(cropFrame.getImage(), cropSettings);
    }

    // Периодически выполняемый метод для перемещения рамки
    private Runnable movementRunner = () -> {
        synchronized(activeKeys) {
            if (activeKeys.contains(KeyCode.UP)) {
                cropFrame.moveFrame(0, -15);
            }
            if (activeKeys.contains(KeyCode.DOWN)) {
                cropFrame.moveFrame(0, 15);
            }
            if (activeKeys.contains(KeyCode.LEFT)) {
                cropFrame.moveFrame(-15, 0);
            }
            if (activeKeys.contains(KeyCode.RIGHT)) {
                cropFrame.moveFrame(15, 0);
            }
        }
    };

    // Плановое выполнение перемещения
    private void scheduleMovements() {
        executorService.scheduleAtFixedRate(movementRunner, 0, 50, TimeUnit.MILLISECONDS);
    }

    // Обработчик событий клавиатуры (при нажатии)
    private void handleKeyboardEvents(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        activeKeys.add(keyCode); // Добавляем клавишу в активный набор

        // Обрабатываем специальные клавиши
        switch (keyCode) {
            case ESCAPE:
                onEscapeKey(); // Вызов метода для обработки Escape
                break;
            case BACK_SPACE:
                onBackSpaceKey(); // Вызов метода для обработки Backspace
                break;
            case ENTER:
                onEnterKey(); // Вызов метода для обработки Enter
                break;
            default:
                break;
        }

        event.consume();
    }

    // Обработчик отпускания клавиш
    private void handleKeyboardEventsRelease(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        activeKeys.remove(keyCode); // Удаляем клавишу из активного набора
        event.consume();
    }

    // Методы для управления передвижением рамки
    @FXML
    private void moveRight() {
        cropFrame.moveFrame(15, 0);
    }

    @FXML
    private void moveLeft() {
        cropFrame.moveFrame(-15, 0);
    }

    @FXML
    private void moveUp() {
        cropFrame.moveFrame(0, -15);
    }

    @FXML
    private void moveDown() {
        cropFrame.moveFrame(0, 15);
    }

    // Специфические обработчики клавиш
    private void onEscapeKey() {
        // Логика при нажатии Escape
    }

    private void onBackSpaceKey() {
        previousImage(); // Переход на предыдущее изображение
    }

    private void onEnterKey() {
        if (cropFrame.isCropMode()) {
            cropFrame.disableCropMode(); // Деактивируем режим кадрирования
        } else {
            nextImage(); // Переходим к следующему изображению
        }
    }
}