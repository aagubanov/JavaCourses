package org.example.paceconverter;

import org.jetbrains.annotations.NotNull;

public class PaceSpeedConverter
{
  private static final int SECONDS_PER_HOUR = 3600;
  private static final double SUMMER_LAP_TO_KM = 0.4;
  private static final double WINTER_LAP_TO_KM = 0.2;

  public static MinutesAndSeconds speedToPace(double speed)
  {
    if (speed == 0)
    {
      return MinutesAndSeconds.empty();
    }

    int totalSeconds = (int)(SECONDS_PER_HOUR / speed);
    return new MinutesAndSeconds(totalSeconds);
  }

  public static MinutesAndSeconds speedToSummerLap(double speed)
  {
    if (speed == 0)
    {
      return MinutesAndSeconds.empty();
    }

    int secondsPerLap = (int)(SECONDS_PER_HOUR * SUMMER_LAP_TO_KM / speed);
    return new MinutesAndSeconds(secondsPerLap);
  }

  public static MinutesAndSeconds speedToWinterLap(double speed)
  {
    if (speed == 0)
    {
      return MinutesAndSeconds.empty();
    }

    int secondsPerLap = (int)(SECONDS_PER_HOUR * WINTER_LAP_TO_KM / speed);
    return new MinutesAndSeconds(secondsPerLap);
  }

  public static double paceToSpeed(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    if (minutesAndSeconds.isEmpty())
    {
      return 0;
    }

    int secondsPerKm = minutesAndSeconds.getTotalSeconds();
    return SECONDS_PER_HOUR / (double)secondsPerKm;
  }

  public static MinutesAndSeconds paceToSummerLap(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    int totalSeconds = minutesAndSeconds.getTotalSeconds();
    int secondsPerLap = (int)(totalSeconds * SUMMER_LAP_TO_KM);

    return new MinutesAndSeconds(secondsPerLap);
  }

  public static MinutesAndSeconds paceToWinterLap(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    int totalSeconds = minutesAndSeconds.getTotalSeconds();
    int secondsPerLap = (int)(totalSeconds * WINTER_LAP_TO_KM);

    return new MinutesAndSeconds(secondsPerLap);
  }

  public static double summerLapToSpeed(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    if (minutesAndSeconds.isEmpty())
    {
      return 0;
    }

    int secondsPerKm = (int)(minutesAndSeconds.getTotalSeconds() / SUMMER_LAP_TO_KM);
    return SECONDS_PER_HOUR / (double)secondsPerKm;
  }

  public static MinutesAndSeconds summerLapToPace(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    int secondsPerKm = (int)(minutesAndSeconds.getTotalSeconds() / SUMMER_LAP_TO_KM);
    return new MinutesAndSeconds(secondsPerKm);
  }

  public static MinutesAndSeconds summerLapToWinterLap(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    int secondsPerLap = (int)(minutesAndSeconds.getTotalSeconds() * WINTER_LAP_TO_KM / SUMMER_LAP_TO_KM);
    return new MinutesAndSeconds(secondsPerLap);
  }

  public static double winterLapToSpeed(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    if (minutesAndSeconds.isEmpty())
    {
      return 0;
    }

    int secondsPerKm = (int)(minutesAndSeconds.getTotalSeconds() / WINTER_LAP_TO_KM);
    return SECONDS_PER_HOUR / (double)secondsPerKm;
  }

  public static MinutesAndSeconds winterLapToPace(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    int secondsPerKm = (int)(minutesAndSeconds.getTotalSeconds() / WINTER_LAP_TO_KM);
    return new MinutesAndSeconds(secondsPerKm);
  }

  public static MinutesAndSeconds winterLapToSummerLap(@NotNull MinutesAndSeconds minutesAndSeconds)
  {
    int secondsPerLap = (int)(minutesAndSeconds.getTotalSeconds() * SUMMER_LAP_TO_KM / WINTER_LAP_TO_KM);
    return new MinutesAndSeconds(secondsPerLap);
  }
}