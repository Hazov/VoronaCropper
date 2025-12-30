package ru.hazov.voronacropper.components;

import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;


public class CropResizer {

    CropBorders cropBorders = new CropBorders();
    CropBorders afterLimitBorders = new CropBorders();

    ResizeBorders rb = new ResizeBorders();

    private final CropFrame frame;
    private boolean resizing = false;
    private double startX, startY;
    private ResizeDirection direction;

    public void handleMouseExit() {
        direction = ResizeDirection.NONE;
    }

    // Перечисление направлений изменения размеров
    public enum ResizeDirection {
        NONE, TOP, BOTTOM, LEFT, RIGHT, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
    }

    public CropResizer(CropFrame frame) {
        this.frame = frame;
    }

    /**
     * Метод определяет направление изменения размера рамки при перемещении мыши около неё.
     */
    public void checkCursorChange(double mouseX, double mouseY) {
        double left = frame.cropLeft;
        double top = frame.cropTop;
        double right = frame.cropRight;
        double bottom = frame.cropBottom;

        // Расстояние до ближайших точек рамки
        double distToLeftEdge = Math.abs(mouseX - left);
        double distToRightEdge = Math.abs(mouseX - right);
        double distToTopEdge = Math.abs(mouseY - top);
        double distToBottomEdge = Math.abs(mouseY - bottom);

        // Чувствительность изменения размера
        int proximityThreshold = 10;

        // Выбор направления изменения размера в зависимости от близости к границе
        if (distToLeftEdge < proximityThreshold) {
            if (distToTopEdge < proximityThreshold) {
                direction = ResizeDirection.TOP_LEFT;
                frame.setCursor(Cursor.NW_RESIZE);
            } else if (distToBottomEdge < proximityThreshold) {
                direction = ResizeDirection.BOTTOM_LEFT;
                frame.setCursor(Cursor.SW_RESIZE);
            } else {
                direction = ResizeDirection.LEFT;
                frame.setCursor(Cursor.W_RESIZE);
            }
        } else if (distToRightEdge < proximityThreshold) {
            if (distToTopEdge < proximityThreshold) {
                direction = ResizeDirection.TOP_RIGHT;
                frame.setCursor(Cursor.NE_RESIZE);
            } else if (distToBottomEdge < proximityThreshold) {
                direction = ResizeDirection.BOTTOM_RIGHT;
                frame.setCursor(Cursor.SE_RESIZE);
            } else {
                direction = ResizeDirection.RIGHT;
                frame.setCursor(Cursor.E_RESIZE);
            }
        } else if (distToTopEdge < proximityThreshold) {
            direction = ResizeDirection.TOP;
            frame.setCursor(Cursor.N_RESIZE);
        } else if (distToBottomEdge < proximityThreshold) {
            direction = ResizeDirection.BOTTOM;
            frame.setCursor(Cursor.S_RESIZE);
        } else {
            direction = ResizeDirection.NONE;
            frame.setCursor(Cursor.DEFAULT);
        }
    }

    /**
     * Начало процесса изменения размера рамки.
     */
    public void onMousePressed(MouseEvent event) {
        if (direction != ResizeDirection.NONE) {
            startX = event.getX();
            startY = event.getY();
            resizing = true;
        }
    }

    /**
     * Движение рамки при перетаскивании мыши.
     */
    public void onMouseDragged(MouseEvent event) {
        if (resizing) {
            double deltaX = event.getX() - startX;
            double deltaY = event.getY() - startY;
            adjustCropSize(direction, deltaX, deltaY);
            startX = event.getX();
            startY = event.getY();
            frame.repaint();
        }
    }

    /**
     * Завершение операции изменения размера.
     */
    public void onMouseReleased(MouseEvent event) {
        resizing = false;
        direction = ResizeDirection.NONE;
    }

