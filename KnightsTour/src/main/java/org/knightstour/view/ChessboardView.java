package org.knightstour.view;

import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import org.knightstour.model.Position;

import java.util.Objects;

import static org.knightstour.model.KnightsTourModel.BOARD_DIMENSION;

public class ChessboardView
{
  private static final double DEFAULT_CELL_SIZE = 60;

  private static final String START_DOT_STYLE = "route-start-dot";
  private static final String DOT_STYLE = "route-dot";
  private static final String LINE_STYLE = "route-line";

  private final GridPane chessboard;
  private final GridPane mask;
  private final Pane routeOverlay;
  private final StackPane knightField;

  private final Region[][] fieldMasks = new Region[BOARD_DIMENSION][BOARD_DIMENSION];
  private final Label[][] fieldLabels = new Label[BOARD_DIMENSION][BOARD_DIMENSION];

  private final double cellSize;
  private final BooleanProperty numbersVisible = new SimpleBooleanProperty();

  public ChessboardView(GridPane chessboard, GridPane mask, StackPane knightField, Pane routeOverlay)
  {
    this.chessboard = chessboard;
    this.mask = mask;
    this.routeOverlay = routeOverlay;
    this.knightField = knightField;

    cellSize = readCellSize();

    initializeMasks();
    initializeLabels();
    setupNumbersVisibilityListener();
  }

  private double readCellSize()
  {
    return
      !chessboard.getColumnConstraints().isEmpty() ?
      chessboard.getColumnConstraints().getFirst().getPrefWidth() :
      DEFAULT_CELL_SIZE;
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

  private void setupNumbersVisibilityListener()
  {
    numbersVisible.addListener((obs, oldVal, isVisible) ->
    {
      for (int row = 0; row < BOARD_DIMENSION; row++)
      {
        for (int column = 0; column < BOARD_DIMENSION; column++)
        {
          fieldLabels[row][column].setVisible(isVisible);
        }
      }
    });
  }

  public void resetBoard(Position start)
  {
    for (int row = 0; row < BOARD_DIMENSION; row++)
    {
      for (int column = 0; column < BOARD_DIMENSION; column++)
      {
        fieldMasks[row][column].setVisible(false);
        fieldLabels[row][column].setText("");
      }
    }

    routeOverlay.getChildren().clear();
    initializeKnightPosition(start);
  }

  public void initializeKnightPosition(Position start)
  {
    knightField.setTranslateX(start.column() * cellSize);
    knightField.setTranslateY(start.row() * cellSize);
    knightField.setVisible(true);
  }

  public TranslateTransition move(Position target, Duration duration)
  {
    TranslateTransition transition = new TranslateTransition(duration, knightField);
    transition.setToX(target.column() * cellSize);
    transition.setToY(target.row() * cellSize);
    return transition;
  }

  public void setMaskColor(Color selectedColor)
  {
    int redChannel = (int)(selectedColor.getRed() * 255);
    int greenChannel = (int)(selectedColor.getGreen() * 255);
    int blueChannel = (int)(selectedColor.getBlue() * 255);

    String hexColor = String.format("#%02X%02X%02X", redChannel, greenChannel, blueChannel);
    mask.setStyle("-mask-color: " + hexColor + ";");
  }

  public void highlightCell(Position position, boolean isVisible)
  {
    fieldMasks[position.row()][position.column()].setVisible(isVisible);
  }

  public void setFieldLabel(Position position, int number)
  {
    Label label = fieldLabels[position.row()][position.column()];
    label.setText(String.valueOf(number));
    label.setVisible(numbersVisible.get());
  }

  public void drawStartPoint(Position start)
  {
    drawDot(start.row(), start.column(), START_DOT_STYLE);
  }

  public void drawMove(Position from, Position to)
  {
    drawLine(from.row(), from.column(), to.row(), to.column());
    drawDot(to.row(), to.column(), DOT_STYLE);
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
    routeOverlay.getChildren().addFirst(line);
  }

  private void drawDot(int row, int column, String styleClass)
  {
    double halfSize = cellSize / 2.0;
    double centerX = column * cellSize + halfSize;
    double centerY = row * cellSize + halfSize;

    Circle dot = new Circle(centerX, centerY, 1.0);
    dot.getStyleClass().add(styleClass);
    routeOverlay.getChildren().addFirst(dot);
  }

  public BooleanProperty maskVisibleProperty()
  {
    return mask.visibleProperty();
  }

  public BooleanProperty routeVisibleProperty()
  {
    return routeOverlay.visibleProperty();
  }

  public BooleanProperty numbersVisibleProperty()
  {
    return numbersVisible;
  }
}