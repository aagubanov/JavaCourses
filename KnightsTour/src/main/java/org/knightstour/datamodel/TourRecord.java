package org.knightstour.datamodel;

import org.knightstour.model.Position;

import java.util.List;

public record TourRecord(String name, boolean isClosed, boolean isSymmetric, List<Position> path)
{
}