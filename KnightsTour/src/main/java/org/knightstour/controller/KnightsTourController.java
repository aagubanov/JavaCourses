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
import java.util.ArrayList;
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
  private final SequentialTransition animation = new SequentialTransition();

  private ChessboardView chessboardView;
  private boolean isTourLoaded = false;

  private boolean isInputMode = false;
  private final List<Position> manualTour = new ArrayList<>();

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

    btnStart.setDisable(!isTourLoaded || isRunning);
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

    if (manualTour.isEmpty())
    {
      // First field
      manualTour.add(position);
      btnClear.setDisable(false);

      chessboardView.resetBoard(position);
      chessboardView.highlightField(position, true);
      chessboardView.setFieldLabel(position, 1);
      chessboardView.drawStartPoint(position);
      showValidMoves(manualTour, position);

      return;
    }

    Position previous = manualTour.getLast();

    if (position.equals(previous))
    {
      // Repeated click on the last entered field
      manualTour.removeLast();
      btnClear.setDisable(manualTour.isEmpty());

      redrawManualTour();
      return;
    }

    if (manualTour.contains(position) || !KnightsTourModel.isMoveValid(previous, position))
    {
      // Invalid move
      return;
    }

    manualTour.add(position);

    chessboardView.initializeKnightPosition(position);
    chessboardView.highlightField(position, true);
    chessboardView.setFieldLabel(position, manualTour.size());
    chessboardView.drawMove(previous, position);
    showValidMoves(manualTour, position);
  }

  private void showValidMoves(List<Position> manualTour, Position position)
  {
    chessboardView.showValidMoves(KnightsTourModel.getAvailableMoves(manualTour, position));
  }

  private void redrawManualTour()
  {
    if (manualTour.isEmpty())
    {
      chessboardView.resetBoard(new Position(0, 0));
      chessboardView.clearValidMoves();
      knightField.setVisible(false);
      return;
    }

    Position start = manualTour.getFirst();
    chessboardView.resetBoard(start);
    chessboardView.highlightField(start, true);
    chessboardView.setFieldLabel(start, 1);
    chessboardView.drawStartPoint(start);

    for (int i = 1; i < manualTour.size(); i++)
    {
      Position previous = manualTour.get(i - 1);
      Position next = manualTour.get(i);

      chessboardView.highlightField(next, true);
      chessboardView.setFieldLabel(next, i + 1);
      chessboardView.drawMove(previous, next);
    }

    chessboardView.initializeKnightPosition(manualTour.getLast());

    if (isInputMode)
    {
      chessboardView.showValidMoves(KnightsTourModel.getAvailableMoves(manualTour, manualTour.getLast()));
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
      playTour(KnightsTourModel.getTour());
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
    chessboardView.resetBoard(KnightsTourModel.getFirstPosition());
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

    TourDialogView.showLoadDialog(owner, tours).ifPresent(selectedName ->
    {
      try {
        tourDataModel.selectByName(selectedName).ifPresent(route ->
        {
          animation.stop();
          manualTour.clear();
          KnightsTourModel.setTour(route.path());

          chessboardView.resetBoard(route.path().getFirst());
          chessboardView.clearValidMoves();

          isTourLoaded = true;
          updateButtonStates(animation.getStatus());

          btnClear.setDisable(false);
          btnSave.setDisable(false);
        });
      }
      catch (SQLException e)
      {
        TourDialogView.showAlert(owner, Alert.AlertType.ERROR, "Ошибка загрузки", "Не удалось загрузить маршрут: " + e.getMessage());
      }
    });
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

    if (manualTour.isEmpty())
    {
      chessboardView.resetBoard(new Position(0, 0));
      knightField.setVisible(false);
      chessboardView.clearValidMoves();
    }
    else
    {
      redrawManualTour();
    }

    btnInput.setText("Готово");
    btnClear.setDisable(manualTour.isEmpty());

    btnStart.setDisable(true);
    btnPause.setDisable(true);
    btnStop.setDisable(true);
    btnLoad.setDisable(true);
    btnSave.setDisable(true);
  }

  private void finalizeInput()
  {
    isInputMode = false;
    btnInput.setText("Ввести");
    btnLoad.setDisable(false);
    chessboardView.clearValidMoves();

    if (!manualTour.isEmpty())
    {
      KnightsTourModel.setTour(List.copyOf(manualTour));

      isTourLoaded = true;
      btnClear.setDisable(false);
      btnSave.setDisable(false);
    }
    else
    {
      isTourLoaded = false;
      btnClear.setDisable(true);
      btnSave.setDisable(true);
    }

    updateButtonStates(animation.getStatus());
  }

  @FXML
  private void onClearClick()
  {
    animation.stop();

    manualTour.clear();
    KnightsTourModel.setTour(List.of());

    chessboardView.resetBoard(new Position(0, 0));
    knightField.setVisible(false);
    chessboardView.clearValidMoves();

    btnClear.setDisable(true);
    btnSave.setDisable(true);

    if (!isInputMode)
    {
      isTourLoaded = false;
      updateButtonStates(animation.getStatus());
    }
  }

  @FXML
  private void onSaveClick()
  {
    Window owner = btnSave.getScene().getWindow();
    List<Position> currentTour = KnightsTourModel.getTour();

    TourDialogView.showSaveDialog(owner, currentTour, name -> nameExists(owner, name))
      .ifPresent(tour ->
      {
        try
        {
          tourDataModel.save(tour);
          TourDialogView.showAlert(owner, Alert.AlertType.INFORMATION, "Успешно", "Маршрут \"" + tour.name() + "\" сохранён.");
        }
        catch (SQLException e)
        {
          TourDialogView.showAlert(owner, Alert.AlertType.ERROR, "Ошибка базы данных", "Не удалось сохранить маршрут: " + e.getMessage());
        }
      });
  }

  private boolean nameExists(Window owner, String name)
  {
    try
    {
      return tourDataModel.existsByName(name);
    }
    catch (SQLException e)
    {
      TourDialogView.showAlert(owner, Alert.AlertType.ERROR, "Ошибка проверки","Не удалось проверить имя в БД: " + e.getMessage());
      return true;
    }
  }
}