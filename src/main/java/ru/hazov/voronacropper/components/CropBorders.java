package ru.hazov.voronacropper.components;

public class CropBorders {
    double newCropLeft;
    double newCropTop;
    double newCropRight;
    double newCropBottom;

    public CropBorders() {}

    public double getNewCropLeft() {
        return newCropLeft;
    }

    public void setNewCropLeft(double newCropLeft) {
        this.newCropLeft = newCropLeft;
    }

    public double getNewCropTop() {
        return newCropTop;
    }

    public void setNewCropTop(double newCropTop) {
        this.newCropTop = newCropTop;
    }

    public double getNewCropRight() {
        return newCropRight;
    }

    public void setNewCropRight(double newCropRight) {
        this.newCropRight = newCropRight;
    }

    public double getNewCropBottom() {
        return newCropBottom;
    }

    public void setNewCropBottom(double newCropBottom) {
        this.newCropBottom = newCropBottom;
    }

    public void set(double newLeft, double newTop, double newRight, double newBottom) {
        this.newCropLeft = newLeft;
        this.newCropTop = newTop;
        this.newCropRight = newRight;
        this.newCropBottom = newBottom;
    }
}
