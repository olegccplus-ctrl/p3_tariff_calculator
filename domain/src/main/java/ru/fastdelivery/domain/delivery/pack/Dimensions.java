package ru.fastdelivery.domain.delivery.pack;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Габариты одной упаковки в миллиметрах. */
public record Dimensions(int length, int width, int height) {

  public static final int MAX_MM = 1500;
  private static final int STEP_MM = 50;

  public Dimensions {
    validate(length);
    validate(width);
    validate(height);
  }

  public BigDecimal cubicMeters() {
    long cubicMm = (long) roundUp(length) * roundUp(width) * roundUp(height);
    return BigDecimal.valueOf(cubicMm, 9).setScale(4, RoundingMode.HALF_UP);
  }

  private static int roundUp(int mm) {
    return (mm + STEP_MM - 1) / STEP_MM * STEP_MM;
  }

  private static void validate(int mm) {
    if (mm < 0 || mm > MAX_MM) {
      throw new IllegalArgumentException("Package dimensions must be between 0 and 1500 mm");
    }
  }
}
