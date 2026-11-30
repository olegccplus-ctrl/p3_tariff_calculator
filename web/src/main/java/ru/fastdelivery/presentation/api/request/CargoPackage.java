package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigInteger;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Dimensions;
import ru.fastdelivery.domain.delivery.pack.Pack;

@Schema(description = "Вес в граммах, габариты в миллиметрах")
public record CargoPackage(
    @NotNull @Min(0) @Max(Pack.MAX_WEIGHT_GRAMS) BigInteger weight,
    @NotNull @Min(0) @Max(Dimensions.MAX_MM) Integer length,
    @NotNull @Min(0) @Max(Dimensions.MAX_MM) Integer width,
    @NotNull @Min(0) @Max(Dimensions.MAX_MM) Integer height) {
  public Pack toPack() {
    return new Pack(new Weight(weight), new Dimensions(length, width, height));
  }
}
