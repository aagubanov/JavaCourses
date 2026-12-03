package org.knightstour.datamodel;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.knightstour.model.Position;

public class TourDataModel
{
  private static final String CONNECTION_STRING  = "jdbc:sqlite:data/KnightTours.db";

  private static final String TABLE_NAME = "tours";
  private static final String NAME_FIELD = "name";
  private static final String IS_CLOSED_FIELD = "isClosed";
  private static final String IS_SYMMETRIC_FIELD = "isSymmetric";
  private static final String PATH_FIELD = "path";

  private static final String SELECT_ALL = String.format("SELECT %s, %s, %s FROM %s ORDER BY %s ASC", NAME_FIELD, IS_CLOSED_FIELD, IS_SYMMETRIC_FIELD, TABLE_NAME, NAME_FIELD);
  private static final String SELECT_SINGLE = String.format("SELECT 1 FROM %s WHERE %s = ? LIMIT 1", TABLE_NAME, NAME_FIELD);
  private static final String SELECT_BY_NAME = String.format("SELECT %s, %s, %s, %s FROM %s WHERE %s = ?", NAME_FIELD, IS_CLOSED_FIELD, IS_SYMMETRIC_FIELD, PATH_FIELD, TABLE_NAME, NAME_FIELD);
  private static final String INSERT = String.format("INSERT INTO %s (%s, %s, %s, %s) VALUES (?, ?, ?, ?)", TABLE_NAME, NAME_FIELD, IS_CLOSED_FIELD, IS_SYMMETRIC_FIELD, PATH_FIELD);

  private static final String DELIMITER = ",";

  public TourDataModel()
  {
  }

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
        boolean isClosed = resultSet.getInt(IS_CLOSED_FIELD) == 1;
        boolean isSymmetric = resultSet.getInt(IS_SYMMETRIC_FIELD) == 1;
        List<Position> tour = List.of();

        result.add(new TourRecord(name, isClosed, isSymmetric, tour));
      }
    }

    return result;
  }

  public boolean existsByName(String name) throws SQLException
  {
    try (Connection conn = DriverManager.getConnection(CONNECTION_STRING);
         PreparedStatement command = conn.prepareStatement(SELECT_SINGLE))
    {
      command.setString(1, name.trim());

      try (ResultSet resultSet = command.executeQuery())
      {
        return resultSet.next();
      }
    }
  }

  public Optional<TourRecord> selectByName(String name) throws SQLException
  {
    try (Connection conn = DriverManager.getConnection(CONNECTION_STRING);
         PreparedStatement command = conn.prepareStatement(SELECT_BY_NAME))
    {
      command.setString(1, name.trim());

      try (ResultSet resultSet = command.executeQuery())
      {
        if (resultSet.next())
        {
          boolean isClosed = resultSet.getInt(IS_CLOSED_FIELD) == 1;
          boolean isSymmetric = resultSet.getInt(IS_SYMMETRIC_FIELD) == 1;
          List<Position> path = deserializePath(resultSet.getString(PATH_FIELD));

          return Optional.of(new TourRecord(name, isClosed, isSymmetric, path));
        }
      }
    }
    return Optional.empty();
  }

  public void save(TourRecord tour) throws SQLException
  {
    try (Connection conn = DriverManager.getConnection(CONNECTION_STRING);
         PreparedStatement command = conn.prepareStatement(INSERT))
    {
      command.setString(1, tour.name().trim());
      command.setInt(2, tour.isClosed() ? 1 : 0);
      command.setInt(3, tour.isSymmetric() ? 1 : 0);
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
    return String.valueOf(position.row() * 8 + position.column());
  }

  private List<Position> deserializePath(String pathString)
  {
    return Arrays.stream(pathString.split(DELIMITER)).map(Integer::parseInt).map(this::stringToPosition).toList();
  }

  private Position stringToPosition(int fieldIndex)
  {
    return new Position(fieldIndex / 8, fieldIndex % 8);
  }
}