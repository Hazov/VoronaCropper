package ru.hazov.voronacropper;

import javafx.scene.image.Image;
import ru.hazov.voronacropper.components.CropSettings;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ImageCache {
    private final List<Image> cachedImages;
    private int currentIndex = 0;
    public Map<Image, CropSettings> savedSettings = new HashMap<>();

    public ImageCache(List<Image> images) {
        this.cachedImages = images;
    }

    public Image getNextImage() {
        if (currentIndex < cachedImages.size() - 1) {
            currentIndex++;
        }
        return cachedImages.get(currentIndex);
    }

    public Image getPreviousImage() {
        if (currentIndex > 0) {
            currentIndex--;
        }
        return cachedImages.get(currentIndex);
    }

    public Image getCurrentImage() {
        return cachedImages.get(currentIndex);
    }

    public int size() {
        return cachedImages.size();
    }
}