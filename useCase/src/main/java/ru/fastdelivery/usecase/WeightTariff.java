package ru.fastdelivery.usecase;

import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

final class WeightTariff {

  Price calculate(Shipment shipment, Price perKg) {
    return perKg.multiply(shipment.weightAllPackages().kilograms());
  }
}
