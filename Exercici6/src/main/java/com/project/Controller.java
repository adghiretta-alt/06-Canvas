package com.project;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Controlador principal de la interfaz FXML.
 * Gestiona las herramientas de dibujo, la lista de capas/objetos y los eventos del ratón en el Canvas.
 */
public class Controller implements Initializable {

    // Referencias a los componentes gráficos definidos en el FXML
    @FXML private Canvas canvas;
    @FXML private Canvas colorsCanvas;

    @FXML private RadioButton freehandRadio;
    @FXML private RadioButton lineRadio;
    @FXML private RadioButton rectRadio;
    @FXML private ToggleGroup toolGroup;

    @FXML private ColorPicker strokeColorPicker;
    @FXML private ColorPicker fillColorPicker;
    @FXML private Spinner<Double> widthSpinner;

    @FXML private ListView<Stroke> objectsListView;
    @FXML private Button deleteButton;

    private GraphicsContext gc;
    private ColorPalette colorPalette;

    // Lista observable que sincroniza automáticamente los dibujos con el ListView
    private final ObservableList<Stroke> strokes = FXCollections.observableArrayList();
    private Stroke currentStroke = null; // Trazo que se está dibujando en este instante

    // Variables de control para arrastrar/mover objetos ya dibujados
    private Point2D lastMousePos = null;
    private boolean isDraggingObject = false;

