package ru.fastdelivery.domain.delivery.shipment;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigInteger;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Dimensions;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.route.Coordinates;
import ru.fastdelivery.domain.delivery.route.Route;

class ShipmentTest {

  @Test
  void whenSummarizingWeightOfAllPackages_thenReturnSum() {
    var weight1 = new Weight(BigInteger.TEN);
    var weight2 = new Weight(BigInteger.ONE);

    var size = new Dimensions(0, 0, 0);
    var point = new Coordinates(55, 60);
    var packages = List.of(new Pack(weight1, size), new Pack(weight2, size));
    var shipment =
        new Shipment(
            packages, new CurrencyFactory(code -> true).create("RUB"), new Route(point, point));

    var massOfShipment = shipment.weightAllPackages();

    assertThat(massOfShipment.weightGrams()).isEqualByComparingTo(BigInteger.valueOf(11));
  }
}
