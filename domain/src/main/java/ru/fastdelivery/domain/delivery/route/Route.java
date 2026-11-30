package ru.fastdelivery.domain.delivery.route;

/** Ортодромическое расстояние на сфере между пунктами отправления и назначения. */
public record Route(Coordinates departure, Coordinates destination) {

  private static final double EARTH_RADIUS_KM = 6371.0;

  public double kilometers() {
    double from = Math.toRadians(departure.latitude());
    double to = Math.toRadians(destination.latitude());
    double deltaLon = Math.toRadians(destination.longitude() - departure.longitude());
    double sinLat = Math.sin((to - from) / 2);
    double sinLon = Math.sin(deltaLon / 2);
    double a = sinLat * sinLat + Math.cos(from) * Math.cos(to) * sinLon * sinLon;
    // Ограничиваем погрешность у антиподов перед вычислением корня.
    a = Math.max(0, Math.min(1, a));
    return 2 * EARTH_RADIUS_KM * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  }
}