    // Contadores para nombrar cada figura creada
    private int freehandCount = 1;
    private int lineCount = 1;
    private int rectCount = 1;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configuramos el contexto gráfico con bordes y uniones redondeadas
        gc = canvas.getGraphicsContext2D();
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);

        // Configuramos el selector numérico de grosor (mínimo 1, máximo 50, inicial 2, paso 1)
        widthSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1.0, 50.0, 2.0, 1.0));

        // Colores por defecto: trazo negro y relleno transparente
        strokeColorPicker.setValue(Color.BLACK);
        fillColorPicker.setValue(Color.TRANSPARENT);

        // Inicializamos la paleta visual de lápices y la sincronizamos con el ColorPicker
        colorPalette = new ColorPalette(colorsCanvas);
        strokeColorPicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            colorPalette.setSelectedColor(newVal);
        });

        // Vinculamos la lista de trazos al ListView y escuchamos cambios de selección
        objectsListView.setItems(strokes);
        objectsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            deleteButton.setDisable(newVal == null); // Habilita el botón borrar solo si hay algo seleccionado
            redraw();
        });

        // Al cambiar de herramienta de dibujo, quitamos la selección actual en la lista
        toolGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            objectsListView.getSelectionModel().clearSelection();
            redraw();
        });

        // Registramos los eventos de ratón sobre el lienzo principal
        canvas.setOnMousePressed(this::onMousePressed);
        canvas.setOnMouseDragged(this::onMouseDragged);
        canvas.setOnMouseReleased(this::onMouseReleased);

        redraw();
    }

    private double getSelectedWidth() {
        return widthSpinner.getValue() != null ? widthSpinner.getValue() : 2.0;
    }

    private Color getStrokeColor() {
        return strokeColorPicker.getValue() != null ? strokeColorPicker.getValue() : colorPalette.getSelectedColor();
    }

    private Color getFillColor() {
        return fillColorPicker.getValue();
    }

    /**
     * Se ejecuta al pulsar el botón izquierdo del ratón sobre el lienzo.
     * Decide si el usuario quiere mover un objeto ya seleccionado o empezar a dibujar uno nuevo.
     */
    private void onMousePressed(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) return;

        Point2D mousePos = new Point2D(event.getX(), event.getY());
        Stroke selectedStroke = objectsListView.getSelectionModel().getSelectedItem();

        // Si hay un objeto seleccionado y se hace clic dentro de su área -> Activamos modo Mover
        if (selectedStroke != null) {
            Bounds bounds = selectedStroke.getBoundingBox();
            if (bounds.contains(mousePos)) {
                isDraggingObject = true;
                lastMousePos = mousePos;
                return;
            }
        }

        // Si no se está moviendo nada -> Iniciamos el dibujo de una nueva figura
        isDraggingObject = false;
        objectsListView.getSelectionModel().clearSelection();

        if (lineRadio.isSelected()) {
            currentStroke = new Stroke(Stroke.Type.LINE, "Línia " + (lineCount++), getStrokeColor(), null, getSelectedWidth());
            currentStroke.addPoint(mousePos.getX(), mousePos.getY());
            currentStroke.addPoint(mousePos.getX(), mousePos.getY());
        } else if (rectRadio.isSelected()) {
            currentStroke = new Stroke(Stroke.Type.RECTANGLE, "Rectangle " + (rectCount++), getStrokeColor(), getFillColor(), getSelectedWidth());
            currentStroke.addPoint(mousePos.getX(), mousePos.getY());
            currentStroke.addPoint(mousePos.getX(), mousePos.getY());
        } else {
            currentStroke = new Stroke(Stroke.Type.FREEHAND, "Traç lliure " + (freehandCount++), getStrokeColor(), null, getSelectedWidth());
            currentStroke.addPoint(mousePos.getX(), mousePos.getY());
        }

        redraw();
    }

    /**
     * Se ejecuta continuamente mientras se mueve el ratón con el botón pulsado.
     */
    private void onMouseDragged(MouseEvent event) {
        Point2D mousePos = new Point2D(event.getX(), event.getY());

        // Si estamos en modo Mover, desplazamos el objeto seleccionado según la diferencia de coordenadas
        if (isDraggingObject) {
            Stroke selectedStroke = objectsListView.getSelectionModel().getSelectedItem();
            if (selectedStroke != null && lastMousePos != null) {
                double deltaX = mousePos.getX() - lastMousePos.getX();
                double deltaY = mousePos.getY() - lastMousePos.getY();
                selectedStroke.translate(deltaX, deltaY);
                lastMousePos = mousePos;
                redraw();
            }
            return;
        }

        if (currentStroke == null) return;

        // Actualizamos la figura en curso (previsualización)
        if (lineRadio.isSelected() || rectRadio.isSelected()) {
            currentStroke.updateLastPoint(mousePos.getX(), mousePos.getY());
        } else {
            currentStroke.addPoint(mousePos.getX(), mousePos.getY());
        }

        redraw();
    }

    /**
     * Se ejecuta al soltar el botón del ratón. Guarda definitivamente la figura creada.
     */
    private void onMouseReleased(MouseEvent event) {
        if (isDraggingObject) {
            isDraggingObject = false;
            lastMousePos = null;
            return;
        }

        if (currentStroke == null) return;

        strokes.add(currentStroke); // Añade la figura a la lista (y al ListView)
        currentStroke = null;
        redraw();
    }

    /**
     * Elimina el objeto seleccionado en el ListView.
     */
    @FXML
    private void onDeleteSelected() {
        Stroke selected = objectsListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            strokes.remove(selected);
            objectsListView.getSelectionModel().clearSelection();
            redraw();
        }
    }

    /**
     * Redibuja todo el lienzo desde cero: fondo blanco, objetos guardados, previsualización y marco de selección.
     */
    private void redraw() {
        // 1. Limpiamos el fondo pintándolo de blanco
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // 2. Dibujamos todas las figuras guardadas en orden
        for (Stroke s : strokes) {
            s.draw(gc);
        }

        // 3. Dibujamos la figura que se está trazando actualmente (si existe)
        if (currentStroke != null) {
            currentStroke.draw(gc);
        }

        // 4. Si hay un objeto seleccionado en la lista, dibujamos su recuadro azul discontinuo
        Stroke selected = objectsListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Bounds b = selected.getBoundingBox();
            gc.save(); // Guardamos el estado del pincel para no afectar a futuros trazos
            gc.setStroke(Color.BLUE);
            gc.setLineWidth(1.5);
            gc.setLineDashes(6.0, 4.0);
            gc.strokeRect(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight());
            gc.restore(); // Restauramos el pincel normal
        }
    }
}