    /**
     * Регулировка размеров рамки в зависимости от выбранного направления.
     */
    private void adjustCropSize(ResizeDirection dir, double deltaX, double deltaY) {
        double newLeft = frame.cropLeft;
        double newTop = frame.cropTop;
        double newRight = frame.cropRight;
        double newBottom = frame.cropBottom;

        // Соотношение сторон
        double aspectRatio = (frame.cropRight - frame.cropLeft) / (frame.cropBottom - frame.cropTop);

        // Обработка каждого направления отдельно

        switch (dir) {
            case TOP:
                rb.set(frame.cropTop, frame.cropLeft, frame.cropRight, 0, 0, frame.getWidth());
                rb = calculateChangesWithLimits(rb, aspectRatio, deltaY, ResizeDirection.TOP);
                frame.cropTop = rb.directionSide;
                frame.cropLeft = rb.indirectionSide1;
                frame.cropRight = rb.indirectionSide2;
                break;
            case BOTTOM:
                rb.set(frame.cropBottom, frame.cropLeft, frame.cropRight, frame.getHeight(), 0, frame.getWidth());
                rb = calculateChangesWithLimits(rb, aspectRatio, deltaY, ResizeDirection.BOTTOM);
                frame.cropBottom = rb.directionSide;
                frame.cropLeft = rb.indirectionSide1;
                frame.cropRight = rb.indirectionSide2;
                break;
            case LEFT:
                rb.set(frame.cropLeft, frame.cropTop, frame.cropBottom, 0, 0, frame.getHeight());
                rb = calculateChangesWithLimits(rb, aspectRatio, deltaX, ResizeDirection.LEFT);
                frame.cropLeft = rb.directionSide;
                frame.cropTop = rb.indirectionSide1;
                frame.cropBottom = rb.indirectionSide2;
                break;
            case RIGHT:
                rb.set(frame.cropRight, frame.cropTop, frame.cropBottom, frame.getWidth(), 0, frame.getHeight());
                rb = calculateChangesWithLimits(rb, aspectRatio, deltaX, ResizeDirection.RIGHT);
                frame.cropRight = rb.directionSide;
                frame.cropTop = rb.indirectionSide1;
                frame.cropBottom = rb.indirectionSide2;
                break;
            // Углы
            case TOP_LEFT:
                newLeft += deltaX;
                newTop += deltaY;
                break;
            case TOP_RIGHT:
                newRight += deltaX;
                newTop += deltaY;
                break;
            case BOTTOM_LEFT:
                newLeft += deltaX;
                newBottom += deltaY;
                break;
            case BOTTOM_RIGHT:
                newRight += deltaX;
                newBottom += deltaY;
                break;
            default:
                break;
        }
    }

    ResizeBorders calculateChangesWithLimits(ResizeBorders rb, double ratio, double directionDelta, ResizeDirection rd) {
        double remainingDelta = 0 ;
        // Сначала считаем базовые изменения
        double baseDelta = 0;

        switch (rd){
            case RIGHT:
                directionDelta = Math.min(directionDelta, rb.directionLimit - rb.directionSide);
                baseDelta = (directionDelta / ratio) / 2;
                break;
            case LEFT:
                directionDelta = Math.max(directionDelta, rb.directionLimit - rb.directionSide);
                baseDelta = -(directionDelta / ratio) / 2;
                break;
            case TOP:
                directionDelta = Math.max(directionDelta, rb.directionLimit - rb.directionSide);
                baseDelta = -(directionDelta * ratio) / 2;
                break;
            case BOTTOM:
                directionDelta = Math.min(directionDelta, rb.directionLimit - rb.directionSide);
                baseDelta = (directionDelta * ratio) / 2;
                break;
        }
        double actualUpperDelta = baseDelta;
        double actualLowerDelta = baseDelta;

        // Применяем ограничение к первой косвенной стороне
        boolean isUpperLimited = false;
        if ((rb.indirectionSide1 - baseDelta) < rb.indirectionLimit1) {
            actualUpperDelta = rb.indirectionLimit1 - rb.indirectionSide1;
            remainingDelta += (baseDelta - actualUpperDelta);
            isUpperLimited = true;
        }

        // Применяем ограничение ко второй косвенной стороне
        boolean isLowerLimited = false;
        if ((rb.indirectionSide2 + baseDelta) > rb.indirectionLimit2) {
            actualLowerDelta = rb.indirectionLimit2 - rb.indirectionSide2;
            remainingDelta += (baseDelta - actualLowerDelta);
            isLowerLimited = true;
        }

        if(remainingDelta > 0){
            if (!isUpperLimited ) {
                actualUpperDelta = Math.max(rb.indirectionLimit1, actualUpperDelta + remainingDelta);
                remainingDelta = Math.abs(rb.indirectionLimit1 - (actualUpperDelta + remainingDelta));
            }
            if (!isLowerLimited) {
                actualLowerDelta = Math.min(rb.indirectionLimit2, actualLowerDelta + remainingDelta);
                remainingDelta = Math.abs(rb.indirectionLimit2 - (actualLowerDelta + remainingDelta));
            }
        }

        // Если обе стороны достигли предела, уменьшаем главную сторону
        if (isUpperLimited && isLowerLimited && remainingDelta > 0) {
            return rb;
        }

        // Финальные положения сторон
        rb.indirectionSide1 -= actualUpperDelta;
        rb.indirectionSide2 += actualLowerDelta;
        rb.directionSide += directionDelta;
        return rb;
    }
}