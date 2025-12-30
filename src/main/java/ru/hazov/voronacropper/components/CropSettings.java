package ru.hazov.voronacropper.components;


public class CropSettings {
    private double imgWidth;
    private double imgHeight;
    private double width;
    private double height;
    private double left;
    private double top;
    private double right;
    private double bottom;
    private boolean isCropMode;

    public CropSettings() {
    }

    /**
     * Конструктор принимает только значимые параметры, удаляя избыточные свойства вроде смещения (xOffset, yOffset),
     * поскольку теперь используется простая система координат для рамки кадрирования.
     */
    public CropSettings(double imgWidth, double imgHeight, double width, double height, double left, double top, double right, double bottom, boolean isCropMode) {
        this.imgWidth = imgWidth;
        this.imgHeight = imgHeight;
        this.width = width;
        this.height = height;
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.isCropMode = isCropMode;
    }

    public double getImgWidth() {
        return imgWidth;
    }

    public void setImgWidth(double imgWidth) {
        this.imgWidth = imgWidth;
    }

    public double getImgHeight() {
        return imgHeight;
    }

    public void setImgHeight(double imgHeight) {
        this.imgHeight = imgHeight;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getLeft() {
        return left;
    }

    public void setLeft(double left) {
        this.left = left;
    }

    public double getTop() {
        return top;
    }

    public void setTop(double top) {
        this.top = top;
    }

    public double getRight() {
        return right;
    }

    public void setRight(double right) {
        this.right = right;
    }

    public double getBottom() {
        return bottom;
    }

    public void setBottom(double bottom) {
        this.bottom = bottom;
    }

    public boolean isCropMode() {
        return isCropMode;
    }

    public void setCropMode(boolean cropMode) {
        isCropMode = cropMode;
    }
}