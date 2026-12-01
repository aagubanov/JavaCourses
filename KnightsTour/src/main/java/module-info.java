module org.example.knightstour {
  requires javafx.controls;
  requires javafx.fxml;


  opens org.example.knightstour to javafx.fxml;
  exports org.example.knightstour;
}