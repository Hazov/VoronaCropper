package ru.hazov.voronacropper.components;

public class ResizeBorders {
    double directionSide;
    double indirectionSide1;
    double indirectionSide2;
    double directionLimit;
    double indirectionLimit1;
    double indirectionLimit2;

    public ResizeBorders() {
    }

    public double getDirectionSide() {
        return directionSide;
    }

    public void setDirectionSide(double directionSide) {
        this.directionSide = directionSide;
    }

    public double getIndirectionSide1() {
        return indirectionSide1;
    }

    public void setIndirectionSide1(double indirectionSide1) {
        this.indirectionSide1 = indirectionSide1;
    }

    public double getIndirectionSide2() {
        return indirectionSide2;
    }

    public void setIndirectionSide2(double indirectionSide2) {
        this.indirectionSide2 = indirectionSide2;
    }

    public double getDirectionLimit() {
        return directionLimit;
    }

    public void setDirectionLimit(double directionLimit) {
        this.directionLimit = directionLimit;
    }

    public double getIndirectionLimit1() {
        return indirectionLimit1;
    }

    public void setIndirectionLimit1(double indirectionLimit1) {
        this.indirectionLimit1 = indirectionLimit1;
    }

    public double getIndirectionLimit2() {
        return indirectionLimit2;
    }

    public void setIndirectionLimit2(double indirectionLimit2) {
        this.indirectionLimit2 = indirectionLimit2;
    }

    public void set(double directionSide, double indirectionSide1, double indirectionSide2, double directionLimit, double indirectionLimit1, double indirectionLimit2) {
        this.directionSide = directionSide;
        this.indirectionSide1 = indirectionSide1;
        this.indirectionSide2 = indirectionSide2;
        this.directionLimit = directionLimit;
        this.indirectionLimit1 = indirectionLimit1;
        this.indirectionLimit2 = indirectionLimit2;
    }
}
