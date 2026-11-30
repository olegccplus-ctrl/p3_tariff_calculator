package ru.fastdelivery.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import ru.fastdelivery.domain.common.price.Price;

final class DistanceTariff {

  private static final BigDecimal BASE_DISTANCE_KM = BigDecimal.valueOf(450);

  Price calculate(Price base, double kilometers) {
    BigDecimal distance = BigDecimal.valueOf(kilometers).max(BASE_DISTANCE_KM);
    BigDecimal amount =
        base.amount().multiply(distance).divide(BASE_DISTANCE_KM, 2, RoundingMode.CEILING);
    return new Price(amount, base.currency());
  }
}
