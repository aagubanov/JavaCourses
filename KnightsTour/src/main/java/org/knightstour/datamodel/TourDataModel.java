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

  private static final String SELECT_ALL = "SELECT name, is_closed, is_symmetric FROM tours ORDER BY name ASC";
  private static final String SELECT_SINGLE = "SELECT 1 FROM tours WHERE name = ? LIMIT 1";
  private static final String SELECT_BY_NAME = "SELECT name, is_closed, is_symmetric, path FROM tours WHERE name = ?";
  private static final String INSERT = "INSERT INTO tours (name, is_closed, is_symmetric, path) VALUES (?, ?, ?, ?)";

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
        String name = resultSet.getString("name");
        boolean isClosed = resultSet.getInt("is_closed") == 1;
        boolean isSymmetric = resultSet.getInt("is_symmetric") == 1;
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
          boolean isClosed = resultSet.getInt("is_closed") == 1;
          boolean isSymmetric = resultSet.getInt("is_symmetric") == 1;
          List<Position> path = deserializePath(resultSet.getString("path"));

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