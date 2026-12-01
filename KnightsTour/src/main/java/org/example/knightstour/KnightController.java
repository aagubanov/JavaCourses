package org.example.knightstour;

import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;

public class KnightController
{
  @FXML
  private GridPane chessboard;

  @FXML
  public void initialize()
  {
    System.out.println("initialize вызван! chessBoard = " + chessboard);
  }
}