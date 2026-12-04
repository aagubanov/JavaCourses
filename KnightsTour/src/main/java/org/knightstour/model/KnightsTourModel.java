package org.knightstour.model;

import java.util.ArrayList;
import java.util.List;

public class KnightsTourModel
{
  public static final int BOARD_DIMENSION = 8;

  private static final int[][] KNIGHT_MOVES =
  {
    {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}
  };

  private static List<Position> tour;

  public static List<Position> getTour()
  {
    return tour;
  }

  public static void setTour(List<Position> newTour)
  {
    tour = newTour;
  }

  public static Position getFirstPosition()
  {
    return tour.getFirst();
  }

  public static boolean isMoveValid(Position from, Position to)
  {
    int rowShift = Math.abs(from.row() - to.row());
    int columnShift = Math.abs(from.column() - to.column());
    return (rowShift == 2 && columnShift == 1) || (rowShift == 1 && columnShift == 2);
  }

  public static List<Position> getAvailableMoves(List<Position> previousPositions, Position currentPosition)
  {
    List<Position> moves = new ArrayList<>();

    for (int[] offset : KNIGHT_MOVES)
    {
      int row = currentPosition.row() + offset[0];
      int column = currentPosition.column() + offset[1];

      if (isCoordinateInvalid(row) || isCoordinateInvalid(column))
      {
        continue;
      }

      Position candidate = new Position(row, column);
      if (!previousPositions.contains(candidate))
      {
        moves.add(candidate);
      }
    }

    return moves;
  }

  private static boolean isCoordinateInvalid(int coordinate)
  {
    return coordinate < 0 || coordinate > BOARD_DIMENSION;
  }
}