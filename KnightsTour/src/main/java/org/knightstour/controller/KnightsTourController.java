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
  private Slider sldStepTime;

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
  public Button btnLoad;

  @FXML
  public Button btnInput;

  @FXML
  public Button btnSave;

  private final TourDataModel tourDataModel = new TourDataModel();
  private final SequentialTransition animation = new SequentialTransition();

  private ChessboardView chessboardView;
  private boolean isTourLoaded = false;

  @FXML
  public void initialize()
  {
    chessboardView = new ChessboardView(chessboard, mask, knightField, tourOverlay);
    setupControls();
    bindAnimationButtons(animation);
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

    chessboardView.maskVisibleProperty().bind(chkHighlightFields.selectedProperty());
    clpMask.disableProperty().bind(chkHighlightFields.selectedProperty().not());

    clpMask.valueProperty().addListener((obs, oldColor, newColor) -> chessboardView.setMaskColor(newColor));
    clpMask.setValue(DEFAULT_MASK_COLOR);

    chessboardView.numbersVisibleProperty().bind(chkShowNumbers.selectedProperty());
    chessboardView.tourVisibleProperty().bind(chkDrawLines.selectedProperty());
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
      chessboardView.highlightCell(start, true);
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
        chessboardView.highlightCell(next, true);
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
          KnightsTourModel.setTour(route.path());
          chessboardView.resetBoard(route.path().getFirst());

          isTourLoaded = true;
          updateButtonStates(animation.getStatus());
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