module org.example.knightstour {
  requires javafx.controls;
  requires javafx.fxml;


  opens org.knightstour to javafx.fxml;
  exports org.knightstour;
}