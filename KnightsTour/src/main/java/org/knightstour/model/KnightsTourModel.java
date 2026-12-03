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
}