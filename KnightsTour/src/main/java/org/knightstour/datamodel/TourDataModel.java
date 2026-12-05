package org.knightstour.datamodel;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.knightstour.model.KnightsTourModel;
import org.knightstour.model.Position;

public class TourDataModel
{
  private static final String CONNECTION_STRING  = "jdbc:sqlite:data/KnightTours.db";

  private static final String TABLE_NAME = "tours";
  private static final String NAME_FIELD = "name";
  private static final String IS_CLOSED_FIELD = "isClosed";
  private static final String IS_SYMMETRIC_FIELD = "isSymmetric";
  private static final String PATH_FIELD = "path";

  private static final String SELECT_ALL = String.format("SELECT %s, %s, %s, %s FROM %s ORDER BY %s ASC",
    NAME_FIELD, IS_CLOSED_FIELD, IS_SYMMETRIC_FIELD, PATH_FIELD, TABLE_NAME, NAME_FIELD);
  private static final String INSERT = String.format("INSERT INTO %s (%s, %s, %s, %s) VALUES (?, ?, ?, ?) " +
    "ON CONFLICT(%s) DO UPDATE SET %s = excluded.%s, %s = excluded.%s, %s = excluded.%s",
    TABLE_NAME, NAME_FIELD, IS_CLOSED_FIELD, IS_SYMMETRIC_FIELD, PATH_FIELD, NAME_FIELD,
    IS_CLOSED_FIELD, IS_CLOSED_FIELD, IS_SYMMETRIC_FIELD, IS_SYMMETRIC_FIELD, PATH_FIELD, PATH_FIELD
  );

  private static final String DELIMITER = ",";
  private static final int BOARD_DIMENSION = KnightsTourModel.BOARD_DIMENSION;

  public List<TourRecord> selectAll() throws SQLException
  {
    List<TourRecord> result = new ArrayList<>();

    try (Connection conn = DriverManager.getConnection(CONNECTION_STRING);
         Statement stmt = conn.createStatement();
         ResultSet resultSet = stmt.executeQuery(SELECT_ALL))
    {
      while (resultSet.next())
      {
        String name = resultSet.getString(NAME_FIELD);
        boolean isClosed = resultSet.getBoolean(IS_CLOSED_FIELD);
        boolean isSymmetric = resultSet.getBoolean(IS_SYMMETRIC_FIELD);
        List<Position> tour = deserializePath(resultSet.getString(PATH_FIELD));

        result.add(new TourRecord(name, isClosed, isSymmetric, tour));
      }
    }

    return result;
  }

  public void save(TourRecord tour) throws SQLException
  {
    try (Connection conn = DriverManager.getConnection(CONNECTION_STRING);
         PreparedStatement command = conn.prepareStatement(INSERT))
    {
      command.setString(1, tour.name());
      command.setBoolean(2, tour.isClosed());
      command.setBoolean(3, tour.isSymmetric());
      command.setString(4, serializePath(tour.path()));
      command.executeUpdate();
    }
  }

  private String serializePath(List<Position> path)
  {
    return path.stream().map(this::positionToString).collect(Collectors.joining(DELIMITER));
  }

  private String positionToString(Position position)
  {
    return String.valueOf(position.row() * BOARD_DIMENSION + position.column());
  }

  private List<Position> deserializePath(String pathString)
  {
    return Arrays.stream(pathString.split(DELIMITER)).map(Integer::parseInt).map(this::stringToPosition).toList();
  }

  private Position stringToPosition(int fieldIndex)
  {
    return new Position(fieldIndex / BOARD_DIMENSION, fieldIndex % BOARD_DIMENSION);
  }
}