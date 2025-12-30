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
    private static final int PROXIMITY_THRESHOLD = 10;

    CropBorders cropBorders = new CropBorders();
    CropBorders afterLimitCropBorders = new CropBorders();

    private StackPane stackPane;
    private boolean isCropMode = true;
    double cropLeft;
    double cropTop;
    double cropRight;
    double cropBottom;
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

    public boolean isCropMode() {
        return this.isCropMode;
    }

    public void disableCropMode() {
        this.isCropMode = false;
        repaint();
    }

    public void enableCropMode() {
        this.isCropMode = true;
        repaint();
    }

    public void moveFrame(double dx, double dy) {
        if (this.isCropMode) {
            // Перемещаем рамку целиком
            double newCropLeft = cropLeft + dx;
            double newCropTop = cropTop + dy;
            double newCropRight = cropRight + dx;
            double newCropBottom = cropBottom + dy;

            cropBorders.set(newCropLeft, newCropTop, newCropRight, newCropBottom);
            afterLimitCropBorders.set(newCropLeft, newCropTop, newCropRight, newCropBottom);

            afterLimitCropBorders = limitCropBorders(afterLimitCropBorders);

            double deltaLeft = cropBorders.getNewCropLeft() - afterLimitCropBorders.getNewCropLeft();
            double deltaRight = cropBorders.getNewCropRight() - afterLimitCropBorders.getNewCropRight();
            double deltaTop = cropBorders.getNewCropTop() - afterLimitCropBorders.getNewCropTop();
            double deltaBottom = cropBorders.getNewCropBottom() - afterLimitCropBorders.getNewCropBottom();

            afterLimitCropBorders.setNewCropRight(afterLimitCropBorders.getNewCropRight() - deltaLeft);
            afterLimitCropBorders.setNewCropLeft(afterLimitCropBorders.getNewCropLeft() - deltaRight);
            afterLimitCropBorders.setNewCropBottom(afterLimitCropBorders.getNewCropBottom() - deltaTop);
            afterLimitCropBorders.setNewCropTop(afterLimitCropBorders.getNewCropTop() - deltaBottom);

            cropLeft = afterLimitCropBorders.newCropLeft;
            cropTop = afterLimitCropBorders.newCropTop;
            cropRight = afterLimitCropBorders.newCropRight;
            cropBottom = afterLimitCropBorders.newCropBottom;

            repaint();
        }
    }

    /**
     * Метод ограничения движения рамки в пределах изображения.
     */
    CropBorders limitCropBorders(CropBorders cropBorders) {

        if(cropBorders.newCropLeft < 0){
            cropBorders.newCropLeft = 0;
        }
        if(cropBorders.newCropTop < 0 ){
            cropBorders.newCropTop = 0;
        }
        if (cropBorders.newCropRight > getWidth() ){
            cropBorders.newCropRight = getWidth();
        }
        if(cropBorders.newCropBottom > getHeight()) {
            cropBorders.newCropBottom = getHeight();
        }
        return cropBorders;
    }

    private void stackPaneImgFit(boolean isVertical, double imgH, double imgW) {
        imageViewer.fitHeightProperty().unbind();
        imageViewer.fitWidthProperty().unbind();
        if (isVertical) {
            imageViewer.fitHeightProperty().bind(stackPane.minHeightProperty());
        } else {
            imageViewer.fitWidthProperty().bind(stackPane.minWidthProperty());
        }
    }

    public void initFrame(CropSettings cropSettings, double targetWidth, double targetHeight) {
        if (cropSettings == null) {
            cropSettings = new CropSettings();
        }

        // Базовая настройка положения рамки
        this.cropLeft = cropSettings.getLeft();
        this.cropTop = cropSettings.getTop();
        this.cropRight = cropSettings.getRight();
        this.cropBottom = cropSettings.getBottom();

        // Получаем изображение
        Image img = imageViewer.getImage();
        if (img != null) {
            double factImgWidth = img.getWidth();
            double factImgHeight = img.getHeight();
            
            double panelWidth = stackPane.getMinWidth();
            double panelHeight = stackPane.getMinHeight();

            // Размеры нуружней рамки
            boolean isVertical = factImgHeight > factImgWidth ;
            stackPaneImgFit(isVertical, factImgHeight, factImgWidth);
            double imgRatio = Math.min(panelWidth / factImgWidth, panelHeight / factImgHeight);
            setWidth(factImgWidth * imgRatio);
            setHeight(factImgHeight * imgRatio);

            double cropRatio = getCropRatio(targetWidth, targetHeight, isVertical);

            // Обновляем размеры рамки
            this.cropLeft = 0;
            this.cropTop = 0;
            if(isVertical){
                this.cropRight = getHeight() * cropRatio;
                this.cropBottom = getHeight();
            } else {
                this.cropRight = getWidth();
                this.cropBottom = getWidth() * cropRatio;
            }

            repaint();
        }
    }

    private  double getCropRatio(double targetWidth, double targetHeight, boolean isVertical) {
        if (isVertical && targetWidth > targetHeight) {
            // Меняем местами размеры рамки, чтобы поддерживать вертикальную ориентацию
            double temp = targetWidth;
            targetWidth = targetHeight;
            targetHeight = temp;
        }
        return targetWidth / targetHeight;
    }

    protected void repaint() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        drawFrame(gc);
    }

    private void drawFrame(GraphicsContext gc) {
        if (cropRight <= cropLeft || cropBottom <= cropTop) return;

        double canvasW = getWidth();
        double canvasH = getHeight();

        // Отрисовка затемнения фона вне рамки
        Color darkenColor = !isCropMode ? Color.rgb(244, 244, 244) : new Color(0, 0, 0, 0.7);
        gc.setFill(darkenColor);
        gc.fillRect(0, 0, cropLeft, canvasH);                 // Левый край
        gc.fillRect(cropRight, 0, canvasW - cropRight, canvasH);  // Правый край
        gc.fillRect(cropLeft, 0, cropRight - cropLeft, cropTop);          // Верхняя область
        gc.fillRect(cropLeft, cropBottom, cropRight - cropLeft, canvasH - cropBottom); // Нижняя область

        // Нарисовать саму рамку
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.strokeRect(cropLeft, cropTop, cropRight - cropLeft, cropBottom - cropTop);

        // Если включен режим кадрирования, добавляем сетку
        if (isCropMode) {
            double cellWidth = (cropRight - cropLeft) / 3;
            double cellHeight = (cropBottom - cropTop) / 3;
            gc.setLineWidth(1);
            // Горизонтальные линии сетки
            for (int i = 1; i < 3; i++) {
                double lineX = cropLeft + i * cellWidth;
                gc.strokeLine(lineX, cropTop, lineX, cropBottom);
            }

            // Вертикальные линии сетки
            for (int j = 1; j < 3; j++) {
                double lineY = cropTop + j * cellHeight;
                gc.strokeLine(cropLeft, lineY, cropRight, lineY);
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
        setCursor(Cursor.DEFAULT);
        resizer.handleMouseExit();
    }

    private void handleMousePress(MouseEvent event) {
        resizer.checkCursorChange(event.getX(), event.getY());
        resizer.onMousePressed(event);
        mover.onMousePressed(event);
    }

    private void handleMouseDrag(MouseEvent event) {
        resizer.onMouseDragged(event);
        mover.onMouseDragged(event);
    }

    private void handleMouseRelease(MouseEvent event) {
        resizer.onMouseReleased(event);
        mover.onMouseReleased(event);
    }

    /**
     * Проверка находится ли точка внутри рамки кадрирования.
     *
     * @param x горизонтальная координата точки
     * @param y вертикальная координата точки
     * @return true, если точка находится внутри рамки
     */
    boolean isInsideFrame(double x, double y) {
        return x >= cropLeft + 10 && x <= cropRight - 10 && y >= cropTop + 10 && y <= cropBottom - 10;
    }

    public void setStackPane(StackPane stackPane) {
        this.stackPane = stackPane;
    }

    public CropSettings getCropSettings() {
        return new CropSettings(
                imageViewer.getFitWidth(),
                imageViewer.getFitHeight(),
                cropRight - cropLeft,
                cropBottom - cropTop,
                cropLeft,
                cropTop,
                cropRight,
                cropBottom,
                isCropMode
        );
    }

    public Image getImage() {
        return imageViewer.getImage();
    }
}