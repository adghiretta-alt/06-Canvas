package com.project;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

/**
 * Componente gráfico personalizado dibujado sobre un Canvas que muestra
 * una fila de lápices de colores interactivos.
 */
public class ColorPalette {

    // Colores disponibles en la paleta
    private static final Color[] COLORS = {
        Color.BLACK, Color.RED, Color.ORANGE, Color.YELLOW, 
        Color.GREEN, Color.CYAN, Color.BLUE, Color.PURPLE
    };

    // Dimensiones en píxeles de cada lápiz dibujado
    private static final double PENCIL_WIDTH = 16;
    private static final double BODY_HEIGHT = 45;
    private static final double TIP_HEIGHT = 15;
    private static final double SPACING = 20;

    private final Canvas canvas;
    private final GraphicsContext gc;
    private Color selectedColor = COLORS[0];

    public ColorPalette(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();

        // Registramos el evento de clic sobre el canvas de colores y dibujamos la paleta inicial
        canvas.setOnMouseClicked(this::onMouseClicked);
        draw();
    }

    public Color getSelectedColor() {
        return selectedColor;
    }

    public void setSelectedColor(Color color) {
        this.selectedColor = color;
        draw();
    }

    /**
     * Calcula la posición horizontal (X) del lápiz según su índice.
     */
    private double getPencilX(int index) {
        return 5 + index * SPACING;
    }

    /**
     * Calcula la posición vertical (Y) del lápiz.
     * Si el lápiz corresponde al color activo, se dibuja 15 píxeles más arriba para destacarlo.
     */
    private double getPencilY(int index) {
        double baseY = canvas.getHeight() - BODY_HEIGHT - TIP_HEIGHT - 5;
        if (COLORS[index].equals(selectedColor)) {
            return baseY - 15;
        }
        return baseY;
    }

    /**
     * Comprueba si el usuario ha hecho clic dentro del área de alguno de los lápices.
     */
    private void onMouseClicked(MouseEvent event) {
        double clickX = event.getX();
        double clickY = event.getY();

        for (int i = 0; i < COLORS.length; i++) {
            double px = getPencilX(i);
            double py = getPencilY(i);
            double totalHeight = BODY_HEIGHT + TIP_HEIGHT;

            if (clickX >= px && clickX <= px + PENCIL_WIDTH &&
                clickY >= py && clickY <= py + totalHeight) {
                selectedColor = COLORS[i];
                draw();
                return;
            }
        }
    }

    /**
     * Limpia el canvas y dibuja cada lápiz compuesto por punta de madera, mina y cuerpo.
     */
    public void draw() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        Color woodColor = Color.web("#d7a15c");

        for (int i = 0; i < COLORS.length; i++) {
            double x = getPencilX(i);
            double y = getPencilY(i);
            Color color = COLORS[i];

            // 1. Punta de madera (triángulo)
            gc.setFill(woodColor);
            gc.fillPolygon(
                new double[]{ x, x + PENCIL_WIDTH / 2.0, x + PENCIL_WIDTH },
                new double[]{ y + TIP_HEIGHT, y, y + TIP_HEIGHT },
                3
            );

            // 2. Mina de color en el extremo superior de la punta (triángulo pequeño)
            gc.setFill(color);
            gc.fillPolygon(
                new double[]{ x + 4, x + PENCIL_WIDTH / 2.0, x + PENCIL_WIDTH - 4 },
                new double[]{ y + TIP_HEIGHT - 4, y, y + TIP_HEIGHT - 4 },
                3
            );

            // 3. Cuerpo principal del lápiz (rectángulo)
            gc.setFill(color);
            gc.fillRect(x, y + TIP_HEIGHT, PENCIL_WIDTH, BODY_HEIGHT);

            // 4. Contorno gris oscuro para definir los bordes del lápiz
            gc.setStroke(Color.DARKGRAY);
            gc.setLineWidth(1);
            gc.strokeRect(x, y + TIP_HEIGHT, PENCIL_WIDTH, BODY_HEIGHT);
            gc.strokePolygon(
                new double[]{ x, x + PENCIL_WIDTH / 2.0, x + PENCIL_WIDTH },
                new double[]{ y + TIP_HEIGHT, y, y + TIP_HEIGHT },
                3
            );
        }
    }
}