package org.knightstour;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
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

  public static final List<Position> FULL_TOUR_FROM_A1 = List.of(
    new Position(7, 0), new Position(5, 1), new Position(7, 2), new Position(6, 0),
    new Position(4, 1), new Position(2, 0), new Position(0, 1), new Position(1, 3),
    new Position(0, 5), new Position(1, 7), new Position(3, 6), new Position(5, 7),
    new Position(7, 6), new Position(6, 4), new Position(5, 6), new Position(7, 7),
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

    initializeMask();
    initializeKnightPosition(7, 0);

    moveKnight(6, 2, () -> System.out.println("Конь успешно приземлился на c2!"));
  }

  private double readCellSize()
  {
    return
      !chessboard.getColumnConstraints().isEmpty() ?
      chessboard.getColumnConstraints().getFirst() .getPrefWidth() :
      DEFAULT_CELL_SIZE;
  }

  private void initializeMask()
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

  public void initializeKnightPosition(int row, int col)
  {
    knightField.setTranslateX(col * cellSize);
    knightField.setTranslateY(row * cellSize);
  }

  public void moveKnight(int targetRow, int targetColumn, Runnable onFinished)
  {
    PauseTransition initialDelay = new PauseTransition(Duration.millis(1000));
    System.out.println("Маска [" + 7 + "," + 0 + "] -> visible=" + true + ", node=" + maskedFields[7][0]);
    initialDelay.setOnFinished(event -> maskedFields[7][0].setVisible(true));
    System.out.println("Маска [" + 7 + "," + 0 + "] -> visible=" + true + ", node=" + maskedFields[7][0]);

    TranslateTransition move = new TranslateTransition(Duration.millis(600), knightField);

    move.setToX(targetColumn * cellSize);
    move.setToY(targetRow * cellSize);

    move.setOnFinished(event ->
    {
      if (onFinished != null)
      {
        onFinished.run();
      }
    });

    SequentialTransition sequence = new SequentialTransition(initialDelay, move);
    sequence.play();
  }
}