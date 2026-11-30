package ru.fastdelivery;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import ru.fastdelivery.presentation.api.response.CalculatePackagesResponse;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"cost.rub.per-cubic-meter=8000", "delivery.area.max-latitude=64"})
class DeliveryCalculationHttpTest {

  private static final String URL = "/api/v1/calculate";

  @Autowired private TestRestTemplate http;

  @ParameterizedTest
  @ValueSource(strings = {"currencyCode", "currencyName"})
  void calculatesWithConfiguredRatesAndInclusiveBoundaries(String currencyField) {
    var request = request();
    request.set(currencyField, request.remove("currencyCode"));
    // 1 м³, нулевой вес, обе точки в одной точке на границе зоны.
    var response = http.postForEntity(URL, request, CalculatePackagesResponse.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    var result = response.getBody();
    assertThat(result.totalPrice()).isEqualByComparingTo("8000.00");
    assertThat(result.minimalPrice()).isEqualByComparingTo("350");
    assertThat(result.currencyCode()).isEqualTo("RUB");
  }

  @Test
  void calculatesKurganToOmskUsingTheRealHttpContract() {
    var request = request();
    ((ObjectNode) request.at("/packages/0"))
        .put("weight", 4564)
        .put("length", 345)
        .put("width", 589)
        .put("height", 234);
    request.putObject("departure").put("latitude", 55.446008).put("longitude", 65.339151);
    request.putObject("destination").put("latitude", 55.027532).put("longitude", 73.398660);
    var response = http.postForEntity(URL, request, CalculatePackagesResponse.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody().totalPrice()).isEqualByComparingTo("2080.42");
  }

  @ParameterizedTest
  @CsvSource({
    "departure,latitude,44.99",
    "destination,latitude,64.01",
    "departure,longitude,29.99",
    "destination,longitude,96.01"
  })
  void rejectsPointOutsideConfiguredArea(String point, String field, double value) {
    var request = request();
    ((ObjectNode) request.get(point)).put(field, value);
    assertBadRequest(request);
  }

  @ParameterizedTest
  @CsvSource({
    "weight,-1",
    "weight,150001",
    "length,-1",
    "width,1501",
    "height,-1",
    "length,1501",
    "width,-1",
    "height,1501"
  })
  void validatesEveryPackage(String field, int value) {
    var request = request();
    var packages = request.withArray("packages");
    packages.add(packages.get(0).deepCopy());
    ((ObjectNode) packages.get(1)).put(field, value);
    assertBadRequest(request);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/departure",
        "/destination",
        "/departure/latitude",
        "/destination/longitude",
        "/currencyCode",
        "/packages",
        "/packages/0/weight",
        "/packages/0/length",
        "/packages/0/height",
        "/packages/0/width"
      })
  void rejectsMissingFields(String pointer) {
    var request = request();
    int slash = pointer.lastIndexOf('/');
    ((ObjectNode) request.at(pointer.substring(0, slash))).remove(pointer.substring(slash + 1));
    assertBadRequest(request);
  }

  @ParameterizedTest
  @ValueSource(strings = {"empty", "nullElement", "fraction", "currency"})
  void rejectsInvalidRequestValues(String scenario) {
    var request = request();
    var packages = request.withArray("packages");
    switch (scenario) {
      case "empty" -> packages.removeAll();
      case "nullElement" -> packages.addNull();
      case "fraction" -> ((ObjectNode) packages.get(0)).put("height", 1500.1);
      case "currency" -> request.put("currencyCode", "USD");
      default -> throw new AssertionError(scenario);
    }
    assertBadRequest(request);
  }

  private void assertBadRequest(ObjectNode request) {
    var response = http.postForEntity(URL, request, ObjectNode.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody().path("status").asText()).isEqualTo("error");
  }

  private ObjectNode request() {
    var json = JsonNodeFactory.instance.objectNode();
    json.put("currencyCode", "RUB");
    json.putArray("packages")
        .addObject()
        .put("weight", 0)
        .put("length", 1000)
        .put("width", 1000)
        .put("height", 1000);
    json.putObject("departure").put("latitude", 64).put("longitude", 30);
    json.set("destination", json.get("departure").deepCopy());
    return json;
  }
}
