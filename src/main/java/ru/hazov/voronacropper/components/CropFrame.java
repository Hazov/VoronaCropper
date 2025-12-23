package ru.hazov.voronacropper.components;

import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineJoin;

public class CropFrame extends Canvas {
    private StackPane stackPane;

    private boolean isCropMode = true;
    double cropWidth;
    double cropHeight;
    double xOffset;
    double yOffset;
    double cropTop;
    double cropBottom;
    double cropLeft;
    double cropRight;
    private ImageView imageViewer;
    private Cursor cursorType = Cursor.DEFAULT;

    private CropMover mover;
    private CropResizer resizer;


    public CropFrame() {
        super();
        mover = new CropMover(this);
        resizer = new CropResizer(this);
        initMouseHandlers();
    }

    public CropFrame(double width, double height) {
        super(width, height);
    }

    public boolean isCropMode() {
        return this.isCropMode;
    }

    public void disableCropMode() {
        this.isCropMode = false;
        repaint();
    }

    public void moveFrame(double dx, double dy) {
        if (this.isCropMode) {
            // Перемещаем рамку относительно её начальной позиции
            xOffset += dx;
            yOffset += dy;

            // Ограничиваем перемещение рамки внутри холста
            if (xOffset < 0) xOffset = 0;
            if (yOffset < 0) yOffset = 0;
            if (xOffset + cropWidth > getWidth()) xOffset = getWidth() - cropWidth;
            if (yOffset + cropHeight > getHeight()) yOffset = getHeight() - cropHeight;

            repaint();
        }
    }

    public void initFrame(CropSettings cropSettings, double widthField, double heightField) {
        if(cropSettings == null) {
            cropSettings = new CropSettings();
        }
        this.xOffset = cropSettings.getxOffset();
        this.yOffset = cropSettings.getyOffset();
        this.cropWidth = cropSettings.getWidth();
        this.cropHeight = cropSettings.getHeight();
        this.cropTop = cropSettings.getTop();
        this.cropLeft = cropSettings.getLeft();
        this.cropBottom = cropSettings.getBottom();
        this.cropRight = cropSettings.getRight();
        this.isCropMode = true;
        // Получаем изображение из ImageView
        Image img = imageViewer.getImage();
        if (img != null) {
            // Истинные размеры изображения
            double imgW = img.getWidth();
            double imgH = img.getHeight();

            // Ориентация изображения (горизонтальное или вертикальное)
            boolean isVertical = imgH > imgW;

            stackPaneImgFit(isVertical, imgH, imgW);

            // Получаем контейнер
            double containerW = imageViewer.getFitWidth();
            double containerH = imageViewer.getFitHeight();

            // Масштабируем изображение под контейнер
            double scaleFactor = Math.min(containerW / imgW, containerH / imgH);

            // Масштабированные размеры изображения
            double scaledImgW = imgW * scaleFactor;
            double scaledImgH = imgH * scaleFactor;

            // Корректируем размеры рамки, исходя из ориентации фотографии
            double adjustedWidth = widthField;
            double adjustedHeight = heightField;

            // Если изображение вертикальное, проверяем, чтобы высота была больше ширины
            if ((isVertical && adjustedWidth > adjustedHeight)) {
                // Меняем местами размеры рамки, чтобы поддерживать вертикальную ориентацию
                double temp = adjustedWidth;
                adjustedWidth = adjustedHeight;
                adjustedHeight = temp;
            }

            // Пропорции целевой рамки
            double aspectRatio = adjustedWidth / adjustedHeight;

            setHeight(scaledImgH);
            setWidth(scaledImgW);

            // Рассчитываем размеры рамки
            if (!isVertical) {
                cropWidth = scaledImgW;
                cropHeight = scaledImgW * aspectRatio;
            } else {
                cropHeight = scaledImgH;
                cropWidth = scaledImgH * aspectRatio;
            }

            // Проверяем, не вышла ли рамка за пределы изображения
            if (cropWidth > scaledImgW || cropHeight > scaledImgH) {
                // Одна из сторон вышла за пределы изображения — уменьшаем обе стороны
                double maxScale = Math.max(scaledImgW / cropWidth, scaledImgH / cropHeight);
                cropWidth *= maxScale;
                cropHeight *= maxScale;
            }

            // Вызываем метод для центровки и регулировки рамки
            calculateCropSize();
        }

        repaint();
    }

    private void stackPaneImgFit(boolean isVertical, double imgH, double imgW) {
        imageViewer.fitHeightProperty().unbind();
        imageViewer.fitWidthProperty().unbind();
        if (isVertical) {
            imageViewer.fitHeightProperty().bind(stackPane.minHeightProperty());
            imageViewer.fitWidthProperty().set(stackPane.maxWidthProperty().get() / (imgH / imgW));
        } else {
            imageViewer.fitWidthProperty().bind(stackPane.minWidthProperty());
            imageViewer.fitHeightProperty().set(stackPane.minHeightProperty().get() / (imgW / imgH));
        }
    }

