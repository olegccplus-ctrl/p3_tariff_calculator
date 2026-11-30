package ru.fastdelivery.domain.delivery.route;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RouteTest {

  @ParameterizedTest
  @CsvSource({
    "55,65,55,65,0",
    "0,0,0,180,20015.087",
    "0,179.5,0,-179.5,111.195",
    "55.446008,65.339151,55.027532,73.398660,512.81"
  })
  void calculatesGreatCircleInBothDirections(
      double lat1, double lon1, double lat2, double lon2, double expected) {
    var first = new Coordinates(lat1, lon1);
    var second = new Coordinates(lat2, lon2);
    assertThat(new Route(first, second).kilometers()).isCloseTo(expected, within(0.03));
    assertThat(new Route(second, first).kilometers()).isCloseTo(expected, within(0.03));
  }
}
