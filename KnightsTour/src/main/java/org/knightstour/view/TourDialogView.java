package org.knightstour.view;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;
import org.knightstour.model.KnightsTourModel;
import org.knightstour.model.Position;
import org.knightstour.datamodel.TourRecord;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class TourDialogView
{
  private static final String ERROR_STYLE = "error-label";
  private static final String SAVE_DIALOG_STYLE = "save-dialog";
  private static final String ACTION_BUTTON_STYLE ="action-button";

  public static Optional<TourRecord> showSaveDialog(Window owner, List<Position> currentTour, Predicate<String> isNameTaken)
  {
    ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
    Dialog<TourRecord> dialog = createStyledDialog(owner, "Сохранение маршрута","Укажите название и свойства маршрута", saveButtonType);

    TextField txtName = new TextField();
    txtName.setPromptText("Например: Мой любимый обход");
    txtName.setPrefWidth(260);

    boolean isClosed = KnightsTourModel.isClosed(currentTour);
    boolean isSymmetric = KnightsTourModel.isSymmetric(currentTour);

    CheckBox chkClosed = new CheckBox("Замкнутый маршрут");
    chkClosed.setSelected(isClosed);
    chkClosed.setDisable(true);
    chkClosed.getStyleClass().add("readonly-checkbox");

    CheckBox chkSymmetric = new CheckBox("Симметричный маршрут");
    chkSymmetric.setSelected(isSymmetric);
    chkSymmetric.setDisable(true);
    chkSymmetric.getStyleClass().add("readonly-checkbox");

    Label lblError = new Label();
    lblError.getStyleClass().add(ERROR_STYLE);
    lblError.setVisible(false);
    lblError.setManaged(false);

    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(12);
    grid.add(new Label("Название:"), 0, 0);
    grid.add(txtName, 1, 0);
    grid.add(chkClosed, 1, 1);
    grid.add(chkSymmetric, 1, 2);
    grid.add(lblError, 0, 3, 2, 1);

    DialogPane dialogPane = dialog.getDialogPane();
    dialogPane.setContent(grid);

    Button saveButton = (Button)dialogPane.lookupButton(saveButtonType);
    saveButton.setDisable(true);

    txtName.textProperty().addListener((obs, oldVal, newVal) ->
    {
      saveButton.setDisable(newVal == null || newVal.trim().isEmpty());
      lblError.setVisible(false);
      lblError.setManaged(false);
    });

    saveButton.addEventFilter(ActionEvent.ACTION, event ->
    {
      String name = txtName.getText().trim();
      if (isNameTaken.test(name))
      {
        lblError.setText("Маршрут с таким названием уже существует.");
        lblError.setVisible(true);
        lblError.setManaged(true);
        dialogPane.getScene().getWindow().sizeToScene();
        event.consume();
      }
    });

    dialog.setResultConverter(btn ->
    {
      if (btn == saveButtonType)
      {
        return new TourRecord(txtName.getText().trim(), chkClosed.isSelected(), chkSymmetric.isSelected(), currentTour);
      }

      return null;
    });

    Platform.runLater(txtName::requestFocus);
    return dialog.showAndWait();
  }

  public static Optional<String> showLoadDialog(Window owner, List<TourRecord> tours)
  {
    ButtonType loadButtonType = new ButtonType("Загрузить", ButtonBar.ButtonData.OK_DONE);
    Dialog<String> dialog = createStyledDialog(owner, "Загрузка маршрута","Выберите маршрут из списка", loadButtonType);

    TableView<TourRecord> table = createRoutesTable(tours);
    DialogPane dialogPane = dialog.getDialogPane();
    dialogPane.setContent(table);

    Button loadButton = (Button) dialogPane.lookupButton(loadButtonType);
    loadButton.setDisable(true);

    table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) ->
      loadButton.setDisable(newSel == null)
    );

    table.setRowFactory(tv ->
    {
      TableRow<TourRecord> row = new TableRow<>();
      row.setOnMouseClicked(event ->
      {
        if (event.getClickCount() == 2 && !row.isEmpty())
        {
          dialog.setResult(row.getItem().name());
          dialog.close();
        }
      });

      return row;
    });

    dialog.setResultConverter(btn ->
    {
      TourRecord selected = table.getSelectionModel().getSelectedItem();
      return (btn == loadButtonType && selected != null) ? selected.name() : null;
    });

    Platform.runLater(table::requestFocus);
    return dialog.showAndWait();
  }

  public static void showAlert(Window owner, Alert.AlertType type, String title, String message)
  {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.initOwner(owner);
    alert.getDialogPane().getStylesheets().addAll(owner.getScene().getStylesheets());
    alert.showAndWait();
  }

  private static <T> Dialog<T> createStyledDialog(Window owner, String title, String headerText, ButtonType okButtonType)
  {
    Dialog<T> dialog = new Dialog<>();
    dialog.setTitle(title);
    dialog.setHeaderText(headerText);
    dialog.initOwner(owner);

    DialogPane dialogPane = dialog.getDialogPane();
    dialogPane.getStylesheets().addAll(owner.getScene().getStylesheets());
    dialogPane.getStyleClass().add(SAVE_DIALOG_STYLE);

    ButtonType cancelButtonType = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
    dialogPane.getButtonTypes().addAll(okButtonType, cancelButtonType);

    Button okButton = (Button) dialogPane.lookupButton(okButtonType);
    okButton.getStyleClass().add(ACTION_BUTTON_STYLE);

    return dialog;
  }

  private static TableView<TourRecord> createRoutesTable(List<TourRecord> tours)
  {
    TableView<TourRecord> table = new TableView<>();
    table.setPrefSize(420, 240);
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    TableColumn<TourRecord, String> colName = new TableColumn<>("Название");
    colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name()));

    TableColumn<TourRecord, String> colClosed = new TableColumn<>("Замкнутый");
    colClosed.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isClosed() ? "Да" : "Нет"));

    TableColumn<TourRecord, String> colSymmetric = new TableColumn<>("Симметричный");
    colSymmetric.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isSymmetric() ? "Да" : "Нет"));

    table.getColumns().addAll(colName, colClosed, colSymmetric);
    table.getItems().setAll(tours);
    return table;
  }
}