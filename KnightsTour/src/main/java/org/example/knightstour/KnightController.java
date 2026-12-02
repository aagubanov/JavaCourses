package org.example.knightstour;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.Objects;

public class KnightController
{
  private static final int BOARD_DIMENSION = 8;
  private static final int CELL_SIZE = 60;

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
    initializeMask();
    initializeKnightPosition(7, 0);

    moveKnight(6, 2, () -> System.out.println("Конь успешно приземлился на c2!"));
  }

  private void initializeMask()
  {
    for (Node node : mask.getChildren())
    {
      if (node instanceof Region fieldMask)
      {
        Integer columnIndex = GridPane.getColumnIndex(fieldMask);
        Integer rowIndex = GridPane.getRowIndex(fieldMask);
        int column = Objects.requireNonNullElse(GridPane.getColumnIndex(fieldMask), 0);
        int row = Objects.requireNonNullElse(GridPane.getRowIndex(fieldMask), 0);

        maskedFields[row][column] = mask;
      }
    }
  }

  public void initializeKnightPosition(int row, int col)
  {
    knightField.setTranslateX(col * CELL_SIZE);
    knightField.setTranslateY(row * CELL_SIZE);
  }

  public void moveKnight(int targetRow, int targetColumn, Runnable onFinished)
  {
    TranslateTransition transition = new TranslateTransition(Duration.millis(600), knightField);
    transition.setDelay(Duration.millis(1000));

    transition.setToX(targetColumn * CELL_SIZE);
    transition.setToY(targetRow * CELL_SIZE);

    transition.setOnFinished(event ->
    {
      if (onFinished != null)
      {
        onFinished.run();
      }
    });

    transition.play();
  }
}