    private void calculateCropSize() {
        // Обновление размера области кадрирования в зависимости от границ холста
        cropWidth = Math.min(getWidth() - xOffset, cropWidth);
        cropHeight = Math.min(getHeight() - yOffset, cropHeight);
    }

    protected void repaint() {
        GraphicsContext gc = getGraphicsContext2D();
        drawFrame(gc);
    }

    private void drawFrame(GraphicsContext gc) {
        if (cropWidth <= 0 || cropHeight <= 0) return;

        double canvasW = getWidth();
        double canvasH = getHeight();

        // Определяем верхнее левое положение рамки
        double left = xOffset;
        double top = yOffset;
        double right = Math.min(left + cropWidth, canvasW);
        double bottom = Math.min(top + cropHeight, canvasH);

        // Очищаем холст перед перерисовкой
        gc.clearRect(0, 0, canvasW, canvasH);

        // Рисуем затемненный фон вокруг рамки
        Color darkenColor = !isCropMode ? Color.rgb(244, 244, 244) : new Color(0, 0, 0, 0.7);
        gc.setFill(darkenColor);
        gc.fillRect(0, 0, left, canvasH);                   // Левый край
        gc.fillRect(right, 0, canvasW - right, canvasH);     // Правый край
        gc.fillRect(left, 0, right - left, top);           // Верхняя область
        gc.fillRect(left, bottom, right - left, canvasH - bottom); // Нижняя область

        // Рамка кадрирования
        gc.setStroke(Color.RED);
        gc.setLineWidth(2);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.strokeRect(left, top, right - left, bottom - top);

        // Дополнительная сетка (если активирован режим кадрирования)
        if (isCropMode) {
            double cellWidth = (right - left) / 3;
            double cellHeight = (bottom - top) / 3;
            gc.setStroke(Color.LIGHTGRAY);
            gc.setLineWidth(1);

            // Горизонтальная линия сетки
            for (int i = 1; i < 3; i++) {
                double lineX = left + i * cellWidth;
                gc.strokeLine(lineX, top, lineX, bottom);
            }

            // Вертикальная линия сетки
            for (int j = 1; j < 3; j++) {
                double lineY = top + j * cellHeight;
                gc.strokeLine(left, lineY, right, lineY);
            }
        }
    }

    public void setImageView(ImageView imageViewer) {
        this.imageViewer = imageViewer;
    }

    private void initMouseHandlers() {
        addEventHandler(MouseEvent.MOUSE_ENTERED, this::handleMouseEnter);
        addEventHandler(MouseEvent.MOUSE_MOVED, this::handleMouseMove);
        addEventHandler(MouseEvent.MOUSE_EXITED, this::handleMouseExit);
        addEventHandler(MouseEvent.MOUSE_PRESSED, this::handleMousePress);
        addEventHandler(MouseEvent.MOUSE_DRAGGED, this::handleMouseDrag);
        addEventHandler(MouseEvent.MOUSE_RELEASED, this::handleMouseRelease);
    }

    private void handleMouseEnter(MouseEvent event) {
        resizer.checkCursorChange(event.getX(), event.getY());
    }

    private void handleMouseMove(MouseEvent event) {
        resizer.checkCursorChange(event.getX(), event.getY());
    }

    private void handleMouseExit(MouseEvent event) {
        // Возвращаем стандартный вид курсора
        setCursor(Cursor.DEFAULT);
        resizer.handleMouseExit();
    }

    private void handleMousePress(MouseEvent event) {
        resizer.determineResizeDirection(event.getX(), event.getY());
        resizer.onMousePressed(event);
        mover.onMousePressed(event);
    }

    private void handleMouseDrag(MouseEvent event) {
        resizer.onMouseDragged(event);
        mover.onMouseDragged(event);
    }


    boolean isInsideFrame(double x, double y) {
        double canvasW = getWidth();
        double canvasH = getHeight();

        double centerX = canvasW / 2 + xOffset;
        double centerY = canvasH / 2 + yOffset;

        double left = Math.max(centerX - cropWidth / 2, 0);
        double top = Math.max(centerY - cropHeight / 2, 0);
        double right = Math.min(left + cropWidth, canvasW);
        double bottom = Math.min(top + cropHeight, canvasH);

        return x >= left && x <= right && y >= top && y <= bottom;
    }

    private void handleMouseRelease(MouseEvent event) {
        resizer.onMouseReleased(event);
        mover.onMouseReleased(event);
    }

    public void setStackPane(StackPane stackPane) {
        this.stackPane = stackPane;
    }

    public CropSettings getCropSettings() {
        return new CropSettings(imageViewer.getFitWidth(), imageViewer.getFitHeight(), cropWidth, cropHeight, xOffset, yOffset, cropTop, cropLeft, cropRight, cropBottom);
    }

    public Image getImage() {
        return imageViewer.getImage();
    }
}