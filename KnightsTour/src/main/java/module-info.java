module org.example.knightstour
{
  requires javafx.controls;
  requires javafx.fxml;
  requires java.sql;
  requires org.junit.jupiter.api;

  exports org.knightstour.application;
  opens org.knightstour.application to javafx.fxml;
  exports org.knightstour.controller;
  opens org.knightstour.controller to javafx.fxml;
  exports org.knightstour.datamodel;
  opens org.knightstour.datamodel to javafx.fxml;
  exports org.knightstour.model;
  opens org.knightstour.model to javafx.fxml, org.junit.platform.commons;
  exports org.knightstour.view;
  opens org.knightstour.view to javafx.fxml;
}