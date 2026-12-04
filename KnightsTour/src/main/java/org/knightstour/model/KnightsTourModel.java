package org.knightstour.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KnightsTourModel
{
  public static final int BOARD_DIMENSION = 8;
  private static final int MAX_COORDINATE = BOARD_DIMENSION - 1;
  private static final int FIELD_COUNT = BOARD_DIMENSION * BOARD_DIMENSION;

  private static final int[][] KNIGHT_MOVES =
  {
    {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}
  };

  private List<Position> tour = new ArrayList<>();

  public List<Position> getTour()
  {
    return List.copyOf(tour);
  }

  public void setTour(List<Position> newTour)
  {
    tour = new ArrayList<>(newTour);
  }

  public Position getFirstPosition()
  {
    return tour.getFirst();
  }

  public static boolean isMoveValid(Position from, Position to)
  {
    int rowShift = Math.abs(from.row() - to.row());
    int columnShift = Math.abs(from.column() - to.column());
    return rowShift * columnShift == 2;
  }

  public boolean tryAddMove(Position position)
  {
    if (!tour.isEmpty() && (!isMoveValid(getLastPosition(), position) || tour.contains(position)))
    {
      return false;
    }

    tour.add(position);
    return true;
  }

  public void removeLastMove()
  {
    tour.removeLast();
  }

  public void clear()
  {
    tour.clear();
  }

  public boolean isEmpty()
  {
    return tour.isEmpty();
  }

  public boolean isComplete()
  {
    return tour.size() == FIELD_COUNT;
  }

  public int size()
  {
    return tour.size();
  }

  public Position getLastPosition()
  {
    return tour.getLast();
  }

  public List<Position> getAvailableMoves()
  {
    return tour.isEmpty() ? List.of() : getAvailableMoves(tour, tour.getLast());
  }

  private static List<Position> getAvailableMoves(List<Position> previousPositions, Position currentPosition)
  {
    return Arrays.stream(KNIGHT_MOVES)
      .map(offset -> new Position(currentPosition.row() + offset[0], currentPosition.column() + offset[1]))
      .filter(pos -> isCoordinateValid(pos.row()) && isCoordinateValid(pos.column()))
      .filter(pos -> !previousPositions.contains(pos))
      .toList();
  }

  private static boolean isCoordinateValid(int coordinate)
  {
    return coordinate >= 0 && coordinate < BOARD_DIMENSION;
  }

  public static boolean isClosed(List<Position> path)
  {
    if (path.size() != FIELD_COUNT)
    {
      return false;
    }

    Position first = path.getFirst();
    Position last = path.getLast();
    return isMoveValid(last, first);
  }

  public static boolean isSymmetric(List<Position> path)
  {
    if (path.size() != FIELD_COUNT)
    {
      return false;
    }

    for (int i = 0; i < FIELD_COUNT / 2; i++)
    {
      Position pos1 = path.get(i);
      Position pos2 = path.get(i + FIELD_COUNT / 2);

      if (pos2.row() != MAX_COORDINATE - pos1.row() || pos2.column() != MAX_COORDINATE - pos1.column())
      {
        return false;
      }
    }

    return true;
  }
}