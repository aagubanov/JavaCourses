package org.knightstour.controller;

import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Window;
import javafx.util.Duration;
import org.knightstour.datamodel.TourDataModel;
import org.knightstour.datamodel.TourRecord;
import org.knightstour.model.KnightsTourModel;
import org.knightstour.model.Position;
import org.knightstour.view.ChessboardView;
import org.knightstour.view.TourDialogView;

import java.sql.SQLException;
import java.util.List;

public class KnightsTourController
{
  private static final double DEFAULT_MOVE_TIME = 500.0;
  private static final Color DEFAULT_MASK_COLOR = Color.rgb(220, 20, 20);

  @FXML
  private Button btnStart;

  @FXML
  private Button btnPause;

  @FXML
  private Button btnStop;

  @FXML
  private Label lblStepTime;

  @FXML
  private Slider sldMoveTime;

  @FXML
  private CheckBox chkHighlightFields;

  @FXML
  private ColorPicker clpMask;

  @FXML
  private CheckBox chkShowNumbers;

  @FXML
  private CheckBox chkDrawLines;

  @FXML
  private GridPane chessboard;

  @FXML
  private GridPane mask;

  @FXML
  private Pane tourOverlay;

  @FXML
  private StackPane knightField;

  @FXML
  private Button btnLoad;

  @FXML
  private Button btnInput;

  @FXML
  private Button btnSave;

  @FXML
  private Button btnClear;

  private final TourDataModel tourDataModel = new TourDataModel();
  private final KnightsTourModel knightsTourModel = new KnightsTourModel();

  private final SequentialTransition animation = new SequentialTransition();
  private ChessboardView chessboardView;

  private boolean isInputMode = false;
  private String currentTourName = "";

  @FXML
  public void initialize()
  {
    chessboardView = new ChessboardView(chessboard, mask, knightField, tourOverlay);
    setupControls();

    bindAnimationButtons(animation);
    bindFieldClickHandlers();
  }

  private void setupControls()
  {
    sldMoveTime.valueProperty().addListener((obs, oldVal, newVal) ->
    {
      double stepDuration = newVal.doubleValue();
      lblStepTime.setText(String.format("Время на ход: %d мс", (int)stepDuration));
      animation.setRate(DEFAULT_MOVE_TIME / stepDuration);
    });

    animation.setRate(DEFAULT_MOVE_TIME / sldMoveTime.getValue());

    chessboardView.maskVisibleProperty().bind(chkHighlightFields.selectedProperty());
    clpMask.disableProperty().bind(chkHighlightFields.selectedProperty().not());

    clpMask.valueProperty().addListener((obs, oldColor, newColor) -> chessboardView.setMaskColor(newColor));
    clpMask.setValue(DEFAULT_MASK_COLOR);

    chessboardView.numbersVisibleProperty().bind(chkShowNumbers.selectedProperty());
    chessboardView.tourVisibleProperty().bind(chkDrawLines.selectedProperty());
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

    btnStart.setDisable(knightsTourModel.isEmpty() || isRunning);
    btnPause.setDisable(!isRunning);
    btnStop.setDisable(!isRunning && !isPaused);

    btnStart.getTooltip().setText(isPaused ? "Продолжить" : "Старт");
  }

  private void bindFieldClickHandlers()
  {
    for (javafx.scene.Node node : chessboard.getChildren())
    {
      if (node instanceof StackPane field)
      {
        Integer row = GridPane.getRowIndex(field);
        Integer column = GridPane.getColumnIndex(field);

        if (row != null && column != null)
        {
          field.setOnMouseClicked(event -> handleFieldClick(new Position(row, column)));
        }
      }
    }
  }

  private void handleFieldClick(Position position)
  {
    if (!isInputMode)
    {
      return;
    }

    if (knightsTourModel.isEmpty())
    {
      // First field
      knightsTourModel.tryAddMove(position);
      btnClear.setDisable(false);

      chessboardView.resetBoard(position);
      chessboardView.highlightField(position, true);
      chessboardView.setFieldLabel(position, 1);
      chessboardView.drawStartPoint(position);
      showValidMoves();

      return;
    }

    Position previous = knightsTourModel.getLastPosition();

    if (position.equals(previous))
    {
      // Repeated click on the last entered field
      knightsTourModel.removeLastMove();
      btnClear.setDisable(knightsTourModel.isEmpty());

      redrawManualTour();
      return;
    }

    if (!knightsTourModel.tryAddMove(position))
    {
      // Invalid move
      return;
    }

    chessboardView.initializeKnightPosition(position);
    chessboardView.highlightField(position, true);
    chessboardView.setFieldLabel(position, knightsTourModel.size());
    chessboardView.drawMove(previous, position);
    showValidMoves();
  }

  private void showValidMoves()
  {
    chessboardView.showValidMoves(knightsTourModel.getAvailableMoves());
  }

