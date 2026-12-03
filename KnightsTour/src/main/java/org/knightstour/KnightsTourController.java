package org.knightstour;

import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;

import java.util.List;
import java.util.Objects;

public class KnightsTourController
{
  private static final int BOARD_DIMENSION = 8;
  private static final double DEFAULT_CELL_SIZE = 60;
  private static final double DEFAULT_MOVE_TIME = 500.0;

  private static final Color DEFAULT_MASK_COLOR = Color.rgb(220, 20, 20);
  private static final String START_DOT_STYLE = "route-start-dot";
  private static final String DOT_STYLE  = "route-dot";
  private static final String LINE_STYLE = "route-line";

  private double cellSize;

  private static final List<Position> KnightsTourFromA1 = List.of(
    new Position(7, 0), new Position(5, 1), new Position(7, 2), new Position(6, 0),
    new Position(4, 1), new Position(2, 0), new Position(0, 1), new Position(1, 3),
    new Position(0, 5), new Position(1, 7), new Position(3, 6), new Position(5, 7),
    new Position(7, 6), new Position(6, 4), new Position(5, 6), new Position(7, 7),
    new Position(6, 5), new Position(7, 3), new Position(6, 1), new Position(4, 0),
    new Position(2, 1), new Position(0, 0), new Position(1, 2), new Position(0, 4),
    new Position(1, 6), new Position(3, 7), new Position(2, 5), new Position(0, 6),
    new Position(2, 7), new Position(4, 6), new Position(6, 7), new Position(7, 5),
    new Position(6, 3), new Position(7, 1), new Position(5, 2), new Position(4, 4),
    new Position(3, 2), new Position(2, 4), new Position(0, 3), new Position(1, 1),
    new Position(3, 0), new Position(2, 2), new Position(1, 0), new Position(0, 2),
    new Position(1, 4), new Position(3, 3), new Position(4, 5), new Position(5, 3),
    new Position(7, 4), new Position(6, 6), new Position(4, 7), new Position(5, 5),
    new Position(4, 3), new Position(3, 5), new Position(5, 4), new Position(6, 2),
    new Position(5, 0), new Position(3, 1), new Position(2, 3), new Position(4, 2),
    new Position(3, 4), new Position(1, 5), new Position(0, 7), new Position(2, 6)
  );

  private static final Position START_POSITION = KnightsTourFromA1.getFirst();

  private final Region[][] fieldMasks = new Region[BOARD_DIMENSION][BOARD_DIMENSION];
  private final Label[][] fieldLabels = new Label[BOARD_DIMENSION][BOARD_DIMENSION];

  SequentialTransition animation = new SequentialTransition();

  @FXML
  public Button btnStart;

  @FXML
  public Button btnPause;

  @FXML
  public Button btnStop;

  @FXML
  public Label lblStepTime;

  @FXML
  public Slider sldStepTime;

  @FXML
  public CheckBox chkHighlightFields;

  @FXML
  public ColorPicker clpMask;

  @FXML
  public CheckBox chkShowNumbers;

  @FXML
  public CheckBox chkDrawLines;

  @FXML
  public GridPane mask;

  @FXML
  public GridPane chessboard;

  @FXML
  public StackPane knightField;

  @FXML
  public Pane overlay;

  @FXML
  public void initialize()
  {
    cellSize = readCellSize();
    setupControls();
    bindAnimationButtons(animation);
    initializeArrays();
  }

  private double readCellSize()
  {
    return
      !chessboard.getColumnConstraints().isEmpty() ?
      chessboard.getColumnConstraints().getFirst() .getPrefWidth() :
      DEFAULT_CELL_SIZE;
  }

  private void setupControls()
  {
    sldStepTime.valueProperty().addListener((obs, oldVal, newVal) ->
    {
      double stepDuration = newVal.doubleValue();
      lblStepTime.setText(String.format("Время на ход: %d мс", (int)stepDuration));
      animation.setRate(DEFAULT_MOVE_TIME / stepDuration);
    });

    animation.setRate(DEFAULT_MOVE_TIME / sldStepTime.getValue());

    mask.visibleProperty().bind(chkHighlightFields.selectedProperty());
    clpMask.disableProperty().bind(chkHighlightFields.selectedProperty().not());

    clpMask.setValue(DEFAULT_MASK_COLOR);
    updateMaskColor(DEFAULT_MASK_COLOR);
    clpMask.valueProperty().addListener((obs, oldColor, newColor) -> updateMaskColor(newColor));

    chkShowNumbers.selectedProperty().addListener((obs, oldVal, isSelected) -> updateLabelsVisibility(isSelected));
    chkDrawLines.selectedProperty().addListener((obs, oldVal, isSelected) -> updateRouteVisibility(isSelected));
  }

  private void updateMaskColor(Color selectedColor)
  {
    int redChannel = (int)(selectedColor.getRed() * 255);
    int greenChannel = (int)(selectedColor.getGreen() * 255);
    int blueChannel = (int)(selectedColor.getBlue() * 255);

    String hexColor = String.format("#%02X%02X%02X", redChannel, greenChannel, blueChannel);
    mask.setStyle("-mask-color: " + hexColor + ";");
  }

  private void updateLabelsVisibility(boolean isVisible)
  {
    for (int row = 0; row < BOARD_DIMENSION; row++)
    {
      for (int column = 0; column < BOARD_DIMENSION; column++)
      {
        fieldLabels[row][column].setVisible(isVisible);
      }
    }
  }

  private void updateRouteVisibility(boolean isVisible)
  {
    for (Node node : overlay.getChildren())
    {
      if (node != knightField)
      {
        node.setVisible(isVisible);
      }
    }
  }

  private void initializeArrays()
  {
    initializeMasks();
    initializeLabels();
  }

