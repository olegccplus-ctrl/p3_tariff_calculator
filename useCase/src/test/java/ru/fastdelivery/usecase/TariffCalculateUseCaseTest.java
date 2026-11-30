package ru.fastdelivery.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Dimensions;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.route.Coordinates;
import ru.fastdelivery.domain.delivery.route.DeliveryArea;
import ru.fastdelivery.domain.delivery.route.Route;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

class TariffCalculateUseCaseTest {

  private final TariffPriceProvider prices = mock(TariffPriceProvider.class);
  private final Currency rub = new CurrencyFactory(code -> true).create("RUB");
  private final Coordinates start = new Coordinates(55, 65);
  private final TariffCalculateUseCase calculator =
      new TariffCalculateUseCase(prices, new DeliveryArea(45, 65, 30, 96));

  @BeforeEach
  void configurePrices() {
    when(prices.costPerKg()).thenReturn(price(100));
    when(prices.costPerCubicMeter()).thenReturn(price(10000));
    when(prices.minimalPrice()).thenReturn(price(10));
  }

  @Test
  void selectsMaximumAfterSummingAllPackages() {
    var heavy = pack(1200, new Dimensions(0, 0, 0));
    var bulky = pack(0, new Dimensions(345, 589, 234));
    assertThat(calculate(List.of(heavy, heavy), start)).isEqualByComparingTo("240.00");
    assertThat(calculate(List.of(heavy, bulky, bulky), start)).isEqualByComparingTo("1050.00");
  }

  @Test
  void appliesMinimumAndChargesForDistance() {
    var empty = pack(0, new Dimensions(0, 0, 0));
    assertThat(calculator.minimalPrice()).isEqualTo(price(10));
    assertThat(calculate(List.of(empty), start)).isEqualByComparingTo("10.00");
    // Пять градусов по меридиану — около 555,975 км.
    assertThat(calculate(List.of(empty), new Coordinates(60, 65))).isEqualByComparingTo("12.36");
  }

  private BigDecimal calculate(List<Pack> packs, Coordinates destination) {
    return calculator.calc(new Shipment(packs, rub, new Route(start, destination))).amount();
  }

  private Pack pack(long grams, Dimensions dimensions) {
    return new Pack(new Weight(BigInteger.valueOf(grams)), dimensions);
  }

  private Price price(long amount) {
    return new Price(BigDecimal.valueOf(amount), rub);
  }
}
