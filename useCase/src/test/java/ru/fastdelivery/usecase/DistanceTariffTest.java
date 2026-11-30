package ru.fastdelivery.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.price.Price;

class DistanceTariffTest {

  @ParameterizedTest
  @CsvSource({
    "345, 500, 383.34",
    "788.23, 200, 788.23",
    "345, 450, 345.00",
    "345, 450.00001, 345.01",
    "345, 900, 690.00"
  })
  void chargesProportionallyAndRoundsOnce(BigDecimal base, double km, BigDecimal expected) {
    var rub = new CurrencyFactory(code -> true).create("RUB");
    var result = new DistanceTariff().calculate(new Price(base, rub), km);
    assertThat(result.amount()).isEqualTo(expected);
  }
}
