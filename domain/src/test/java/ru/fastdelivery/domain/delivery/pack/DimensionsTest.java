package ru.fastdelivery.domain.delivery.pack;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DimensionsTest {

  @ParameterizedTest
  @CsvSource({
    "345,589,234,0.0525",
    "1500,1500,1500,3.3750",
    "1,1,1,0.0001",
    "50,50,51,0.0003",
    "0,1500,1500,0.0000"
  })
  void roundsEachDimensionUpThenRoundsVolume(int length, int width, int height, String volume) {
    assertThat(new Dimensions(length, width, height).cubicMeters().toPlainString())
        .isEqualTo(volume);
  }

  @ParameterizedTest
  @CsvSource({"-1,50,50", "50,1501,50", "50,50,-1"})
  void rejectsInvalidDimensions(int length, int width, int height) {
    assertThatThrownBy(() -> new Dimensions(length, width, height))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
