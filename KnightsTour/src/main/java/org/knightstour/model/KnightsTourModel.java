package org.knightstour.model;

import java.util.List;

public class KnightsTourModel
{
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
}