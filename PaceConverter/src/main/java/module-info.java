module org.example.paceconverter {
  requires javafx.controls;
  requires javafx.fxml;

  requires static org.jetbrains.annotations;
  opens org.example.paceconverter to javafx.fxml;
  exports org.example.paceconverter;
}