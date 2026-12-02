package org.knightstour;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.List;
import java.util.Objects;

public class KnightController
{
  private static final int BOARD_DIMENSION = 8;
  private static final double DEFAULT_CELL_SIZE = 60;

  private double cellSize;

  public static final List<Position> KnightsTourFromA1 = List.of(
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

  private final Region[][] maskedFields = new Region[BOARD_DIMENSION][BOARD_DIMENSION];
  private final Label[][] moveLabels = new Label[BOARD_DIMENSION][BOARD_DIMENSION];

  @FXML
  public GridPane mask;

  @FXML
  private GridPane chessboard;

  @FXML
  private StackPane knightField;

  @FXML
  public void initialize()
  {
    cellSize = readCellSize();

    initializeMasks();
    initializeLabels();
    initializeKnightPosition(7, 0);

    playRoute(KnightsTourFromA1, 500, 500);
  }

  private double readCellSize()
  {
    return
      !chessboard.getColumnConstraints().isEmpty() ?
      chessboard.getColumnConstraints().getFirst() .getPrefWidth() :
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

        maskedFields[row][column] = fieldMask;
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
            moveLabels[row][column] = label;
            break;
          }
        }
      }
    }
  }

  public void initializeKnightPosition(int row, int col)
  {
    knightField.setTranslateX(col * cellSize);
    knightField.setTranslateY(row * cellSize);
  }

  private void playRoute(List<Position> tour, double delayMs, double moveMs)
  {
    Position start = tour.getFirst();
    initializeKnightPosition(start.row(), start.column());

    SequentialTransition animation = new SequentialTransition();

    PauseTransition initialDelay = new PauseTransition(Duration.millis(delayMs));
    initialDelay.setOnFinished(e ->
    {
      setMaskVisibility(start.row(), start.column(), true);
      setFieldLabel(start.row(), start.column(), String.valueOf(1));
    });

    animation.getChildren().add(initialDelay);

    for (int i = 1; i < tour.size(); i++)
    {
      Position next = tour.get(i);
      String moveNumber = String.valueOf(i + 1);

      TranslateTransition move = new TranslateTransition(Duration.millis(moveMs), knightField);
      move.setToX(next.column() * cellSize);
      move.setToY(next.row() * cellSize);

      PauseTransition delay = new PauseTransition(Duration.millis(delayMs));
      delay.setOnFinished(e ->
      {
        setMaskVisibility(next.row(), next.column(), true);
        setFieldLabel(next.row(), next.column(), moveNumber);
      });

      animation.getChildren().addAll(move, delay);
    }

    animation.play();
  }

  private void setMaskVisibility(int row, int column, boolean isVisible)
  {
    maskedFields[row][column].setVisible(isVisible);
  }

  private void setFieldLabel(int row, int column, String text)
  {
    moveLabels[row][column].setText(text);
  }
}