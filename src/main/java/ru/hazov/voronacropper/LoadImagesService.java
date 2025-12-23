package ru.hazov.voronacropper;

import javafx.concurrent.Service;
import javafx.concurrent.Task;
import javafx.scene.image.Image;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LoadImagesService extends Service<List<Image>> {
    private final File folder;

    public LoadImagesService(File folder) {
        this.folder = folder;
    }

    @Override
    protected Task<List<Image>> createTask() {
        return new Task<>() {
            @Override
            protected List<Image> call() throws Exception {
                return loadImagesFromDirectory(folder);
            }
        };
    }

    // Новый приватный метод для загрузки изображений
    private List<Image> loadImagesFromDirectory(File directory) {
        List<Image> cachedImages = new ArrayList<>();
        for (File file : Objects.requireNonNull(directory.listFiles())) {
            if (isValidImageFile(file)) {
                try {
                    Image image = new Image(file.toURI().toURL().toExternalForm());
                    cachedImages.add(image);
                } catch (Exception e){

                }
            }
        }
        return cachedImages;
    }

    // Проверка файла на валидность (JPEG/PNG)
    private boolean isValidImageFile(File file) {
        return file.isFile() &&
                (file.getName().toLowerCase().endsWith(".jpg") ||
                        file.getName().toLowerCase().endsWith(".jpeg") ||
                        file.getName().toLowerCase().endsWith(".png"));
    }
}
