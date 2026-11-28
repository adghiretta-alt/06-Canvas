package com.project;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Representa un objeto gráfico dibujado en el lienzo (trazo libre, línea o rectángulo).
 * Al guardar cada figura como un objeto con sus coordenadas, podemos seleccionarla, moverla y borrarla.
 */
public class Stroke {

    // Tipos de herramientas/figuras soportadas
    public enum Type { FREEHAND, LINE, RECTANGLE }

    private final Type type;
    private final String name;
    private final List<Point2D> points = new ArrayList<>(); // Lista de coordenadas (X, Y) que forman la figura
    private final Color strokeColor; // Color del borde o línea
    private final Color fillColor;   // Color de relleno (usado en rectángulos)
    private final double width;      // Grosor del trazo

    public Stroke(Type type, String name, Color strokeColor, Color fillColor, double width) {
        this.type = type;
        this.name = name;
        this.strokeColor = strokeColor;
        this.fillColor = fillColor;
        this.width = width;
    }

    /**
     * Añade un nuevo punto a la lista de coordenadas (usado en trazo libre o al iniciar una figura).
     */
    public void addPoint(double x, double y) {
        points.add(new Point2D(x, y));
    }

    /**
     * Actualiza el último punto registrado (usado mientras se arrastra el ratón en líneas y rectángulos).
     */
    public void updateLastPoint(double x, double y) {
        if (!points.isEmpty()) {
            points.set(points.size() - 1, new Point2D(x, y));
        }
    }

    /**
     * Dibuja esta figura sobre el GraphicsContext del Canvas según su tipo.
     */
    public void draw(GraphicsContext gc) {
        if (points.isEmpty()) return;

        gc.setLineWidth(width);

        if (type == Type.FREEHAND) {
            // Trazo libre: une consecutivamente todos los puntos capturados
            gc.setStroke(strokeColor);
            gc.beginPath();
            gc.moveTo(points.get(0).getX(), points.get(0).getY());
            for (Point2D p : points) {
                gc.lineTo(p.getX(), p.getY());
            }
            gc.stroke();

        } else if (type == Type.LINE && points.size() >= 2) {
            // Línea recta: une únicamente el punto inicial (p1) con el punto final (p2)
            gc.setStroke(strokeColor);
            Point2D p1 = points.get(0);
            Point2D p2 = points.get(1);
            gc.strokeLine(p1.getX(), p1.getY(), p2.getX(), p2.getY());

        } else if (type == Type.RECTANGLE && points.size() >= 2) {
            // Rectángulo: calcula la esquina superior izquierda y el ancho/alto absolutos
            Point2D p1 = points.get(0);
            Point2D p2 = points.get(1);

            double x = Math.min(p1.getX(), p2.getX());
            double y = Math.min(p1.getY(), p2.getY());
            double w = Math.abs(p2.getX() - p1.getX());
            double h = Math.abs(p2.getY() - p1.getY());

            // Si tiene un color de relleno no transparente, pinta el interior
            if (fillColor != null && !fillColor.equals(Color.TRANSPARENT)) {
                gc.setFill(fillColor);
                gc.fillRect(x, y, w, h);
            }
            // Pinta el borde del rectángulo
            if (strokeColor != null) {
                gc.setStroke(strokeColor);
                gc.strokeRect(x, y, w, h);
            }
        }
    }

    /**
     * Calcula el rectángulo delimitador (BoundingBox) que envuelve toda la figura con un pequeño margen.
     * Sirve para detectar clics de selección y dibujar el recuadro azul discontinuo.
     */
    public Bounds getBoundingBox() {
        if (points.isEmpty()) return new BoundingBox(0, 0, 0, 0);

        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;

        // Buscamos los extremos máximo y mínimo de todos los puntos
        for (Point2D p : points) {
            minX = Math.min(minX, p.getX());
            minY = Math.min(minY, p.getY());
            maxX = Math.max(maxX, p.getX());
            maxY = Math.max(maxY, p.getY());
        }

        // Añadimos un margen proporcional al grosor del trazo para facilitar la selección
        double margin = width / 2.0 + 4;
        return new BoundingBox(
            minX - margin,
            minY - margin,
            (maxX - minX) + margin * 2,
            (maxY - minY) + margin * 2
        );
    }

    /**
     * Desplaza todos los puntos de la figura según el movimiento del ratón (deltaX, deltaY).
     */
    public void translate(double deltaX, double deltaY) {
        for (int i = 0; i < points.size(); i++) {
            Point2D p = points.get(i);
            points.set(i, new Point2D(p.getX() + deltaX, p.getY() + deltaY));
        }
    }

    @Override
    public String toString() {
        // Texto que se mostrará en el ListView de objetos
        return name;
    }
}