package org.knightstour.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KnightsTourModelTest
{
  private List<Position> fromIndices(int[] indices)
  {
    return Arrays.stream(indices).mapToObj(index -> new Position(index / 8, index % 8)).toList();
  }

  @Test
  void isMoveValid_validMoves_returnsTrue()
  {
    Position center = new Position(4, 4);

    List<Position> validTargets = List.of(
      new Position(2, 3), new Position(2, 5),
      new Position(3, 2), new Position(3, 6),
      new Position(5, 2), new Position(5, 6),
      new Position(6, 3), new Position(6, 5)
    );

    for (Position target : validTargets)
    {
      assertTrue(KnightsTourModel.isMoveValid(center, target), String.format("Ход из %s в %s корректен", center, target));
    }
  }

  @Test
  void isMoveValid_invalidMoves_returnsFalse()
  {
    Position center = new Position(4, 4);

    assertFalse(KnightsTourModel.isMoveValid(center, center), "Ход на месте");
    assertFalse(KnightsTourModel.isMoveValid(center, new Position(4, 5)), "Ход по диагонали");
    assertFalse(KnightsTourModel.isMoveValid(center, new Position(6, 4)), "Ход по вертикали");
    assertFalse(KnightsTourModel.isMoveValid(center, new Position(6, 6)), "Ход по диагонали");
    assertFalse(KnightsTourModel.isMoveValid(center, new Position(0, 0)), "Длинный ход ферзя");
  }

  @Test
  void getAvailableMoves_topLeftCorner_returnsTwoMoves()
  {
    KnightsTourModel knightsTourModel = new KnightsTourModel();
    knightsTourModel.tryAddMove(new Position(0, 0));
    List<Position> moves = knightsTourModel.getAvailableMoves();

    assertEquals(2, moves.size(), "Из угла должно быть доступно два поля");
    assertTrue(moves.containsAll(List.of(new Position(1, 2), new Position(2, 1))), "Не все доступные поля найдены");
  }

  @Test
  void getAvailableMoves_bottomRightCorner_doesNotExceedBoardBounds()
  {
    KnightsTourModel knightsTourModel = new KnightsTourModel();
    knightsTourModel.tryAddMove(new Position(7, 7));
    List<Position> moves = knightsTourModel.getAvailableMoves();

    assertEquals(2, moves.size(), "Из угла должно быть доступно два поля");
    assertTrue(moves.containsAll(List.of(new Position(5, 6), new Position(6, 5))), "Не все доступные поля найдены");
  }

  @Test
  void getAvailableMoves_excludesVisitedCells()
  {
    KnightsTourModel knightsTourModel = new KnightsTourModel();
    knightsTourModel.setTour(List.of(new Position(1, 2), new Position(0, 0)));
    List<Position> moves = knightsTourModel.getAvailableMoves();

    assertEquals(1, moves.size(), "Должно быть доступно одно поле");
    assertEquals(new Position(2, 1), moves.getFirst(), "Доступное поле не найдено");
  }

  @Test
  void fullTour_closedAndSymmetric()
  {
    List<Position> closedSymmetricTour = fromIndices(new int[]
    {
      0, 17, 32, 42, 36, 30, 15, 5,
      11, 28, 43, 37, 22, 7, 13, 23,
      6, 12, 2, 8, 25, 19, 4, 14,
      29, 39, 54, 60, 45, 62, 47, 53,
      63, 46, 31, 21, 27, 33, 48, 58,
      52, 35, 20, 26, 41, 56, 50, 40,
      57, 51, 61, 55, 38, 44, 59, 49,
      34, 24, 9, 3, 18, 1, 16, 10
    });

    assertEquals(64, closedSymmetricTour.size(), "Маршрут состоит из 64 клеток");
    assertTrue(KnightsTourModel.isClosed(closedSymmetricTour), "Маршрут должен быть замкнутым");
    assertTrue(KnightsTourModel.isSymmetric(closedSymmetricTour), "Маршрут должен быть симметричным");
  }

  @Test
  void fullTour_closedAndAsymmetric()
  {
    List<Position> closedAsymmetric = fromIndices(new int[]
    {
      0, 10, 16, 1, 18, 3, 20, 30,
      15, 5, 11, 28, 13, 7, 22, 39,
      45, 35, 50, 56, 41, 24, 9, 26,
      32, 49, 59, 42, 57, 40, 25, 8,
      2, 12, 27, 44, 61, 55, 38, 23,
      6, 21, 4, 14, 31, 37, 54, 60,
      43, 33, 48, 58, 52, 62, 47, 53,
      63, 46, 29, 19, 36, 51, 34, 17
    });

    assertTrue(KnightsTourModel.isClosed(closedAsymmetric), "Маршрут должен быть замкнутым");
    assertFalse(KnightsTourModel.isSymmetric(closedAsymmetric), "Маршрут не должен быть симметричным");
  }

  @Test
  void fullTour_openAndSymmetric()
  {
    // Artificial tour, as the real one does not exist
    List<Position> openSymmetric = new ArrayList<>(64);
    for (int i = 0; i < 32; i++)
    {
      openSymmetric.add(new Position(i / 8, i % 8));
    }

    for (int i = 0; i < 32; i++)
    {
      Position p = openSymmetric.get(i);
      openSymmetric.add(new Position(7 - p.row(), 7 - p.column()));
    }

    assertFalse(KnightsTourModel.isClosed(openSymmetric), "Маршрут не должен быть замкнутым");
    assertTrue(KnightsTourModel.isSymmetric(openSymmetric), "Маршрут должен быть симметричным");
  }

  @Test
  void incompleteTour_returnsFalse()
  {
    List<Position> shortPath = List.of(new Position(0, 0), new Position(1, 2));

    assertFalse(KnightsTourModel.isClosed(shortPath), "Маршрут не должен быть замкнутым");
    assertFalse(KnightsTourModel.isSymmetric(shortPath), "Маршрут должен быть симметричным");
  }
}