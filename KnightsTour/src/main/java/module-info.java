module org.knightstour
{
  requires javafx.controls;
  requires javafx.fxml;
  requires java.sql;

  exports org.knightstour.application;
  exports org.knightstour.controller;
  exports org.knightstour.datamodel;
  exports org.knightstour.model;
  exports org.knightstour.view;

  opens org.knightstour.controller to javafx.fxml;
  opens org.knightstour.model to org.junit.platform.commons;
}