  private void redrawManualTour()
  {
    if (knightsTourModel.isEmpty())
    {
      resetBoardAndState();
      return;
    }

    Position start = knightsTourModel.getFirstPosition();
    chessboardView.resetBoard(start);
    chessboardView.highlightField(start, true);
    chessboardView.setFieldLabel(start, 1);
    chessboardView.drawStartPoint(start);

    List<Position> tour = knightsTourModel.getTour();
    for (int i = 1; i < knightsTourModel.size(); i++)
    {
      Position previous = tour.get(i - 1);
      Position next = tour.get(i);

      chessboardView.highlightField(next, true);
      chessboardView.setFieldLabel(next, i + 1);
      chessboardView.drawMove(previous, next);
    }

    chessboardView.initializeKnightPosition(knightsTourModel.getLastPosition());

    if (isInputMode)
    {
      chessboardView.showValidMoves(knightsTourModel.getAvailableMoves());
    }
  }

  private void playTour(List<Position> tour)
  {
    Position start = tour.getFirst();

    animation.getChildren().clear();
    chessboardView.resetBoard(start);

    Duration moveTime = Duration.millis(DEFAULT_MOVE_TIME * 0.5);
    PauseTransition initialDelay = new PauseTransition(moveTime);

    initialDelay.setOnFinished(e ->
    {
      chessboardView.highlightField(start, true);
      chessboardView.setFieldLabel(start, 1);
      chessboardView.drawStartPoint(start);
    });

    animation.getChildren().add(initialDelay);

    for (int i = 1; i < tour.size(); i++)
    {
      Position previous = tour.get(i-1);
      Position next = tour.get(i);
      int fieldNumber = i + 1;

      TranslateTransition move = chessboardView.move(next, moveTime);
      PauseTransition delay = new PauseTransition(moveTime);

      delay.setOnFinished(e ->
      {
        chessboardView.highlightField(next, true);
        chessboardView.setFieldLabel(next, fieldNumber);
        chessboardView.drawMove(previous, next);
      });

      animation.getChildren().addAll(move, delay);
    }

    animation.play();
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
      playTour(knightsTourModel.getTour());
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
    chessboardView.resetBoard(knightsTourModel.getFirstPosition());
    updateButtonStates(Animation.Status.STOPPED);
  }

  @FXML
  private void onLoadClick()
  {
    Window owner = btnLoad.getScene().getWindow();
    List<TourRecord> tours;

    try
    {
      tours = tourDataModel.selectAll();
    }
    catch (SQLException e)
    {
      TourDialogView.showAlert(owner, Alert.AlertType.ERROR, "Ошибка базы данных", "Не удалось получить список маршрутов: " + e.getMessage());
      return;
    }

    TourDialogView.showLoadDialog(owner, tours).ifPresent(this::setTourState);
  }

  private void resetBoardAndState()
  {
    animation.stop();
    chessboardView.clearValidMoves();

    boolean isEmpty = knightsTourModel.isEmpty();
    if (isEmpty)
    {
      chessboardView.resetBoard(new Position(0, 0));
      knightField.setVisible(false);
    }
    else
    {
      chessboardView.resetBoard(knightsTourModel.getFirstPosition());
    }

    btnClear.setDisable(isEmpty);
    btnSave.setDisable(isEmpty);

    if (!isInputMode)
    {
      updateButtonStates(animation.getStatus());
    }
  }

  @FXML
  private void onInputClick()
  {
    if (!isInputMode)
    {
      enterInputMode();
    }
    else
    {
      finalizeInput();
    }
  }

  private void enterInputMode()
  {
    animation.stop();
    isInputMode = true;

    if (knightsTourModel.isEmpty() || knightsTourModel.isComplete())
    {
      setTourState(null);
    }
    else
    {
      redrawManualTour();
    }

    btnInput.setText("Готово");
    btnClear.setDisable(knightsTourModel.isEmpty());

    btnStart.setDisable(true);
    btnPause.setDisable(true);
    btnStop.setDisable(true);
    btnLoad.setDisable(true);
    btnSave.setDisable(true);
  }

  private void setTourState(TourRecord tourRecord)
  {
    if (tourRecord == null || tourRecord.path().isEmpty())
    {
      knightsTourModel.clear();
      currentTourName = "";
    }
    else
    {
      knightsTourModel.setTour(tourRecord.path());
      currentTourName = tourRecord.name();
    }

    resetBoardAndState();
  }

  private void finalizeInput()
  {
    isInputMode = false;
    btnInput.setText("Ввести");
    btnLoad.setDisable(false);
    chessboardView.clearValidMoves();

    boolean isEmpty = knightsTourModel.isEmpty();
    btnClear.setDisable(isEmpty);
    btnSave.setDisable(isEmpty);

    updateButtonStates(animation.getStatus());
  }

  @FXML
  private void onClearClick()
  {
    setTourState(null);
  }

  @FXML
  private void onSaveClick()
  {
    Window owner = btnSave.getScene().getWindow();
    List<Position> currentTour = knightsTourModel.getTour();

    TourDialogView.showSaveDialog(owner, currentTour, currentTourName, tour ->
    {
      try
      {
        tourDataModel.save(tour);
        currentTourName = tour.name();
        TourDialogView.showAlert(owner, Alert.AlertType.INFORMATION, "Успешно", "Маршрут \"" + tour.name() + "\" сохранён.");
        return true;
      }
      catch (SQLException e)
      {
        TourDialogView.showAlert(owner, Alert.AlertType.ERROR, "Ошибка базы данных", "Не удалось сохранить маршрут: " + e.getMessage());
        return false;
      }
    });
  }
}