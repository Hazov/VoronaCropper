package ru.hazov.voronacropper.components;

import javafx.scene.input.MouseEvent;

public class CropMover {
    private final CropFrame frame;
    private boolean dragging = false;
    private double dragStartX, dragStartY;

    public CropMover(CropFrame frame) {
        this.frame = frame;
    }

    /**
     * Обработчик нажатия кнопки мыши для старта перемещения.
     */
    public void onMousePressed(MouseEvent event) {
        double mouseX = event.getX();
        double mouseY = event.getY();

        if (frame.isInsideFrame(mouseX, mouseY)) {
            dragging = true;
            dragStartX = mouseX;
            dragStartY = mouseY;
        }
    }

    /**
     * Обработка движения мыши при перетаскивании.
     */
    public void onMouseDragged(MouseEvent event) {
        if (dragging) {
            double deltaX = event.getX() - dragStartX;
            double deltaY = event.getY() - dragStartY;

            frame.moveFrame(deltaX, deltaY);
            dragStartX = event.getX();
            dragStartY = event.getY();
        }
    }

    /**
     * Завершение процесса перетаскивания.
     */
    public void onMouseReleased(MouseEvent event) {
        dragging = false;
    }
}