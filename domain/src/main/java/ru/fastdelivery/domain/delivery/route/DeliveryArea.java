package ru.fastdelivery.domain.delivery.route;

/** Включительные границы зоны обслуживания. */
public record DeliveryArea(
    double minLatitude, double maxLatitude, double minLongitude, double maxLongitude) {

  public DeliveryArea {
    if (!(minLatitude >= -90
        && minLatitude <= maxLatitude
        && maxLatitude <= 90
        && minLongitude >= -180
        && minLongitude <= maxLongitude
        && maxLongitude <= 180)) {
      throw new IllegalArgumentException("Invalid delivery area");
    }
  }

  public void validate(Coordinates point) {
    if (!(point.latitude() >= minLatitude
        && point.latitude() <= maxLatitude
        && point.longitude() >= minLongitude
        && point.longitude() <= maxLongitude)) {
      throw new IllegalArgumentException("Coordinates are outside the delivery area");
    }
  }
}
