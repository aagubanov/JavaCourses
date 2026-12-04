package org.knightstour.datamodel;

import org.knightstour.model.KnightsTourModel;
import org.knightstour.model.Position;

import java.util.List;

public record TourRecord(String name, boolean isClosed, boolean isSymmetric, List<Position> path)
{
  public TourRecord
  {
    name = name.trim();
    path = List.copyOf(path);
  }

  public static TourRecord of(String name, List<Position> path)
  {
    return new TourRecord(name, KnightsTourModel.isClosed(path), KnightsTourModel.isSymmetric(path), path);
  }
}