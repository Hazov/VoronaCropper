package ru.hazov.voronacropper.components;

import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;

public class CropResizer {
    private final CropFrame frame;
    private boolean resizing = false;
    private double startX, startY;
    private ResizeDirection direction;

    public void handleMouseExit() {
        direction = ResizeDirection.NONE;
    }

    // Константы для направления изменения размеров
    private enum ResizeDirection {
        NONE, TOP, BOTTOM, LEFT, RIGHT, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
    }

    public CropResizer(CropFrame frame) {
        this.frame = frame;
    }

    public void checkCursorChange(double mouseX, double mouseY) {
        double canvasW = frame.getWidth();
        double canvasH = frame.getHeight();

        double centerX = canvasW / 2 + frame.xOffset;
        double centerY = canvasH / 2 + frame.yOffset;

        double left = Math.max(centerX - frame.cropWidth / 2, 0);
        double top = Math.max(centerY - frame.cropHeight / 2, 0);
        double right = Math.min(left + frame.cropWidth, canvasW);
        double bottom = Math.min(top + frame.cropHeight, canvasH);

        // Проверяем положение мыши относительно границ рамки
        if (Math.abs(mouseX - left) < 10) {  // Внутри левой границы
            if (Math.abs(mouseY - top) < 10) {
                direction = ResizeDirection.TOP_LEFT;
                frame.setCursor(Cursor.NW_RESIZE);
            } else if (Math.abs(mouseY - bottom) < 10) {
                direction = ResizeDirection.BOTTOM_LEFT;
                frame.setCursor(Cursor.SW_RESIZE);
            } else {
                direction = ResizeDirection.LEFT;
                frame.setCursor(Cursor.W_RESIZE);
            }
        } else if (Math.abs(mouseX - right) < 10) {  // Внутри правой границы
            if (Math.abs(mouseY - top) < 10) {
                direction = ResizeDirection.TOP_RIGHT;
                frame.setCursor(Cursor.NE_RESIZE);
            } else if (Math.abs(mouseY - bottom) < 10) {
                direction = ResizeDirection.BOTTOM_RIGHT;
                frame.setCursor(Cursor.SE_RESIZE);
            } else {
                direction = ResizeDirection.RIGHT;
                frame.setCursor(Cursor.E_RESIZE);
            }
        } else if (Math.abs(mouseY - top) < 10) {  // Внутри верхней границы
            direction = ResizeDirection.TOP;
            frame.setCursor(Cursor.N_RESIZE);
        } else if (Math.abs(mouseY - bottom) < 10) {  // Внутри нижней границы
            direction = ResizeDirection.BOTTOM;
            frame.setCursor(Cursor.S_RESIZE);
        } else {
            direction = ResizeDirection.NONE;
            frame.setCursor(Cursor.DEFAULT);
        }
    }

    /**
     * Определение направления изменения размера рамки.
     */
    public void determineResizeDirection(double mouseX, double mouseY) {
        checkCursorChange(mouseX, mouseY);
    }

    /**
     * Начало процедуры изменения размера.
     */
    public void onMousePressed(MouseEvent event) {
        if (direction != ResizeDirection.NONE) {
            startX = event.getX();
            startY = event.getY();
            resizing = true;
        }
    }

    /**
     * Процесс изменения размера при движении мыши.
     */
    public void onMouseDragged(MouseEvent event) {
        if (resizing) {
            double deltaX = event.getX() - startX;
            double deltaY = event.getY() - startY;
            adjustCropSize(direction, deltaX, deltaY);
            startX = event.getX();
            startY = event.getY();
        }
    }

    /**
     * Окончание изменения размера.
     */
    public void onMouseReleased(MouseEvent event) {
        resizing = false;
        direction = ResizeDirection.NONE;
    }

    private void adjustCropSize(ResizeDirection dir, double deltaX, double deltaY) {
        double canvasW = frame.getWidth();
        double canvasH = frame.getHeight();

        double centerX = canvasW / 2 + frame.xOffset;
        double centerY = canvasH / 2 + frame.yOffset;

        double left = Math.max(centerX - frame.cropWidth / 2, 0);
        double top = Math.max(centerY - frame.cropHeight / 2, 0);
        double right = Math.min(left + frame.cropWidth, canvasW);
        double bottom = Math.min(top + frame.cropHeight, canvasH);

        double originalAspectRatio = frame.cropWidth / frame.cropHeight;

        switch (dir) {
            case TOP:
                top += deltaY;
                frame.cropHeight = bottom - top;
                frame.cropWidth = frame.cropHeight * originalAspectRatio;
                break;
            case BOTTOM:
                bottom += deltaY;
                frame.cropHeight = bottom - top;
                frame.cropWidth = frame.cropHeight * originalAspectRatio;
                break;
            case LEFT:
                left += deltaX;
                frame.cropWidth = right - left;
                frame.cropHeight = frame.cropWidth / originalAspectRatio;
                break;
            case RIGHT:
                right += deltaX;
                frame.cropWidth = right - left;
                frame.cropHeight = frame.cropWidth / originalAspectRatio;
                break;
            case TOP_LEFT:
                top += deltaY;
                left += deltaX;
                // Изменение размеров должно сохранять пропорции
                double delta = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
                frame.cropWidth -= delta;
                frame.cropHeight = frame.cropWidth / originalAspectRatio;
                break;
            case TOP_RIGHT:
                top += deltaY;
                right -= deltaX;
                // Аналогично TOP_LEFT
                delta = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
                frame.cropWidth -= delta;
                frame.cropHeight = frame.cropWidth / originalAspectRatio;
                break;
            case BOTTOM_LEFT:
                bottom -= deltaY;
                left += deltaX;
                // Аналогично TOP_LEFT
                delta = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
                frame.cropWidth -= delta;
                frame.cropHeight = frame.cropWidth / originalAspectRatio;
                break;
            case BOTTOM_RIGHT:
                bottom -= deltaY;
                right -= deltaX;
                // Аналогично TOP_LEFT
                delta = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
                frame.cropWidth -= delta;
                frame.cropHeight = frame.cropWidth / originalAspectRatio;
                break;
            default:
                break;
        }

        // Ограничиваем минимальные и максимальные размеры рамки
        frame.cropWidth = Math.max(50, frame.cropWidth); // Минимум 50px
        frame.cropHeight = Math.max(50, frame.cropHeight);
        frame.cropWidth = Math.min(canvasW, frame.cropWidth); // Максимум ширина холста
        frame.cropHeight = Math.min(canvasH, frame.cropHeight);

        // Перестроим центр рамки после изменений
        centerX = left + frame.cropWidth / 2;
        centerY = top + frame.cropHeight / 2;

        // Центрируем позицию рамки снова вокруг центра изображения
        frame.xOffset = centerX - canvasW / 2;
        frame.yOffset = centerY - canvasH / 2;
    }
}