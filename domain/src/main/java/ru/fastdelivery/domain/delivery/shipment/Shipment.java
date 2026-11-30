package ru.fastdelivery.domain.delivery.shipment;

import java.util.List;
import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.route.Route;

/**
 * @param route маршрут доставки
 * @param packages упаковки в грузе
 * @param currency валюта объявленная для груза
 */
public record Shipment(List<Pack> packages, Currency currency, Route route) {
  public Weight weightAllPackages() {
    return packages.stream().map(Pack::weight).reduce(Weight.zero(), Weight::add);
  }
}
