package ru.fastdelivery.domain.delivery.pack;

import java.math.BigInteger;
import ru.fastdelivery.domain.common.weight.Weight;

/**
 * Упаковка груза
 *
 * @param dimensions габариты упаковки
 * @param weight вес товаров в упаковке
 */
public record Pack(Weight weight, Dimensions dimensions) {

  public static final int MAX_WEIGHT_GRAMS = 150_000;
  private static final Weight MAX_WEIGHT = new Weight(BigInteger.valueOf(MAX_WEIGHT_GRAMS));

  public Pack {
    if (weight.greaterThan(MAX_WEIGHT)) {
      throw new IllegalArgumentException("Package can't be more than " + MAX_WEIGHT);
    }
  }
}
