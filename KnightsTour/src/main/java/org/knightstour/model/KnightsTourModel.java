package org.knightstour.model;

import java.util.List;

public class KnightsTourModel
{
  public static final int BOARD_DIMENSION = 8;

  private static final List<Position> KNIGHTS_TOUR_FROM_A1 = List.of(
    new Position(7, 0), new Position(5, 1), new Position(7, 2), new Position(6, 0),
    new Position(4, 1), new Position(2, 0), new Position(0, 1), new Position(1, 3),
    new Position(0, 5), new Position(1, 7), new Position(3, 6), new Position(5, 7),
    new Position(7, 6), new Position(6, 4), new Position(5, 6), new Position(7, 7),
    new Position(6, 5), new Position(7, 3), new Position(6, 1), new Position(4, 0),
    new Position(2, 1), new Position(0, 0), new Position(1, 2), new Position(0, 4),
    new Position(1, 6), new Position(3, 7), new Position(2, 5), new Position(0, 6),
    new Position(2, 7), new Position(4, 6), new Position(6, 7), new Position(7, 5),
    new Position(6, 3), new Position(7, 1), new Position(5, 2), new Position(4, 4),
    new Position(3, 2), new Position(2, 4), new Position(0, 3), new Position(1, 1),
    new Position(3, 0), new Position(2, 2), new Position(1, 0), new Position(0, 2),
    new Position(1, 4), new Position(3, 3), new Position(4, 5), new Position(5, 3),
    new Position(7, 4), new Position(6, 6), new Position(4, 7), new Position(5, 5),
    new Position(4, 3), new Position(3, 5), new Position(5, 4), new Position(6, 2),
    new Position(5, 0), new Position(3, 1), new Position(2, 3), new Position(4, 2),
    new Position(3, 4), new Position(1, 5), new Position(0, 7), new Position(2, 6)
  );

  public static List<Position> getTour()
  {
    return KNIGHTS_TOUR_FROM_A1;
  }

  public static Position getFirstPosition()
  {
    return KNIGHTS_TOUR_FROM_A1.getFirst();
  }
}