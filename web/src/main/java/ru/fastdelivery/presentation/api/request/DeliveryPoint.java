package ru.fastdelivery.presentation.api.request;

import jakarta.validation.constraints.NotNull;
import ru.fastdelivery.domain.delivery.route.Coordinates;

public record DeliveryPoint(@NotNull Double latitude, @NotNull Double longitude) {

  public Coordinates toCoordinates() {
    return new Coordinates(latitude, longitude);
  }
}
