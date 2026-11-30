package ru.fastdelivery.usecase;

import ru.fastdelivery.domain.common.price.Price;

public interface TariffPriceProvider {
  Price costPerKg();

  Price costPerCubicMeter();

  Price minimalPrice();
}