  private void initializeMasks()
  {
    for (Node node : mask.getChildren())
    {
      if (node instanceof Region fieldMask)
      {
        int column = Objects.requireNonNullElse(GridPane.getColumnIndex(fieldMask), 0);
        int row = Objects.requireNonNullElse(GridPane.getRowIndex(fieldMask), 0);

        fieldMasks[row][column] = fieldMask;
      }
    }
  }

  private void initializeLabels()
  {
    for (Node node : chessboard.getChildren())
    {
      if (node instanceof StackPane cell)
      {
        int column = Objects.requireNonNullElse(GridPane.getColumnIndex(cell), 0);
        int row = Objects.requireNonNullElse(GridPane.getRowIndex(cell), 0);

        for (Node child : cell.getChildren())
        {
          if (child instanceof Label label)
          {
            fieldLabels[row][column] = label;
            break;
          }
        }
      }
    }
  }

  private void playRoute(List<Position> tour)
  {
    Position start = tour.getFirst();
    initializeKnightPosition();

    double moveTime = DEFAULT_MOVE_TIME;
    PauseTransition initialDelay = new PauseTransition(Duration.millis(moveTime));

    initialDelay.setOnFinished(e ->
    {
      int column = start.column();
      int row = start.row();

      setMaskVisibility(row, column, true);
      setFieldLabel(row, column, String.valueOf(1));
      drawDot(row, column, START_DOT_STYLE);
    });

    animation.getChildren().clear();
    animation.getChildren().add(initialDelay);

    for (int i = 1; i < tour.size(); i++)
    {
      Position previous = tour.get(i-1);
      Position next = tour.get(i);
      String fieldNumber = String.valueOf(i + 1);

      TranslateTransition move = new TranslateTransition(Duration.millis(moveTime), knightField);
      move.setToX(next.column() * cellSize);
      move.setToY(next.row() * cellSize);

      PauseTransition delay = new PauseTransition(Duration.millis(moveTime));
      delay.setOnFinished(e ->
      {
        int column = next.column();
        int row = next.row();

        setMaskVisibility(row, column, true);
        setFieldLabel(row, column, fieldNumber);
        drawLine(previous.row(), previous.column(), row, column);
        drawDot(row, column, DOT_STYLE);
      });

      animation.getChildren().addAll(move, delay);
    }

    animation.play();
  }

  public void initializeKnightPosition()
  {
    knightField.setTranslateX(START_POSITION.column() * cellSize);
    knightField.setTranslateY(START_POSITION.row() * cellSize);
    knightField.setVisible(true);
  }

  private void setMaskVisibility(int row, int column, boolean isVisible)
  {
    fieldMasks[row][column].setVisible(isVisible);
  }

  private void setFieldLabel(int row, int column, String text)
  {
    Label label = fieldLabels[row][column];
    label.setText(text);
    label.setVisible(chkShowNumbers.isSelected());
  }

  private void drawLine(int fromRow, int fromColumn, int toRow, int toColumn)
  {
    double halfSize = cellSize / 2;

    double startX = fromColumn * cellSize + halfSize;
    double startY = fromRow * cellSize + halfSize;
    double endX = toColumn * cellSize + halfSize;
    double endY = toRow * cellSize + halfSize;

    Line line = new Line(startX, startY, endX, endY);
    line.getStyleClass().add(LINE_STYLE);
    line.setVisible(chkDrawLines.isSelected());

    overlay.getChildren().addFirst(line);
  }

  private void drawDot(int row, int column, String styleClass)
  {
    double halfSize = cellSize / 2.0;
    double centerX = column * cellSize + halfSize;
    double centerY = row * cellSize + halfSize;

    Circle dot = new Circle(centerX, centerY, 1.0);
    dot.getStyleClass().add(styleClass);
    dot.setVisible(chkDrawLines.isSelected());

    overlay.getChildren().addFirst(dot);
  }

  @FXML
  private void onStartClick()
  {
    if (animation.getStatus() == Animation.Status.PAUSED)
    {
      animation.play();
    }
    else
    {
      playRoute(KnightsTourFromA1);
    }
  }

  @FXML
  private void onPauseClick()
  {
    if (animation.getStatus() == Animation.Status.RUNNING)
    {
      animation.pause();
    }
  }

  @FXML
  private void onStopClick()
  {
    animation.stop();

    resetFieldMasks();
    resetFieldLabels();
    resetAllLines();
    initializeKnightPosition();
    updateButtonStates(Animation.Status.STOPPED);
  }

  private void bindAnimationButtons(Animation animation)
  {
    animation.statusProperty().addListener((obs, oldStatus, newStatus) -> updateButtonStates(newStatus));
    updateButtonStates(animation.getStatus());
  }

  private void updateButtonStates(Animation.Status status)
  {
    boolean isRunning = (status == Animation.Status.RUNNING);
    boolean isPaused  = (status == Animation.Status.PAUSED);

    btnStart.setDisable(isRunning);
    btnPause.setDisable(!isRunning);
    btnStop.setDisable(!isRunning && !isPaused);

    btnStart.getTooltip().setText(isPaused ? "Продолжить" : "Старт");
  }

  private void resetFieldMasks()
  {
    for (int row = 0; row < BOARD_DIMENSION; row++)
    {
      for (int column = 0; column < BOARD_DIMENSION; column++)
      {
        setMaskVisibility(row, column, false);
      }
    }
  }

  private void resetFieldLabels()
  {
    for (int row = 0; row < BOARD_DIMENSION; row++)
    {
      for (int column = 0; column < BOARD_DIMENSION; column++)
      {
        setFieldLabel(row, column, "");
      }
    }
  }

  private void resetAllLines()
  {
    overlay.getChildren().removeIf(node -> node != knightField);
  }
}