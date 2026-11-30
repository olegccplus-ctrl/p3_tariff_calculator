package ru.fastdelivery.usecase;

import lombok.RequiredArgsConstructor;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.route.DeliveryArea;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

@RequiredArgsConstructor
public class TariffCalculateUseCase {

  private final TariffPriceProvider prices;
  private final DeliveryArea deliveryArea;
  private final WeightTariff weightTariff = new WeightTariff();
  private final VolumeTariff volumeTariff = new VolumeTariff();
  private final DistanceTariff distanceTariff = new DistanceTariff();

  public Price calc(Shipment shipment) {
    var route = shipment.route();
    deliveryArea.validate(route.departure());
    deliveryArea.validate(route.destination());
    var weightPrice = weightTariff.calculate(shipment, prices.costPerKg());
    var volumePrice = volumeTariff.calculate(shipment.packages(), prices.costPerCubicMeter());
    var base = weightPrice.max(volumePrice).max(minimalPrice());
    return distanceTariff.calculate(base, route.kilometers());
  }

  public Price minimalPrice() {
    return prices.minimalPrice();
  }
}
