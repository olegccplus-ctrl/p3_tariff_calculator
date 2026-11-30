package ru.fastdelivery.usecase;

import java.math.BigDecimal;
import java.util.List;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.pack.Pack;

final class VolumeTariff {

  Price calculate(List<Pack> packages, Price perCubicMeter) {
    BigDecimal volume =
        packages.stream()
            .map(pack -> pack.dimensions().cubicMeters())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    return perCubicMeter.multiply(volume);
  }
}
