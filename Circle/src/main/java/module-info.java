module org.example.circle {
  requires javafx.controls;
  requires javafx.fxml;


  opens org.example.circle to javafx.fxml;
  exports org.example.circle;
}